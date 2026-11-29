package cat.coeli.alerts.ddd.domain

internal class InMemoryAggregateRepository<Id, S>(
    private val aggregate: Aggregate<Id, S, *, *, *>,
) : AggregateRepository<Id, S> {
    var states: Map<Id, S> = emptyMap()
        private set

    var events: Map<Id, List<Event>> = emptyMap()
        private set

    override suspend fun loadOrCreate(id: Id): S = states[id] ?: aggregate.initialState()

    override suspend fun store(id: Id, state: S, events: List<Event>) {
        states = states + (id to state)
        this.events = this.events + (id to this.events[id].orEmpty() + events)
    }
}
