package cat.coeli.alerts.ddd.domain

internal class InMemoryAggregateRepository<Id, S, E : Event> : AggregateRepository<Id, S, E> {
    var states: Map<Id, S> = emptyMap()
        private set

    var events: Map<Id, List<E>> = emptyMap()
        private set

    override suspend fun load(id: Id): S? = states[id]

    override suspend fun store(id: Id, state: S, events: List<E>) {
        states = states + (id to state)
        this.events += id to this.events[id].orEmpty() + events
    }
}
