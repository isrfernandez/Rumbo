package app.rumbo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.rumbo.domain.model.GoalMode
import java.time.LocalDate

@Entity(tableName = "user_goals")
data class UserGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: GoalMode,
    val dailyLimitUbe: Double,
    val weeklyLimitUbe: Double,
    val baselineWeeklyUbe: Double,
    val baselineWeeklySpend: Double,
    val baselineWeeklyKcal: Int,
    val startDate: LocalDate,
    val currentStage: Int,
    val isActive: Boolean,
)
