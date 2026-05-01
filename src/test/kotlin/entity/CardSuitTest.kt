package entity
import kotlin.test.*

/**
 * Tests the [CardSuit] enum
 */
class CardSuitTest {
    /**
     * ensure that all four standard suits
     * (hearts, diamonds, clubs, spades) are defined and accessible.
     */
    @Test
    fun allFourSuitsArePresent() {
        val suits = CardSuit.entries.toSet()
        assertTrue(suits.containsAll(setOf(CardSuit.HEARTS,
                                           CardSuit.DIAMONDS,
                                           CardSuit.CLUBS,
                                           CardSuit.SPADES)))
    }
}