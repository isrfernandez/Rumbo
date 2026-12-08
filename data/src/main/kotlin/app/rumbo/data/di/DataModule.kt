package app.rumbo.data.di

import android.content.Context
import androidx.room.Room
import app.rumbo.data.local.RumboDatabase
import app.rumbo.data.local.dao.ConsumptionLogDao
import app.rumbo.data.local.dao.DrinkTypeDao
import app.rumbo.data.local.dao.MilestoneDao
import app.rumbo.data.local.dao.UserGoalDao
import app.rumbo.data.local.seed.DatabaseSeeder
import app.rumbo.data.repository.ConsumptionRepositoryImpl
import app.rumbo.data.repository.DrinkTypeRepositoryImpl
import app.rumbo.data.repository.GoalRepositoryImpl
import app.rumbo.data.repository.MilestoneRepositoryImpl
import app.rumbo.domain.repository.ConsumptionRepository
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.repository.GoalRepository
import app.rumbo.domain.repository.MilestoneRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        self: Provider<RumboDatabase>,
    ): RumboDatabase = Room.databaseBuilder(context, RumboDatabase::class.java, RumboDatabase.NAME)
        .addCallback(DatabaseSeeder(self))
        .build()

    @Provides fun provideDrinkTypeDao(db: RumboDatabase): DrinkTypeDao = db.drinkTypeDao()
    @Provides fun provideConsumptionLogDao(db: RumboDatabase): ConsumptionLogDao = db.consumptionLogDao()
    @Provides fun provideUserGoalDao(db: RumboDatabase): UserGoalDao = db.userGoalDao()
    @Provides fun provideMilestoneDao(db: RumboDatabase): MilestoneDao = db.milestoneDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindDrinkTypeRepository(impl: DrinkTypeRepositoryImpl): DrinkTypeRepository
    @Binds abstract fun bindConsumptionRepository(impl: ConsumptionRepositoryImpl): ConsumptionRepository
    @Binds abstract fun bindGoalRepository(impl: GoalRepositoryImpl): GoalRepository
    @Binds abstract fun bindMilestoneRepository(impl: MilestoneRepositoryImpl): MilestoneRepository
}
