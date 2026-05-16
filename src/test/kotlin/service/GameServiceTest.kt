package service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import entity.*

/**
 * Test class for [GameService].
 * Checks all important game mechanics and services of the GameService,
 * including game start, player count, card distribution, turn management,
 * score calculation, and game end conditions.
 */
class GameServiceTest {
    private lateinit var rootService: RootService
    private lateinit var game: Game

    /**
     * Sets up the test environment before each test.
     * Initializes a new [RootService] instance.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
    }

    /**
     * Tests whether a game with exactly 4 players starts correctly.
     * Verifies that the player list contains the correct number of players.
     */
    @Test
    fun gameWith4Players() {

        rootService.gameService.startGame(
            playerNames = listOf("A", "B", "C", "D"),
            isTestGame = true,
            isRandom = true)
        game = checkNotNull(rootService.currentGame)
        assertEquals(4, game.players.size)
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to start a game with an invalid number of players.
     * (The minimum number of players is 2.)
     */
    @Test
    fun unacceptableNumberOfPlayers() {
        assertThrows<IllegalArgumentException> {
            RootService().gameService.startGame(listOf("A"),
                                            isTestGame = false,
                                            isRandom = false)
        }
    }

    /**
     * Tests whether each player receives exactly 6 cards at the beginning of the game.
     */
    @Test
    fun eachPlayerReceives6Cards() {
        rootService.gameService.startGame(
            playerNames = listOf("A", "B", "C", "D"),
            isTestGame = true,
            isRandom = true)
        game = checkNotNull(rootService.currentGame)
        game.players.forEach {
            assertEquals(6, it.deck.size)
        }
    }

    /**
     * Tests whether the draw pile contains the correct number of cards after game start.
     * Calculation: 52 cards - 1 (discard pile) - (2 players × 6 cards) = 39 cards
     */
    @Test
    fun drawPileHas45Cards() {
        rootService.gameService.startGame(listOf("A", "B"),
                                        isTestGame = false,
                                        isRandom = false)
        game = checkNotNull(rootService.currentGame)
        assertEquals(39, game.drawPile.size)
    }

    /**
     * Tests that in test mode (isTestGame = true) only cards from the short deck are used.
     */
    @Test
    fun testModeUsesOnlyShortDeckValues() {
        val allowed = CardValue.shortDeck()
        rootService.gameService.startGame(listOf("A", "B"),
                                            isTestGame = true,
                                            isRandom = false)
        game = checkNotNull(rootService.currentGame)
        val allCards : MutableList<Card> = mutableListOf()
        for (player in game.players) {
            allCards += player.deck
        }
        allCards += game.drawPile.toList()
        allCards += game.discardPile.toList()
        allCards.forEach { assertTrue(it.cardValue in allowed) }
    }

    /**
     * Tests whether exactly one card is on the discard pile at the beginning of the game.
     */
    @Test
    fun correctlySetDiscardPile() {
        rootService.gameService.startGame(
            playerNames = listOf("A", "B", "C", "D"),
            isTestGame = true,
            isRandom = true)
        game = checkNotNull(rootService.currentGame)
        assertEquals(1, game.discardPile.size)
    }

    /**
     * Tests whether the next player is correctly determined.
     * After a turn, the current player should change.
     */
    @Test
    fun correctNextPlayer() {
        rootService.gameService.startGame(listOf("A", "B"),
                                        isTestGame = false,
                                        isRandom = false)
        game = checkNotNull(rootService.currentGame)
        rootService.gameService.nextPlayer()
        assertEquals("B", game.currentPlayer.name)
    }

    /**
     * Tests whether the game ends correctly when the last round is over.
     * After both players have played the last round, currentGame should be set to null.
     */
    @Test
    fun endOfGameIfLastRoundIsOver() {
        rootService.gameService.startGame(listOf("A", "B"),
                                        isTestGame = false,
                                        isRandom = false)
        game = checkNotNull(rootService.currentGame)
        game.lastRoundStarted = true
        game.currentPlayer.playedLastRound = true
        rootService.gameService.nextPlayer()
        game.currentPlayer.playedLastRound = true
        rootService.gameService.nextPlayer()
        assertEquals(null, rootService.currentGame)
    }

    /**
     * Tests whether new log messages are correctly added to the game's log list.
     * The newest message should be at the end of the list.
     */
    @Test
    fun appendNewLog() {
        rootService.gameService.startGame(listOf("A", "B"),
                                            isTestGame = false,
                                            isRandom = false)
        game = checkNotNull(rootService.currentGame)
        val newLog = LogMessage()
        rootService.gameService.updateLog(newLog)
        assertEquals(1, game.logMessages.size)
        assertEquals(newLog, game.logMessages.last())
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to clear a row even though the player has wrong number of cards.
     */
    @Test
    fun invalidNumberOfCardsInDeckBeforeClearRow() {
        rootService.gameService.startGame(listOf("A", "B"),
                                        isTestGame = false,
                                        isRandom = false)
        game = checkNotNull(rootService.currentGame)
        game.currentPlayer.deck = mutableListOf(Card(cardValue = CardValue.TEN, cardSuit = CardSuit.HEARTS))
        assertThrows<IllegalArgumentException> {
            rootService.gameService.clearRow()
        }
    }

    /**
     * Tests whether clearing a row works correctly.
     * When a player has 3 cards of the same value, the entire row should be removed.
     */
    @Test
    fun clearRowWith3CardsInDeck() {
        rootService.gameService.startGame(listOf("A", "B"),
            isTestGame = false,
            isRandom = false)
        game = checkNotNull(rootService.currentGame)
        game.currentPlayer.deck = mutableListOf(Card(cardValue = CardValue.TEN, cardSuit = CardSuit.HEARTS),
                                                Card(cardValue = CardValue.TEN, cardSuit = CardSuit.SPADES),
                                                Card(cardValue = CardValue.TEN, cardSuit = CardSuit.CLUBS))
        for (card in game.currentPlayer.deck) {card.isFlipped = true}
        rootService.gameService.clearRow()
        assertEquals(0, game.currentPlayer.deck.size)
    }

    /**
     * Tests whether clearing a row works correctly.
     * When a player has 3 cards of the same value in each row, both rows should be removed.
     */
    @Test
    fun clearRowWith6CardsInDeck() {
        rootService.gameService.startGame(listOf("A", "B"),
            isTestGame = false,
            isRandom = false)
        game = checkNotNull(rootService.currentGame)
        game.currentPlayer.deck = mutableListOf(Card(cardValue = CardValue.TEN, cardSuit = CardSuit.HEARTS),
            Card(cardValue = CardValue.TEN, cardSuit = CardSuit.SPADES),
            Card(cardValue = CardValue.TEN, cardSuit = CardSuit.CLUBS),
            Card(cardValue = CardValue.KING, cardSuit = CardSuit.CLUBS),
            Card(cardValue = CardValue.KING, cardSuit = CardSuit.SPADES),
            Card(cardValue = CardValue.KING, cardSuit = CardSuit.HEARTS))
        for (card in game.currentPlayer.deck) {card.isFlipped = true}
        rootService.gameService.clearRow()
        assertEquals(0, game.currentPlayer.deck.size)
    }

    /**
    * Tests the correct calculation of a player's score.
    */
    @Test
    fun calculateScoreCorrectly() {
        rootService.gameService.startGame(listOf("A", "B"),
            isTestGame = false,
            isRandom = false)
        game = checkNotNull(rootService.currentGame)
        game.currentPlayer.deck = mutableListOf(Card(cardValue = CardValue.TWO, cardSuit = CardSuit.HEARTS),
            Card(cardValue = CardValue.NINE, cardSuit = CardSuit.SPADES),
            Card(cardValue = CardValue.ACE, cardSuit = CardSuit.CLUBS))
        val calculateScore = rootService.gameService::class.java.declaredMethods.find {
            it.name == "calculateScore" && it.parameterCount == 1
        }
        checkNotNull(calculateScore) { "Method 'calculateScore' not found." }
        calculateScore.isAccessible = true
        val returnValue = calculateScore.invoke(rootService.gameService, game.currentPlayer)
        assertEquals(8, returnValue)
    }


    /**
     * Tests that the function startLastRound causes [Game.lastRoundStarted] to change to true
     */
    @Test
    fun startLastRoundCorrectly() {
        rootService.gameService.startGame(listOf("A", "B"),
            isTestGame = false,
            isRandom = false)
        game = checkNotNull(rootService.currentGame)
        rootService.gameService.startLastRound()
        assertEquals(true, game.lastRoundStarted)
    }

}