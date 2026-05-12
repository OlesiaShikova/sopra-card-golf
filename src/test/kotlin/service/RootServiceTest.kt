package service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import entity.*

/**
 * Test class for [RootService].
 * Tests the root service's ability to manage refreshable observers
 * and the game lifecycle (starting and accessing the current game).
 */
class RootServiceTest {

    /**
     * Tests whether adding a refreshable properly forwards it to both subservices
     * (gameService and playerActionService).
     * Verifies that refresh callbacks are triggered when game actions occur.
     */
    @Test
    fun addRefreshableForwardsToBothSubservices() {
        val root = RootService()
        val ref  = RefreshableTest()
        root.addRefreshable(ref)
        root.gameService.startGame(listOf("Alice", "Bob"), isTestGame = false, isRandom = false)
        assertTrue(ref.refreshAfterStartGameCalled)
    }

    /**
     * Tests whether adding multiple refreshables registers all observers correctly.
     * All registered refreshables should receive callbacks.
     */
    @Test
    fun addRefreshableRegistersMultipleObservers() {
        val root = RootService()
        val ref1 = RefreshableTest()
        val ref2 = RefreshableTest()
        root.addRefreshables(ref1, ref2)
        root.gameService.startGame(listOf("Alice", "Bob"), isTestGame = false, isRandom = false)
        assertTrue(ref1.refreshAfterStartGameCalled)
        assertTrue(ref2.refreshAfterStartGameCalled)
    }

    /**
     * Tests that currentGame is null before any game has been started.
     * Verifies the initial state of the root service.
     */
    @Test
    fun currentGameIsNullBeforeStartGame() {
        assertNull(RootService().currentGame)
    }

    /**
     * Tests that currentGame is properly set after starting a game.
     * Verifies that the root service correctly tracks the active game.
     */
    @Test
    fun currentGameIsSetAfterStartGame() {
        val root = RootService()
        root.gameService.startGame(listOf("Alice", "Bob"), isTestGame = false, isRandom = false)
        assertNotNull(root.currentGame)
    }
}
