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
    fun refreshAfterStartGame(startingPlayer: Player) {}
    fun refreshAfterFlipCards(cards : List<Card>, indices : List<Int>) {}
    fun refreshAfterDrawFromDrawPile(isAccepted: Boolean, card : Card, index : Int) {}
    fun refreshAfterDrawFromDiscardPile(card : Card, index: Int) {}
    fun refreshAfterTurn(player : Player, logMessage : String) {}
    fun refreshAfterGameEnd() {}
    fun refreshAfterLastRoundStarted() {}
}