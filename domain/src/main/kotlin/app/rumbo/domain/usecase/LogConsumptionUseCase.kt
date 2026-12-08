package app.rumbo.domain.usecase

import app.rumbo.domain.calc.AlcoholMath
import app.rumbo.domain.calc.DayStatusResolver
import app.rumbo.domain.calc.DrinkingDay
import app.rumbo.domain.calc.Totals
import app.rumbo.domain.model.Consumption
import app.rumbo.domain.model.ConsumptionSource
import app.rumbo.domain.model.DayStatus
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.repository.ConsumptionRepository
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.repository.GoalRepository
import java.time.Clock
import javax.inject.Inject

/** Resultado de registrar un consumo, con lo necesario para dar feedback (visual o por voz). */
data class LogResult(
    val consumptionId: Long,
    val drink: DrinkType,
    val quantity: Double,
    val addedUbe: Double,
    val todayUbe: Double,
    val dailyLimitUbe: Double,
    val status: DayStatus,
)

class LogConsumptionUseCase @Inject constructor(
    private val drinkTypes: DrinkTypeRepository,
    private val consumptions: ConsumptionRepository,
    private val goals: GoalRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(
        drinkTypeId: Long,
        quantity: Double = 1.0,
        source: ConsumptionSource = ConsumptionSource.MANUAL,
    ): LogResult? {
        require(quantity > 0) { "La cantidad debe ser positiva" }
        val drink = drinkTypes.getById(drinkTypeId) ?: return null
        val now = clock.instant()
        val id = consumptions.add(
            Consumption(
                drinkTypeId = drink.id,
                quantity = quantity,
                volumeMl = drink.volumeMl,
                abvPercent = drink.abvPercent,
                price = drink.price,
                kcal = drink.kcal,
                consumedAt = now,
                source = source,
            ),
        )
        val day = DrinkingDay(clock.zone)
        val today = day.dateOf(now)
        val todayUbe = Totals.of(consumptions.getBetween(day.startOf(today), day.endOf(today))).ube
        val goal = goals.getActive()
        return LogResult(
            consumptionId = id,
            drink = drink,
            quantity = quantity,
            addedUbe = AlcoholMath.ube(drink, quantity),
            todayUbe = todayUbe,
            dailyLimitUbe = goal?.dailyLimitUbe ?: 0.0,
            status = goal?.let { DayStatusResolver.resolve(it, todayUbe) } ?: DayStatus.ON_TRACK,
        )
    }
}

class UndoConsumptionUseCase @Inject constructor(
    private val consumptions: ConsumptionRepository,
) {
    suspend operator fun invoke(consumptionId: Long) = consumptions.delete(consumptionId)
}
