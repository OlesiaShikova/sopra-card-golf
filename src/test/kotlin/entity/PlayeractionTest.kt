package entity
import kotlin.test.*
import org.junit.jupiter.api.Test


/**
 * Tests basic functionality of the [Playeraction] class
 */
class PlayeractionTest {
    /**
     * Verifies that the [Playeraction] enum defines exactly four possible actions.
     */
    @Test
    fun enumContainsExactly4Actions() {
        assertEquals(4, Playeraction.entries.size)
    }
}