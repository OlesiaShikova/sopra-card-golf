package service

import entity.*

/**
 * Handles all in-turn actions a player can perform during a game of 6-card Golf.
 *
 * The three public actions map directly to the game rules:
 * - [flipCard] — flip one or two face-down cards in the player's 2×3 grid.
 * - [drawFromDrawPile] — draw the top card of the draw pile, then either swap it
 *   into the grid or discard it and reveal one of the player's own cards.
 * - [drawFromDiscardPile] — draw the top card of the discard pile and swap it
 *   into the grid.
 *
 * Every public action delegates its post-processing to the private [afterAction]
 * pipeline, which logs the move, clears completed rows, checks end conditions,
 * and advances the turn.
 *
 * State changes are communicated to the UI layer through the [Refreshable]
 * mechanism inherited from [AbstractRefreshingService].
 *
 * @param rootService the central hub giving access to the shared game state
 *                    and other services.
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Flips one or two face-down cards in the current player's 2×3 grid.
     *
     * Before [Player.playedFirstRound] is set to `true`, the player must supply
     * exactly 2 indices. This is the mandatory two-card opening flip at the start of
     * the game. [Player.playedFirstRound] is set to `true` after this first flip.
     *
     * Once the opening round is complete, the player may flip 1 or 2 face-down
     * cards as their entire turn action.
     *
     * After mutating the cards, the method delegates to [afterAction] and notifies
     * all [Refreshable]s via [Refreshable.refreshAfterFlipCards].
     *
     * @param cardIndices 0-based indices of the cards to flip within the player's
     *                    deck. Must contain 1 or 2 entries; all referenced cards
     *                    must currently be face-down.
     * @throws IllegalStateException    if no game is currently running.
     * @throws IllegalArgumentException if [cardIndices] does not have 1 or 2 entries.
     * @throws IllegalArgumentException if any index is out of bounds for the player's deck.
     * @throws IllegalArgumentException if any referenced card is already face-up.
     * @throws IllegalArgumentException if fewer than 2 indices are given during the opening round.
     */
    fun flipCard(cardIndices : List<Int>) {
        val game = rootService.currentGame
        checkNotNull(game)
        require(cardIndices.size in 1..2) {"Player can flip only one or two cards"}
        require(cardIndices.all {it in 0..<game.currentPlayer.deck.size }) {"Undefined card index"}
        require(cardIndices.all { !game.currentPlayer.deck[it].isFlipped })
        {"Only face-down cards are allowed to be flipped"}
        if (!game.currentPlayer.playedFirstRound) {
            require(cardIndices.size == 2) {"on the first turn Player can only flip two cards"}
        }
        val action : PlayerAction
        val logMessage : LogMessage
        if (cardIndices.size == 1) {
            val card1 = game.currentPlayer.deck[cardIndices[0]]
            card1.isFlipped = true
            action = PlayerAction.FLIP_ONE
            logMessage = LogMessage(listOf(card1),  game.currentPlayer, action)
        } else {
            if (!game.currentPlayer.playedFirstRound) {
                game.currentPlayer.playedFirstRound = true
            }
            val card1 = game.currentPlayer.deck[cardIndices[0]]
            val card2 = game.currentPlayer.deck[cardIndices[1]]
            card1.isFlipped = true
            card2.isFlipped = true
            action = PlayerAction.FLIP_TWO
            logMessage = LogMessage(listOf(card1, card2),  game.currentPlayer, action)
        }
        onAllRefreshables { refreshAfterFlipCards(listOf(game.currentPlayer.deck[cardIndices[0]],
                                                        game.currentPlayer.deck[cardIndices[1]]),
                                                        listOf(cardIndices[0], cardIndices[1]))}
        afterAction(game, logMessage)
    }

    /**
     * Draws the top card from the draw pile and lets the current player decide
     * what to do with it. The drawn card is turned face-up immediately.
     *
     * If [isAccepted] is `true` — player keeps the drawn card
     * The drawn card replaces the card at [cardIndex] in the player's grid.
     * The replaced card is turned face-up and pushed onto the discard pile.
     * [afterAction] is then called to complete the turn.
     *
     * If [isAccepted] is `false` — player rejects the drawn card
     * The drawn card is pushed directly onto the discard pile. The player must
     * then reveal one face-down card from their grid: [flipCard] is called
     * internally with [cardIndex], which also completes the turn.
     *
     * Notifies all [Refreshable]s via [Refreshable.refreshAfterDrawFromDrawPile].
     *
     * @param isAccepted `true` if the player wants to keep the drawn card.
     * @param cardIndex  0-based index of the card in the player's grid to swap
     *                   (when [isAccepted] is `true`) or to reveal (when `false`).
     * @throws IllegalStateException    if no game is currently running.
     * @throws IllegalArgumentException if the draw pile is empty.
     * @throws Exception                if the player has not yet completed the opening round.
     */
    fun drawFromDrawPile(isAccepted: Boolean, cardIndex: Int) {
        val game = rootService.currentGame
        checkNotNull(game)
        require(game.drawPile.isNotEmpty()) {"Draw pile is empty"}
        if (!game.currentPlayer.playedFirstRound) {
            throw IllegalArgumentException("on the first turn Player can only flip two cards")
        }
        val drawnCard = game.drawPile.pop()
        drawnCard.isFlipped = true
        if (isAccepted) {
            val replacedCard = game.currentPlayer.deck[cardIndex]
            replacedCard.isFlipped = true
            game.discardPile.push(replacedCard)
            game.currentPlayer.deck[cardIndex] = drawnCard
            val logMessage = LogMessage( listOf(game.currentPlayer.deck[cardIndex]),
                                game.currentPlayer, PlayerAction.DRAW_FROM_DRAW_PILE)
            afterAction(game, logMessage)
            onAllRefreshables { refreshAfterDrawFromDrawPile(true, drawnCard, cardIndex) }
        } else {
            game.discardPile.push(drawnCard)
            flipCard(listOf(cardIndex))
        }

    }


    /**
     * Draws the top card from the discard pile and swaps it into the current
     * player's grid at position [cardIndex].
     *
     * The drawn card is placed face-up at [cardIndex]. The card previously at
     * [cardIndex] is turned face-up and pushed onto the discard pile.
     *
     * Unlike drawing from the draw pile, this action is always accepted — the
     * player cannot reject a card taken from the discard pile.
     *
     * Delegates post-processing to [afterAction] and notifies all [Refreshable]s
     * via [Refreshable.refreshAfterDrawFromDiscardPile].
     *
     * @param cardIndex 0-based index of the card in the player's grid to replace.
     * @throws IllegalStateException    if no game is currently running.
     * @throws IllegalArgumentException if the discard pile is empty.
     * @throws Exception                if the player has not yet completed the opening round.
     */
    fun drawFromDiscardPile(cardIndex: Int) {
        val game = rootService.currentGame
        checkNotNull(game)
        require(game.discardPile.isNotEmpty()) {"Discard pile is empty"}
        if (!game.currentPlayer.playedFirstRound) {
            throw IllegalArgumentException("on the first turn Player can only flip two cards")
        }
        val drawnCard = game.discardPile.pop()
        val replacedCard = game.currentPlayer.deck[cardIndex]
        replacedCard.isFlipped = true
        game.discardPile.push(replacedCard)
        game.currentPlayer.deck[cardIndex] = drawnCard

        val logMessage = LogMessage(listOf(game.currentPlayer.deck[cardIndex]),
                        game.currentPlayer, PlayerAction.DRAW_FROM_DISCARD_PILE)
        afterAction(game, logMessage)
        onAllRefreshables { refreshAfterDrawFromDiscardPile(drawnCard, cardIndex) }
    }

    /**
     * Shared post-action pipeline executed at the end of every player action.
     *
     * Performs the following steps in order:
     * 1. Log — appends [logMessage] to the game log via [GameService.updateLog].
     * 2. Clear rows — removes any completed rows from the current player's grid
     *    via [GameService.clearRow]. Runs before [GameService.nextPlayer] so it
     *    still operates on the player who just acted.
     * 3. End-condition check:
     *    - If the last round has not yet started: checks whether all the
     *      current player's cards are face-up or their deck is empty. If so,
     *      [GameService.startLastRound] is called.
     *    - If the last round has already started: marks the current player as
     *      having played their final turn ([Player.playedLastRound] = `true`).
     * 4. Advance turn — calls [GameService.nextPlayer], which either hands
     *    control to the next player or ends the game if all last-round turns are done.
     *
     * @param game       the currently running [Game].
     * @param logMessage the [LogMessage] describing the action just performed.
     */
    private fun afterAction(game : Game, logMessage : LogMessage) {
        rootService.gameService.updateLog(logMessage)
        rootService.gameService.clearRow()
        if (!game.lastRoundStarted) {
            if ((game.currentPlayer.deck.all {it.isFlipped})
                || (game.currentPlayer.deck.size == 0)) rootService.gameService.startLastRound()
        } else {
            game.currentPlayer.playedLastRound = true
        }
        onAllRefreshables { refreshAfterTurn(game.currentPlayer, logMessage.toString()) }
        rootService.gameService.nextPlayer()
    }
}

