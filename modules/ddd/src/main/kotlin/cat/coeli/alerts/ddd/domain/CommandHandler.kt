package cat.coeli.alerts.ddd.domain

import arrow.core.Either
import arrow.core.raise.either

/** Stores the aggregate only when it accepts the command; a rejection leaves it untouched. */
internal class CommandHandler<Id, S, C : Command<Id>, E : Event, R : Rejection>(
    private val aggregate: Aggregate<Id, S, C, E, R>,
    private val repository: AggregateRepository<Id, S>,
) {
    suspend fun handle(command: C): Either<R, List<E>> = either {
        val state = repository.loadOrCreate(command.aggregateId)
        val events = aggregate.handle(state, command)
        repository.store(command.aggregateId, state.apply(events), events)
        events
    }

    private fun S.apply(events: List<E>): S = events.fold(this, aggregate::apply)
}
