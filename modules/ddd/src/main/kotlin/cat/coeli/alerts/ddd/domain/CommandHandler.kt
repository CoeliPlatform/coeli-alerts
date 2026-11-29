package cat.coeli.alerts.ddd.domain

import arrow.core.Either

/** Stores the aggregate only when it accepts the command; a rejection leaves it untouched. */
internal class CommandHandler<Id, S, C : Command<Id>, E : Event, R : Rejection>(
    private val aggregate: Aggregate<Id, S, C, E, R>,
    private val repository: AggregateRepository<Id, S>,
) {
    suspend fun handle(command: C): Either<R, List<E>> {
        val state = repository.loadOrCreate(command.aggregateId)
        return aggregate.handle(state, command).onRight { events ->
            repository.store(command.aggregateId, events.fold(state, aggregate::apply), events)
        }
    }
}
