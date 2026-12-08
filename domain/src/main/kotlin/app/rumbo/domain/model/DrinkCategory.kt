package app.rumbo.domain.model

/** Familia de bebida. Sirve para agrupar en informes y para que el parser de voz reconozca sinónimos. */
enum class DrinkCategory {
    BEER,
    WINE,
    SPIRITS,
    CIDER,
    OTHER,
}
