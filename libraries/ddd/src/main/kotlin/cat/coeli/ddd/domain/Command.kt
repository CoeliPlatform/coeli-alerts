package cat.coeli.ddd.domain

internal sealed interface Command<Id>

internal interface InstanceCommand<Id> : Command<Id> {
    val aggregateId: Id
}

internal interface AggregateCommand<Id> : Command<Id>
