package cat.coeli.alerts.ddd.domain

import arrow.core.left
import arrow.core.raise.either
import arrow.core.right
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class CommandHandlerTest {
    private val counter = Counter(limit = 10)
    private val repository = InMemoryAggregateRepository<String, Int, CounterEvent>()
    private val handler = CommandHandler(counter, repository)

    private suspend fun create(command: CreateCounter) = either { handler.create(command) }

    private suspend fun handle(command: Increment) = either { handler.handle(command) }

    @Test
    fun createStoresTheNewAggregateEvolvedWithItsEvents() = runTest {
        val result = create(CreateCounter("a", start = 3))

        assertEquals(listOf(CounterCreated(3)).right(), result)
        assertEquals(mapOf("a" to 3), repository.states)
    }

    @Test
    fun createStoresNothingWhenTheAggregateRejectsTheCommand() = runTest {
        val result = create(CreateCounter("a", start = 11))

        assertEquals(LimitExceeded(10).left(), result)
        assertEquals(emptyMap(), repository.states)
    }

    @Test
    fun createRejectsACommandForAnAggregateThatAlreadyExists() = runTest {
        create(CreateCounter("a", start = 3))

        val result = create(CreateCounter("a", start = 5))

        assertEquals(CounterAlreadyExists("a").left(), result)
        assertEquals(mapOf("a" to 3), repository.states)
        assertEquals(mapOf("a" to listOf<CounterEvent>(CounterCreated(3))), repository.events)
    }

    @Test
    fun handleStoresTheStateEvolvedWithTheEventsOfAnAcceptedCommand() = runTest {
        create(CreateCounter("a", start = 3))

        val result = handle(Increment("a", amount = 4))

        assertEquals(listOf(Incremented(4)).right(), result)
        assertEquals(mapOf("a" to 7), repository.states)
        assertEquals(mapOf("a" to listOf(CounterCreated(3), Incremented(4))), repository.events)
    }

    @Test
    fun handleStoresNothingWhenTheAggregateRejectsTheCommand() = runTest {
        create(CreateCounter("a", start = 8))

        val result = handle(Increment("a", amount = 3))

        assertEquals(LimitExceeded(10).left(), result)
        assertEquals(mapOf("a" to 8), repository.states)
        assertEquals(mapOf("a" to listOf<CounterEvent>(CounterCreated(8))), repository.events)
    }

    @Test
    fun handleRejectsACommandForAnAggregateThatDoesNotExist() = runTest {
        val result = handle(Increment("x", amount = 3))

        assertEquals(CounterNotFound("x").left(), result)
        assertEquals(emptyMap(), repository.states)
    }

    @Test
    fun handleKeepsEachAggregateApart() = runTest {
        create(CreateCounter("a", start = 3))
        create(CreateCounter("b", start = 4))

        handle(Increment("a", amount = 2))

        assertEquals(mapOf("a" to 5, "b" to 4), repository.states)
    }
}
