package entity

import kotlin.test.*

/**
 * Checks the default behavior of [LogMessage]
 */
class LogMessageTest {
    /**
     * ensuring that
     * the list of associated cards is initially empty.
     */
    @Test
    fun cardsListDefaultsToEmpty() {
        assertTrue(LogMessage(logId = 1).cards.isEmpty())
    }
}