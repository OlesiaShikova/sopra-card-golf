package entity
import org.junit.jupiter.api.assertThrows
import kotlin.test.*

/**
 * Tests basic functionality of the [Game] class
 */
class GameTest {
    private val players = mutableListOf(Player("Olesia"),
                                        Player("Chris"),
                                        Player("Dachi"),
                                        Player("Manel"),
                                        Player("Moritz"),
                                        Player("Tran Ahn"),
                                        Player("Mohamed"),
                                        Player("Xuehan"),
                                        Player("Raaj"),
                                        Player("An"))
    /**
     * Ensures that in the [Game] can not be more than 4 people
     * and throws an exception when too many players are provided.
     */
    @Test
    fun gameWith10PlayersThrowsException() {
        assertThrows<IllegalArgumentException> { Game(
            players = players,
            currentPlayer = players[0],
        ) }
    }
}