package cat.coeli.alerts.ddd.domain

internal interface AggregateRepository<Id, S, E : Event> {
    /** Returns null when no aggregate with that id has been stored. */
    suspend fun load(id: Id): S?

    suspend fun store(id: Id, state: S, events: List<E>)
}
