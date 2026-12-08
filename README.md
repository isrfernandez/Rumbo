# Rumbo

App Android para acompañar la reducción o el abandono del consumo de alcohol: registro en un toque o por voz, cálculo riguroso de gramos y UBE, recompensas e informes. Todo se queda en el móvil.

## Abrir el proyecto

1. Android Studio actualizado (compatible con Android Gradle Plugin 9.5 y Gradle 9.6).
2. `File > Open` y elige la carpeta del repositorio. Android Studio descargará Gradle y las dependencias.
3. Ejecuta la configuración `app` en un móvil o emulador con Android 8.0 (API 26) o superior.

Desde terminal:

```bash
./gradlew :app:assembleDebug      # APK de depuración
./gradlew :domain:test            # tests del dominio (no necesitan Android)
```

## Estructura

- `domain/`: Kotlin puro. Modelos, interfaces de repositorio, motor de cálculo y parser de voz.
- `data/`: Room, catálogo precargado e implementación de los repositorios.
- `app/`: Jetpack Compose, navegación y servicios de Android.

Los detalles están en [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Estado

- Paso 1: base del proyecto, tema, navegación y base de datos con el catálogo y los hitos precargados.
- Paso 2: motor de cálculo con tests, onboarding (consumo habitual y meta) y pantalla Hoy funcional con el diseño v2: anillo animado, racha, ahorro, calorías, registro en un toque con vibración y deshacer.
