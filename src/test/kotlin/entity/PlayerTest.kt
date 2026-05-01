package entity
import kotlin.test.*
import kotlin.test.Test

/**
 * Tests basic functionality of the [Player] class
 */
class PlayerTest {
    private val name = "Mark"
    private val player = Player(name)

    /**
     *  * ensure that the player's name is stored correctly.
     *  */
    @Test
    fun correctName() {
        assertEquals(name, player.name)
    }
}