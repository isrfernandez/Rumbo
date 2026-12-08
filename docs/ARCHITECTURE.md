# Rumbo · Arquitectura

Rumbo es una app Android nativa, 100 % offline, para acompañar la reducción o el abandono del consumo de alcohol. Este documento recoge las decisiones de base: módulos, modelo de datos, motor de cálculo, parser de voz y flujo de pantallas.

## 1. Stack

| Área | Elección |
|---|---|
| Lenguaje | Kotlin (Kotlin integrado en AGP 9) |
| UI | Jetpack Compose + Material 3, tema propio (sin color dinámico) |
| Arquitectura | Clean Architecture + MVVM, tres módulos Gradle |
| Inyección | Hilt |
| Persistencia | Room (SQLite local); DataStore para preferencias sencillas |
| Voz | `SpeechRecognizer` y `TextToSpeech` nativos, parser propio por reglas |
| Gráficos | Vico (paso 4) |
| Tareas en segundo plano | WorkManager (paso 4) |

**Privacidad.** No hay red ni analítica. `allowBackup=false` y las reglas de `data_extraction_rules.xml` excluyen todos los datos de la copia en la nube y de la transferencia entre dispositivos.

## 2. Módulos y paquetes

```
:domain   Kotlin puro (JVM). Sin dependencias de Android: se prueba con tests unitarios rápidos.
  app.rumbo.domain
  ├── model/         DrinkType, Consumption, UserGoal, Milestone y sus enums
  ├── repository/    Interfaces (DrinkTypeRepository, ConsumptionRepository...)
  ├── calc/          Motor de cálculo: gramos, UBE, ahorro, calorías (paso 2)
  ├── usecase/       Casos de uso: registrar consumo, resumen del día, rachas... (paso 2)
  └── voice/         Parser de lenguaje natural por reglas (paso 3)

:data     Librería Android. Implementa los repositorios del dominio.
  app.rumbo.data
  ├── local/         RumboDatabase, Converters
  │   ├── entity/    Entidades de Room
  │   ├── dao/       DAOs
  │   └── seed/      Catálogo y hitos precargados
  ├── repository/    Implementaciones + mappers entidad ↔ modelo
  └── di/            Módulos de Hilt

:app      Aplicación. Solo UI, navegación y servicios de Android.
  app.rumbo
  ├── ui/theme/      Colores, tipografía (Manrope + Inter) y formas
  ├── ui/navigation/ NavHost, rutas y barra inferior con micrófono central
  ├── ui/components/ Anillo de progreso, tarjetas, formato numérico en español
  ├── ui/home/       Pantalla Hoy + ViewModel
  ├── ui/voice/      Asistente de voz
  ├── ui/progress/   Informes y gráficos
  ├── ui/rewards/    Logros
  ├── ui/settings/   Ajustes, objetivo y catálogo
  └── (paso 3-4)     voice/ (SpeechRecognizer, TTS), work/ (WorkManager)
```

La regla de dependencias es `app → data → domain` y `app → domain`. El dominio no conoce Room ni Android.

## 3. Modelo de datos (Room, versión 1)

| Tabla | Entidad | Para qué |
|---|---|---|
| `drink_types` | `DrinkTypeEntity` | Catálogo editable. Cada fila es una bebida **con su ración** (caña 200 ml 5 %, copa de vino 150 ml 13 %...). Precio y calorías por ración. `isQuickAdd` marca los botones de la Home. Se archiva en lugar de borrar. |
| `consumption_logs` | `ConsumptionLogEntity` | Cada consumo. Guarda una **copia** de volumen, graduación, precio y calorías en el momento del registro, para que editar el catálogo no cambie el histórico. `quantity` admite decimales (media copa). `source`: manual, rápido o voz. Índice por fecha. |
| `user_goals` | `UserGoalEntity` | Objetivo (reducción o abstinencia), límites diario y semanal en UBE, línea base semanal (UBE, € y kcal) y etapa actual. Solo uno activo; los anteriores quedan como histórico. |
| `milestones` | `MilestoneEntity` | Hitos de salud (umbral en horas), ahorro (en €) y racha (en días). `unlockedAt` nulo = bloqueado. Clave única estable (`health_24h`, `savings_50`...). |

Las fechas se guardan como `Long` (milisegundos para `Instant`, días para `LocalDate`). Los enums se guardan por nombre. El esquema se exporta a `data/schemas/` para poder escribir migraciones.

## 4. Motor de cálculo (paso 2)

Funciones puras en `:domain`, con tests:

- **Gramos de alcohol puro:** `g = ml × graduación × 0,8 / 100` (0,8 g/ml es la densidad del etanol).
- **UBE (España):** `UBE = g / 10`.
- **Totales por día:** ml, gramos, UBE, gasto y calorías, agrupando por día local del usuario (el "día" termina a las 6:00 para que una noche no se parta en dos; configurable).
- **Ahorro:** `línea base semanal (€) × semanas transcurridas − gasto real`, nunca negativo en pantalla.
- **Calorías evitadas:** igual que el ahorro, con kcal.
- **Racha:** días seguidos cumpliendo el límite diario (o sin consumo, en abstinencia).
- **Hitos de salud:** horas desde el último consumo frente al umbral de cada hito.

## 5. Parser de voz (paso 3)

Reconocimiento con `SpeechRecognizer` en `es-ES` (preferencia por modelo offline cuando el dispositivo lo tiene) y respuesta con `TextToSpeech`. La interpretación es local y por reglas, en tres fases:

