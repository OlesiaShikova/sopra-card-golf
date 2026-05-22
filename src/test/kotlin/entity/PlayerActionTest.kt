package entity
import org.junit.jupiter.api.Assertions.assertEquals
import kotlin.test.*
import org.junit.jupiter.api.Test


/**
 * Tests basic functionality of the [PlayerAction] class
 */
class PlayerActionTest {
    /**
     * Verifies that the [PlayerAction] enum defines exactly four possible actions.
     */
    @Test
    fun enumContainsExactly4Actions() {
        assertEquals(4, PlayerAction.values().size)
    }
}