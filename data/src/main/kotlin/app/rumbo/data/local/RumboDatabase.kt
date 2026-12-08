package app.rumbo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import app.rumbo.data.local.dao.ConsumptionLogDao
import app.rumbo.data.local.dao.DrinkTypeDao
import app.rumbo.data.local.dao.MilestoneDao
import app.rumbo.data.local.dao.UserGoalDao
import app.rumbo.data.local.entity.ConsumptionLogEntity
import app.rumbo.data.local.entity.DrinkTypeEntity
import app.rumbo.data.local.entity.MilestoneEntity
import app.rumbo.data.local.entity.UserGoalEntity

@Database(
    entities = [
        DrinkTypeEntity::class,
        ConsumptionLogEntity::class,
        UserGoalEntity::class,
        MilestoneEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class RumboDatabase : RoomDatabase() {
    abstract fun drinkTypeDao(): DrinkTypeDao
    abstract fun consumptionLogDao(): ConsumptionLogDao
    abstract fun userGoalDao(): UserGoalDao
    abstract fun milestoneDao(): MilestoneDao

    companion object {
        const val NAME = "rumbo.db"
    }
}
