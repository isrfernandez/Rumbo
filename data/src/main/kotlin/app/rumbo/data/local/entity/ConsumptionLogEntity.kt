package app.rumbo.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import app.rumbo.domain.model.ConsumptionSource
import java.time.Instant

@Entity(
    tableName = "consumption_logs",
    foreignKeys = [
        ForeignKey(
            entity = DrinkTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["drinkTypeId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("drinkTypeId"), Index("consumedAt")],
)
data class ConsumptionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drinkTypeId: Long,
    val quantity: Double,
    val volumeMl: Int,
    val abvPercent: Double,
    val price: Double,
    val kcal: Int,
    val consumedAt: Instant,
    val source: ConsumptionSource,
    val note: String?,
)
