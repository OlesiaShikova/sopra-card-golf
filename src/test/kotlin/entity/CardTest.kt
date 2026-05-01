package entity
import kotlin.test.*

/**
 * Tests basic functionality of the [Card] class
 */
class CardTest {
    private val value = CardValue.KING
    private val suit = CardSuit.HEARTS
    private val card = Card(cardValue = value, cardSuit =  suit)

    /**
     * Verifies that a [Card] instance correctly stores and exposes
     * its assigned value
     */
    @Test
    fun valueIsStoredCorrectly() {
        assertEquals(CardValue.KING, card.cardValue)
    }
}