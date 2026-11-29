package cat.coeli.alerts.ddd.domain

import arrow.core.raise.Raise
import arrow.core.raise.context.ensure
import arrow.core.raise.context.ensureNotNull

/** Stores the aggregate only when it accepts the command; a rejection leaves it untouched. */
internal class CommandHandler<
    Id,
    S,
    CC : AggregateCommand<Id>,
    IC : InstanceCommand<Id>,
    E : Event,
    R : Rejection,
>(
    private val aggregate: Aggregate<Id, S, CC, IC, E, R>,
    private val repository: AggregateRepository<Id, S, E>,
) {
    context(_: Raise<R>)
    suspend fun create(command: CC): List<E> {
        val (id, state, events) = aggregate.handle(command)
        ensure(repository.load(id) == null) { aggregate.alreadyExists(id) }
        return store(id, state, events)
    }

    context(_: Raise<R>)
    suspend fun handle(command: IC): List<E> =
        with(aggregate) {
            val state =
                ensureNotNull(repository.load(command.aggregateId)) {
                    notFound(command.aggregateId)
                }
            store(command.aggregateId, state, state.handle(command))
        }

    private suspend fun store(id: Id, state: S, events: List<E>): List<E> {
        repository.store(id, with(aggregate) { state.apply(events) }, events)
        return events
    }
}
