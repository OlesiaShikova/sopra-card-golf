package service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import entity.*
import java.util.*

/**
 * Test class for [PlayerActionService].
 * Tests all player actions such as flipping cards, drawing from the draw pile,
 * and drawing from the discard pile for correct functionality and error handling.
 */
class PlayerActionServiceTest {

    private lateinit var rootService: RootService
    private lateinit var game: Game

    /**
     * Sets up the test environment before each test.
     * Starts a new game with 2 players in test mode with randomized cards.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        rootService.gameService.startGame(
            playerNames = listOf("A", "B"),
            isTestGame = false,
            isRandom = true)
        game = checkNotNull(rootService.currentGame)
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to flip an invalid number of cards.
     * A player can only flip 1 or 2 cards per turn.
     */
    @Test
    fun flipCardWithInvalidNumberOfCardIndices() {
        assertThrows<IllegalArgumentException> {rootService.playerActionService.flipCard(listOf(1, 2, 3, 4))}
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to flip a non-existent card (index out of deck bounds).
     */
    @Test
    fun flipCardWithUndefinedCardIndex() {
        game.currentPlayer.playedFirstRound = true
        assertThrows<IllegalArgumentException> {rootService.playerActionService.flipCard(listOf(7))}
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when a player attempts to flip only one card on their first turn.
     * Exactly 2 cards must be flipped on the first turn.
     */
    @Test
    fun flipCardFirstAction() {
        assertThrows<IllegalArgumentException> {rootService.playerActionService.flipCard(listOf(1))}
    }

     /**
     * Tests whether flipping cards works correctly.
     * After flipping, the specified cards should have isFlipped = true.
     * Tests both flipping 2 cards on the first turn and flipping 1 card on subsequent turns.
     */
    @Test
    fun afterFlipCardAllCardsAreFlipped() {
        rootService.playerActionService.flipCard(listOf(1, 3))
        assertEquals(true, game.players[0].deck[1].isFlipped)
        assertEquals(true, game.players[0].deck[3].isFlipped)
        game.currentPlayer.playedFirstRound = true
        rootService.playerActionService.flipCard(listOf(2))
        assertEquals(true, game.players[1].deck[2].isFlipped)
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to flip already face-up card
     */
    @Test
    fun flipCardTryToFlipFaceUpCard() {
        game.currentPlayer.playedFirstRound = true
        game.currentPlayer.deck[1].isFlipped = true
        assertThrows<IllegalArgumentException> { rootService.playerActionService.flipCard(listOf(1)) }
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to draw from an empty draw pile.
     */
    @Test
    fun drawPileIsEmpty() {
        game.drawPile = Stack()
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.drawFromDrawPile(true, 2)
        }
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to draw from draw pile as the first action of player
     */
    @Test
    fun drawFromDrawPileAsFirstAction() {
        assertThrows<IllegalArgumentException> {rootService.playerActionService.drawFromDrawPile(true,2)}
    }

    /**
     * Tests drawing a card from the draw pile with acceptance (isAccepted = true).
     * The drawn card replaces the selected card in the player's deck,
     * and the old card is placed on the discard pile.
     */
    @Test
    fun drawPileIsAcceptedIsTrue() {
        game.currentPlayer.playedFirstRound = true
        val card = game.currentPlayer.deck[2]
        val cardFromDrawPile = game.drawPile.lastElement()
        rootService.playerActionService.drawFromDrawPile(true, 2)

        assertEquals(card, game.discardPile.lastElement())
        assertEquals(cardFromDrawPile, game.players[0].deck[2])
    }

    /**
     * Tests drawing a card from the draw pile without acceptance (isAccepted = false).
     * The drawn card is placed directly on the discard pile.
     */
    @Test
    fun drawPileIsAcceptedIsFalse() {
        game.currentPlayer.playedFirstRound = true
        val cardFromDrawPile = game.drawPile.lastElement()
        rootService.playerActionService.drawFromDrawPile(false, 2)
        assertEquals(cardFromDrawPile, game.discardPile.lastElement())
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to draw from an empty discard pile.
     */
    @Test
    fun discardPileIsEmpty() {
        game.discardPile = Stack()
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.drawFromDiscardPile(2)
        }
    }

    /**
     * Tests whether an [IllegalArgumentException] is thrown
     * when attempting to draw from discard pile as the first action of player
     */
    @Test
    fun drawFromDiscardPileAsFirstAction() {
        assertThrows<IllegalArgumentException> {rootService.playerActionService.drawFromDiscardPile(2)}
    }

    /**
     * Tests drawing a card from the discard pile correctly.
     * The card from the discard pile replaces the selected card in the player's deck,
     * and the old card is placed on the discard pile.
     */
    @Test
    fun drawFromDiscardPileCorrectly() {
        game.currentPlayer.playedFirstRound = true
        val card = game.currentPlayer.deck[5]
        val cardFromDiscardPile = game.discardPile.lastElement()
        rootService.playerActionService.drawFromDiscardPile(5)

        assertEquals(card, game.discardPile.lastElement())
        assertEquals(cardFromDiscardPile, game.players[0].deck[5])
    }

    /**
     * Tests that if the last round is currently underway ([Game.lastRoundStarted] is true),
     * then [Player.playedLastRound] value should be changed to true.
     */
    @Test
    fun afterActionCorrectly() {
        game.currentPlayer.playedFirstRound = true
        game.lastRoundStarted = true
        rootService.playerActionService.drawFromDiscardPile(2)
        assertEquals(true, game.players[0].playedLastRound)
    }
}