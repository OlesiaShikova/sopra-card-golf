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
        assertEquals("10", CardValue.QUEEN.toString())
    }
}
