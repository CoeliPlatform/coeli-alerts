package cat.coeli.alerts.ddd.domain

internal interface AggregateRepository<Id, S> {
    /** Returns the initial state when no aggregate with that id has been stored. */
    suspend fun loadOrCreate(id: Id): S

    suspend fun store(id: Id, state: S, events: List<Event>)
}
