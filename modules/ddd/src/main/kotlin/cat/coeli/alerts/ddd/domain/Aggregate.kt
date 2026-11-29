package cat.coeli.alerts.ddd.domain

import arrow.core.Either

/** [handle] decides which events a command produces; [apply] is the only way the state changes. */
internal interface Aggregate<Id, S, C : Command<Id>, E : Event, R : Rejection> {
    fun initialState(): S

    fun handle(state: S, command: C): Either<R, List<E>>

    fun apply(state: S, event: E): S
}
