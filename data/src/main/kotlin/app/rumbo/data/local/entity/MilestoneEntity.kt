package app.rumbo.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import app.rumbo.domain.model.MilestoneType
import java.time.Instant

@Entity(tableName = "milestones", indices = [Index(value = ["key"], unique = true)])
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val key: String,
    val type: MilestoneType,
    val title: String,
    val description: String,
    val threshold: Double,
    val unlockedAt: Instant?,
)
