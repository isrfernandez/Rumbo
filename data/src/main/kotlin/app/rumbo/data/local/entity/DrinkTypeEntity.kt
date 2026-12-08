package app.rumbo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.rumbo.domain.model.DrinkCategory

@Entity(tableName = "drink_types")
data class DrinkTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: DrinkCategory,
    val servingName: String,
    val volumeMl: Int,
    val abvPercent: Double,
    val price: Double,
    val kcal: Int,
    val isQuickAdd: Boolean,
    val sortOrder: Int,
    val isArchived: Boolean,
)
