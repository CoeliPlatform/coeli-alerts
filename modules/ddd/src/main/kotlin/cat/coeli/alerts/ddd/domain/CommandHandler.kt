package cat.coeli.alerts.ddd.domain

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.ensureNotNull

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
    suspend fun create(command: CC): Either<R, List<E>> = either {
        val (id, state, events) = aggregate.handle(command)
        ensure(repository.load(id) == null) { aggregate.alreadyExists(id) }
        store(id, state, events)
    }

    suspend fun handle(command: IC): Either<R, List<E>> =
        with(aggregate) {
            either {
                val state =
                    ensureNotNull(repository.load(command.aggregateId)) {
                        notFound(command.aggregateId)
                    }
                store(command.aggregateId, state, state.handle(command))
            }
        }

    private suspend fun store(id: Id, state: S, events: List<E>): List<E> {
        repository.store(id, with(aggregate) { state.apply(events) }, events)
        return events
    }
}
