package cat.coeli.alerts.ddd.domain

internal interface Command<Id> {
    val aggregateId: Id
}
