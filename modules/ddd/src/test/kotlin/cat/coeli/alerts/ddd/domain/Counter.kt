package cat.coeli.alerts.ddd.domain

import arrow.core.raise.Raise
import arrow.core.raise.context.ensure

internal data class Increment(override val aggregateId: String, val amount: Int) : Command<String>

internal data class Incremented(val amount: Int) : Event

internal data class LimitExceeded(val limit: Int) : Rejection

/** An example aggregate: a counter that never goes above [limit]. */
internal class Counter(private val limit: Int) :
    Aggregate<String, Int, Increment, Incremented, LimitExceeded> {
    override fun initialState(): Int = 0

    context(_: Raise<LimitExceeded>)
    override fun handle(state: Int, command: Increment): List<Incremented> {
        ensure(state + command.amount <= limit) { LimitExceeded(limit) }
        return listOf(Incremented(command.amount))
    }

    override fun apply(state: Int, event: Incremented): Int = state + event.amount
}
