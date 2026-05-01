package entity;


import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests behavior of the [CardValue] enum
 */
class CardValueTest {
    /**
     * tests string representation of the [CardValue] enum
     */
    @Test
    fun toStringReturnsQForQueen() {
        assertEquals("Q", CardValue.QUEEN.toString())
    }
}
