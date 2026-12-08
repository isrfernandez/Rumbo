package app.rumbo.domain.usecase

import app.rumbo.domain.calc.Baseline
import app.rumbo.domain.model.Consumption
import app.rumbo.domain.model.DayStatus
import app.rumbo.domain.model.DrinkCategory
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import app.rumbo.domain.repository.ConsumptionRepository
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.repository.GoalRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DashboardUseCaseTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-08T19:00:00Z"), ZoneId.of("Europe/Madrid"))
    private val caña = DrinkType(1, "Caña de cerveza", DrinkCategory.BEER, "caña", 200, 5.0, 2.0, 85)

    private val drinks = object : DrinkTypeRepository {
        override fun observeActive(): Flow<List<DrinkType>> = flowOf(listOf(caña))
        override fun observeQuickAdd(): Flow<List<DrinkType>> = flowOf(listOf(caña))
        override suspend fun getById(id: Long) = caña.takeIf { it.id == id }
        override suspend fun getAllActive() = listOf(caña)
        override suspend fun upsert(drinkType: DrinkType) = drinkType.id
        override suspend fun archive(id: Long) = Unit
    }

    private val store = MutableStateFlow<List<Consumption>>(emptyList())
    private val consumptions = object : ConsumptionRepository {
        override fun observeBetween(from: Instant, to: Instant) =
            store.map { l -> l.filter { !it.consumedAt.isBefore(from) && it.consumedAt.isBefore(to) } }
        override suspend fun getBetween(from: Instant, to: Instant) =
            store.value.filter { !it.consumedAt.isBefore(from) && it.consumedAt.isBefore(to) }
        override suspend fun getLast() = store.value.maxByOrNull { it.consumedAt }
        override suspend fun add(consumption: Consumption): Long {
            val id = store.value.size + 1L
            store.value = store.value + consumption.copy(id = id)
            return id
        }
        override suspend fun delete(id: Long) { store.value = store.value.filterNot { it.id == id } }
    }

    private val goalFlow = MutableStateFlow<UserGoal?>(null)
    private val goals = object : GoalRepository {
        override fun observeActive() = goalFlow
        override suspend fun getActive() = goalFlow.value
        override suspend fun save(goal: UserGoal): Long { goalFlow.value = goal; return 1 }
    }

    @Test fun `sin objetivo no hay resumen`() = runTest {
        assertNull(ObserveDashboardUseCase(goals, consumptions, clock)().first())
    }

    @Test fun `registrar, resumir y deshacer`() = runTest {
        SaveGoalUseCase(goals, clock)(GoalMode.REDUCE, 2.0, Baseline(21.0, 70.0, 3500))

        val log = LogConsumptionUseCase(drinks, consumptions, goals, clock)
        val first = log(caña.id)!!
        assertEquals(0.8, first.todayUbe, 1e-9)
        assertEquals(DayStatus.ON_TRACK, first.status)
        val second = log(caña.id, quantity = 2.0)!!
        assertEquals(2.4, second.todayUbe, 1e-9)
        assertEquals(DayStatus.OVER_LIMIT, second.status)

        val dashboard = ObserveDashboardUseCase(goals, consumptions, clock)().filterNotNull().first()
        assertEquals(2, dashboard.today.count)
        assertEquals(6.0, dashboard.today.spend, 1e-9)
        assertEquals(0, dashboard.currentStreak)

        UndoConsumptionUseCase(consumptions)(second.consumptionId)
        val after = ObserveDashboardUseCase(goals, consumptions, clock)().filterNotNull().first()
        assertEquals(0.8, after.today.ube, 1e-9)
        assertEquals(1, after.currentStreak)
    }

    @Test fun `mensaje empatico tras registrar`() {
        val r = LogResult(1, caña, 1.0, 0.8, 1.5, 4.0, DayStatus.ON_TRACK)
        assertEquals("Anotada: caña de cerveza. Llevas 1,5 UBE hoy, dentro de tu objetivo.", FeedbackMessages.afterLog(r))
    }
}
