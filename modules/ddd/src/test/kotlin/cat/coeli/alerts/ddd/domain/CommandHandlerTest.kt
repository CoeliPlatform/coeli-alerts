package cat.coeli.alerts.ddd.domain

import arrow.core.left
import arrow.core.right
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class CommandHandlerTest {
    private val counter = Counter(limit = 10)
    private val repository = InMemoryAggregateRepository(counter)
    private val handler = CommandHandler(counter, repository)

    @Test
    fun handleStartsANewAggregateFromItsInitialState() = runTest {
        val result = handler.handle(Increment("a", amount = 3))

        assertEquals(listOf(Incremented(3)).right(), result)
        assertEquals(mapOf("a" to 3), repository.states)
    }

    @Test
    fun handleStoresTheStateEvolvedWithTheEventsOfAnAcceptedCommand() = runTest {
        handler.handle(Increment("a", amount = 3))

        handler.handle(Increment("a", amount = 4))

        assertEquals(mapOf("a" to 7), repository.states)
        assertEquals(mapOf("a" to listOf(Incremented(3), Incremented(4))), repository.events)
    }

    @Test
    fun handleKeepsEachAggregateApart() = runTest {
        handler.handle(Increment("a", amount = 3))

        handler.handle(Increment("b", amount = 4))

        assertEquals(mapOf("a" to 3, "b" to 4), repository.states)
    }

    @Test
    fun handleStoresNothingWhenTheAggregateRejectsTheCommand() = runTest {
        handler.handle(Increment("a", amount = 8))

        val result = handler.handle(Increment("a", amount = 3))

        assertEquals(LimitExceeded(10).left(), result)
        assertEquals(mapOf("a" to 8), repository.states)
        assertEquals(mapOf("a" to listOf(Incremented(8))), repository.events)
    }
}
