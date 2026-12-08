package app.rumbo.data.local

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate

/** Room guarda los enums por nombre de forma nativa; aquí solo convertimos fechas. */
class Converters {
    @TypeConverter
    fun instantToLong(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun longToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun localDateToLong(value: LocalDate?): Long? = value?.toEpochDay()

    @TypeConverter
    fun longToLocalDate(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)
}
