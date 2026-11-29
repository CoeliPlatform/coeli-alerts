package cat.coeli.alerts.ddd.domain

import arrow.core.raise.Raise
import arrow.core.raise.context.ensure

internal data class CreateCounter(val id: String, val start: Int) : AggregateCommand<String>

internal data class Increment(override val aggregateId: String, val amount: Int) :
    InstanceCommand<String>

internal sealed interface CounterEvent : Event

internal data class CounterCreated(val start: Int) : CounterEvent

internal data class Incremented(val amount: Int) : CounterEvent

internal sealed interface CounterRejection : Rejection

internal data class LimitExceeded(val limit: Int) : CounterRejection

internal data class CounterNotFound(val id: String) : CounterRejection

internal data class CounterAlreadyExists(val id: String) : CounterRejection

/** An example aggregate: a counter that never goes above [limit]. */
internal class Counter(private val limit: Int) :
    Aggregate<String, Int, CreateCounter, Increment, CounterEvent, CounterRejection> {
    context(_: Raise<CounterRejection>)
    override fun handle(command: CreateCounter): Triple<String, Int, List<CounterEvent>> {
        ensure(command.start <= limit) { LimitExceeded(limit) }
        return Triple(command.id, 0, listOf(CounterCreated(command.start)))
    }

    context(_: Raise<CounterRejection>)
    override fun Int.handle(command: Increment): List<CounterEvent> {
        ensure(this + command.amount <= limit) { LimitExceeded(limit) }
        return listOf(Incremented(command.amount))
    }

    override fun Int.apply(event: CounterEvent): Int =
        when (event) {
            is CounterCreated -> event.start
            is Incremented -> this + event.amount
        }

    override fun notFound(id: String): CounterRejection = CounterNotFound(id)

    override fun alreadyExists(id: String): CounterRejection = CounterAlreadyExists(id)
}
