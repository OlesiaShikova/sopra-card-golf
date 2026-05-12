package service

import entity.Card
import entity.Player

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {

    /** Called after a new game starts. */
    fun refreshAfterStartGame(startingPlayer: Player) {}

    /** Called after a player flips one or two cards. */
    fun refreshAfterFlipCards(cards : List<Card>, indices : List<Int>) {}

    /** Called after a player draws a card from the draw pile. */
    fun refreshAfterDrawFromDrawPile(isAccepted: Boolean, card : Card, index : Int) {}

    /** Called after a player draws a card from the discard pile. */
    fun refreshAfterDrawFromDiscardPile(card : Card, index: Int) {}

    /** Called after a player ends their turn. */
    fun refreshAfterTurn(player : Player, logMessage : String) {}

    /** Called when the game ends. */
    fun refreshAfterGameEnd() {}

    /** Called when the last round of the game starts. */
    fun refreshAfterLastRoundStarted() {}
}