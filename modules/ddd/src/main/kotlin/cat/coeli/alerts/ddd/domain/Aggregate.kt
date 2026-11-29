package cat.coeli.alerts.ddd.domain

import arrow.core.raise.Raise

/** [handle] decides which events a command produces; [apply] is the only way the state changes. */
internal interface Aggregate<
    Id,
    S,
    CC : AggregateCommand<Id>,
    IC : InstanceCommand<Id>,
    E : Event,
    R : Rejection,
> {
    /** Returns the id of the new aggregate, the state the events apply to, and the events. */
    context(_: Raise<R>)
    fun handle(command: CC): Triple<Id, S, List<E>>

    context(_: Raise<R>)
    fun S.handle(command: IC): List<E>

    fun S.apply(event: E): S

    fun S.apply(events: List<E>): S = events.fold(this) { acc, e -> acc.apply(e) }

    /** The rejection of an instance command whose aggregate doesn't exist. */
    fun notFound(id: Id): R

    /** The rejection of a creation command whose aggregate already exists. */
    fun alreadyExists(id: Id): R
}