1. **Normalizar:** minúsculas, sin tildes, números escritos a cifras (`una`, `un`, `dos`, `media` → 1, 1, 2, 0,5), quitar muletillas.
2. **Detectar intención** con patrones:
   - `ADD`: añade, apunta, anota, me he tomado, me tomé, llevo...
   - `QUERY_TODAY`: cómo voy, cuánto llevo, qué tal hoy...
   - `UNDO`: borra lo último, deshaz, me he equivocado...
3. **Extraer entidades** para `ADD`: cantidad + bebida + ración opcional, cruzando con el catálogo mediante un diccionario de sinónimos.

```kotlin
sealed interface VoiceCommand {
    data class Add(val quantity: Double, val drinkTypeId: Long) : VoiceCommand
    data object QueryToday : VoiceCommand
    data object UndoLast : VoiceCommand
    data class Unknown(val text: String) : VoiceCommand
}

class VoiceCommandParser(private val catalog: List<DrinkType>) {

    private val addVerbs = Regex("""\b(anade|apunta|anota|pon|me he tomado|me tome|llevo|he bebido)\b""")
    private val queryToday = Regex("""\b(como voy|cuanto llevo|que tal (voy|hoy))\b""")
    private val undo = Regex("""\b(borra|deshaz|quita) (lo|el) ultimo\b|\bme he equivocado\b""")
    private val quantity = Regex("""\b(\d+(?:[.,]\d+)?|un|una|uno|dos|tres|cuatro|cinco|media)\b""")

    // Sinónimo -> (categoría, ración preferida)
    private val synonyms = mapOf(
        "cana" to (BEER to "caña"), "cerveza" to (BEER to "caña"), "birra" to (BEER to "caña"),
        "tercio" to (BEER to "tercio"), "botellin" to (BEER to "tercio"), "pinta" to (BEER to "pinta"),
        "tinto" to (WINE to "copa"), "vino" to (WINE to "copa"), "blanco" to (WINE to "copa"),
        "whisky" to (SPIRITS to "vaso"), "gin" to (SPIRITS to "copa"), "ginebra" to (SPIRITS to "copa"),
        "cubata" to (SPIRITS to "copa"), "copa" to (SPIRITS to "copa"), "chupito" to (SPIRITS to "chupito"),
    )

    fun parse(raw: String): VoiceCommand {
        val text = normalize(raw)
        if (undo.containsMatchIn(text)) return VoiceCommand.UndoLast
        if (queryToday.containsMatchIn(text)) return VoiceCommand.QueryToday
        if (!addVerbs.containsMatchIn(text) && synonyms.keys.none { it in text }) return VoiceCommand.Unknown(raw)

        val qty = quantity.find(text)?.value?.toQuantity() ?: 1.0
        // La coincidencia más específica gana: "copa de tinto" -> vino, no destilado.
        val match = synonyms.entries
            .filter { Regex("""\b${it.key}s?\b""").containsMatchIn(text) }
            .maxByOrNull { if (it.value.first == SPIRITS && it.key == "copa") 0 else it.key.length }
            ?: return VoiceCommand.Unknown(raw)
        val drink = catalog.bestMatch(category = match.value.first, serving = match.value.second, text = text)
            ?: return VoiceCommand.Unknown(raw)
        return VoiceCommand.Add(qty, drink.id)
    }
}
```

Respuestas habladas con plantillas empáticas y sin juicio, construidas con el resumen del día:

- Dentro del objetivo: *«Anotada una caña de cerveza. Llevas 1,5 UBE hoy, seguimos dentro de tu objetivo.»*
- Cerca del límite: *«Apuntado. Llevas 3,5 de 4 UBE. ¿Te apetece pasarte a algo sin alcohol?»*
- Por encima: *«Lo he anotado. Hoy has pasado tu límite; mañana es otro día y aquí estaré.»*
- No entendido: *«No te he entendido bien. Puedes decir, por ejemplo, "apunta una cerveza".»*

Si la frase es ambigua (p. ej. "una copa"), el asistente pregunta *«¿De vino o un combinado?»* en lugar de adivinar.

## 6. Pantallas (UX)

Maquetas: propuesta visual en el canvas de diseño del proyecto.

| Pantalla | Componentes clave |
|---|---|
| **Hoy** | Anillo de progreso (UBE y gramos frente al límite), tarjetas de racha y ahorro, rejilla de registro rápido de 4 botones grandes, micrófono central elevado en la barra inferior. |
| **Asistente de voz** | Pantalla completa oscura, conversación en burbujas, onda de audio, botón de micrófono de 104 dp, acciones rápidas ("Deshacer") y alternativa escrita. |
| **Progreso** | Selector semana/mes, barras de gramos por día con línea de límite, totales (g, litros, días sin beber), reparto por tipo de bebida y tarjeta de franja crítica. |
| **Logros** | Racha actual y mejor racha, próximo hito de ahorro con barra de progreso, línea de hitos de salud desbloqueados y pendientes. |
| **Ajustes** | Objetivo y etapas, catálogo de bebidas editable, avisos y horarios críticos, privacidad. |
| **Onboarding** (paso 2) | 3 pantallas: consumo habitual, gasto medio, meta (reducción por etapas o abstinencia). |

Principios: cifras grandes, objetivos táctiles de 48 dp o más, acciones principales en la mitad inferior para usar con el pulgar, contraste AA y nunca rojo para juzgar (el naranja solo avisa de que se ha superado el límite).

## 7. Plan por pasos

1. **Diseño y base del proyecto** (este paso).
2. **Modelo de datos y motor de cálculo:** cálculos con tests, casos de uso, onboarding, Home funcional con registro en un toque.
3. **Asistente de voz:** `SpeechRecognizer`, parser, respuestas con TTS.
4. **Recompensas, gráficos y avisos:** rachas e hitos, gráficos con Vico, franjas críticas, notificaciones con WorkManager.
