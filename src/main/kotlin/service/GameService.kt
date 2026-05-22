package service

import entity.*
import java.util.*

/**
 * Manages the overall lifecycle of a [Game] session.
 *
 * Responsibilities:
 * - Creating and initialising a new game ([startGame])
 * - Advancing turns between players ([nextPlayer])
 * - Clearing completed rows from a player's grid ([clearRow])
 * - Calculating final scores ([calculateScore])
 * - Recording actions in the game log ([updateLog])
 * - Triggering the last round when an end condition is met ([startLastRound])
 *
 * State changes are communicated to the UI layer through the [Refreshable]
 * mechanism inherited from [AbstractRefreshingService].
 *
 * @param rootService the central hub giving access to the shared game state
 *                    and other services.
 */
class GameService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Initializes a new game:
     * - Determines the number of players,
     * - Checks that the "playerNames" list contains between two and four names,
     * - Adds all players,
     * - Sets the player order,
     * - Determines the game mode,
     * - Shuffles the cards,
     * - Deals six face-down cards to each player in a 2x3 grid.
     * @param playerNames list of 2–4 player names in their desired turn order.
     * @param isTestGame when `true`, the deck uses only the values {2, Queen, King}
     *                  repeated across 52 cards to make special rules easier to test.
     * @param isRandom when `true`, the player order is randomised before the game starts.
     */

    fun startGame(playerNames : List<String>, isTestGame: Boolean, isRandom : Boolean) {
        require(playerNames.size in 2..4) {"There are only two to four players allowed"}
        val drawPile = createDrawStack(isTestGame)
        val discardPile = createDiscardStack(drawPile)
        val players = mutableListOf<Player>()
        for (playerName in playerNames) {
            val player = Player(playerName)
            repeat(6) {
                player.deck.add(drawPile.pop())
            }
            players.add(player)
        }
        if (isRandom) players.shuffle()
        val game = Game(
            isTestGame = isTestGame,
            currentPlayer = players[0],
            players = players,
            drawPile = drawPile,
            discardPile = discardPile
        )
        rootService.currentGame = game
        game.currentPlayer = players[0]
        onAllRefreshables { refreshAfterStartGame(game.currentPlayer) }
    }

    /**
     * Advances [Game.currentPlayer] to the next player in [Game.players].
     * (after the last player it wraps back to the first)
     *
     * Once [Game.lastRoundStarted] is `true`, each call checks whether the incoming
     * player has already taken their final turn ([Player.playedLastRound]):
     *      -"Yes" → [calculateScore] is called for every player,
     *              [RootService.currentGame] is set to `null`, and the game ends.
     *      -"No" → the incoming player is marked as having played their last turn.
     *
     * Notifies all [Refreshable]s via [Refreshable.refreshAfterTurn] on every call.
     *
     * @throws IllegalStateException if no game is currently running.
     */
    fun nextPlayer() {
        val game = rootService.currentGame
        checkNotNull(game)
        val index = game.players.indexOf(game.currentPlayer)
        game.currentPlayer = game.players[(index + 1) % game.players.size]

        if (game.lastRoundStarted) {
            if (game.currentPlayer.playedLastRound) {
                for (player in game.players) player.currentScore = calculateScore(player)
                onAllRefreshables { refreshAfterGameEnd() }
                rootService.currentGame= null
                return
            }
        }
    }

    /**
     * Builds a complete, shuffled draw pile.
     *
     * - Normal mode: one [Card] per combination of [CardSuit] and [CardValue] → 52 cards.
     * - Test mode: 52 cards drawn randomly from {[CardValue.TWO], [CardValue.QUEEN], [CardValue.KING]} across all suits
     *
     * The stack is always shuffled before being returned.
     *
     * @param isTestGame `true` to use the reduced test deck.
     * @return a shuffled [Stack] of 52 [Card]s ready to be dealt.
     */
    private fun createDrawStack(isTestGame : Boolean) : Stack<Card> {
        val drawStack = Stack<Card>()
        if (!isTestGame) {
            for (suit in CardSuit.entries) {
                for (value in CardValue.entries) {
                    drawStack.push(Card(cardValue = value, cardSuit = suit))
                }
            }
        } else {
            repeat(52) {
                val value = CardValue.shortDeck().random()
                val suit = CardSuit.entries.random()
                drawStack.push(Card(cardValue = value, cardSuit = suit))
            }
        }
        drawStack.shuffle()
        return drawStack
    }

    /**
     * Initialises the discard pile by popping the top card of [drawPile],
     * flipping it face-up, and pushing it onto a new stack.
     *
     * @param drawPile the shuffled draw pile to take the first card from.
     *                 The stack is modified in place (top card is removed).
     * @return a [Stack] containing exactly one face-up [Card].
     */
    private fun createDiscardStack(drawPile : Stack<Card>) : Stack<Card> {
        val discardStack = Stack<Card>()
        val topCard = drawPile.pop()
        topCard.isFlipped = true
        discardStack.push(topCard)
        return discardStack
    }

    /**
     * Appends a [LogMessage] to the current game's action log.
     *
     * @param logMessage the message describing the action that just occurred.
     * @throws IllegalStateException if no game is currently running.
     */
    fun updateLog(logMessage: LogMessage) {
        val game = rootService.currentGame
        checkNotNull(game)
        game.logMessages.add(logMessage)
    }

    /**
     * Checks the current player's 2×3 grid for rows where all three of its cards share the same [CardValue]
     * and removes them.
     * Removed cards are discarded (added to [Game.discardPile]).
     * ```
     * [ 0 ][ 1 ][ 2 ]   ← row 0 (top)
     * [ 3 ][ 4 ][ 5 ]   ← row 1 (bottom)
     * ```
     * Row 1 (indices 3–5) is checked and removed first so that its removal does
     * not shift the indices of row 0. Row 0 (always at indices 0–2 afterward)
     * is then checked.
     *
     * @throws IllegalStateException    if no game is currently running.
     * @throws IllegalArgumentException if the deck size is not 0, 3, or 6.
     */
    fun clearRow() {
        val game = rootService.currentGame
        checkNotNull(game)
        val player = game.currentPlayer
        val deck = player.deck
        require(deck.size == 0 || deck.size == 3 ||  deck.size == 6)
        {"a player can not have ${deck.size} cards in deck"}
        if (deck.size == 0) return
        if (deck.size == 6) {
            if (deck[3].isFlipped && deck[4].isFlipped && deck[5].isFlipped) {
                if ((deck[3].cardValue == deck[4].cardValue) &&
                    (deck[4].cardValue == deck[5].cardValue)
                ) {
                    repeat(3) {
                        val card = deck[3]
                        game.discardPile.push(card)
                        deck.removeAt(3)
                    }
                }
            }
        }
        if (deck[0].isFlipped && deck[1].isFlipped && deck[2].isFlipped) {
            if ((deck[0].cardValue == deck[1].cardValue) &&
                (deck[1].cardValue == deck[2].cardValue)
            ) {
                repeat(3) {
                    val card = deck[0]
                    game.discardPile.push(card)
                    deck.removeAt(0)
                }
            }
        }
    }

    /**
     * Calculates the final score for [player] according to the 6-card Golf rules
     * and returns the result.
     *
     * Point values per card:
     * | Card(s)      | Points      |
     * |--------------|-------------|
     * | 2            | −2          |
     * | 3 – 10       | face value  |
     * | Jack, Queen  | 10          |
     * | King         | 0           |
     * | Ace          | 1           |
     *
     * Cards in the same column (top index `i`, bottom index `i+3`) that share
     * the same [CardValue] score 0 points together instead of their
     * individual values.
     *
     * A player whose deck is empty (both rows successfully cleared) scores 0 points.
     *
     * @param player the player whose score should be calculated.
     * @return the calculated total score.
     * @throws IllegalArgumentException if the player's deck size is not 0, 3, or 6.
     */
    private fun calculateScore(player: Player) : Int {
        val deck = player.deck
        var total = 0
        if (deck.size == 3) {
            for (card in deck) {
                total += card.cardValue.toString().toInt()
            }
        } else if (deck.size == 6) {
            for (cardIndex in 0..2) {
                if (deck[cardIndex].cardValue != deck[cardIndex + 3].cardValue) {
                    total += (deck[cardIndex].cardValue).toString().toInt()
                    total += (deck[cardIndex + 3].cardValue).toString().toInt()
                }
            }
        }
        return total
    }


    /**
     * Marks the start of the last round by setting [Game.lastRoundStarted] to `true`.
     *
     * Called by [PlayerActionService.afterAction] as soon as the current player
     * fulfils one of the two end conditions:
     * 1. All cards in their 2×3 grid are face-up.
     * 2. Both rows have been cleared (deck is empty).
     *
     * After this call every subsequent player gets exactly one more turn, then
     * [nextPlayer] triggers the final score calculation and ends the game.
     *
     * @throws IllegalStateException if no game is currently running.
     */
    fun startLastRound() {
        val game = rootService.currentGame
        checkNotNull(game)
        game.lastRoundStarted = true
        onAllRefreshables {refreshAfterLastRoundStarted()}
    }
}