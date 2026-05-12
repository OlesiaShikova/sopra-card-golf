package service

import entity.Card
import entity.Player

/**
 * [Refreshable] implementation that refreshes nothing, but remembers
 * if a refresh method has been called (since last [reset])
 */
class RefreshableTest: Refreshable {

    var refreshAfterStartGameCalled: Boolean = false

    private var refreshAfterFlipCardsCalled: Boolean = false

    private var refreshAfterDrawFromDrawPileCalled: Boolean = false

    private var refreshAfterDrawFromDiscardPileCalled: Boolean = false

    private var refreshAfterTurnCalled : Boolean = false

    private var refreshAfterGameEndCalled : Boolean = false

    private var refreshAfterLastRoundStartedCalled : Boolean = false

    /**
     * resets all *Called properties to false
     */
    private fun reset() {
        refreshAfterStartGameCalled = false
        refreshAfterFlipCardsCalled = false
        refreshAfterDrawFromDrawPileCalled = false
        refreshAfterDrawFromDiscardPileCalled = false
        refreshAfterTurnCalled = false
        refreshAfterGameEndCalled = false
        refreshAfterLastRoundStartedCalled = false

    }

    override fun refreshAfterStartGame(startingPlayer: Player) {
        refreshAfterStartGameCalled = true
    }

    override fun refreshAfterFlipCards(cards : List<Card>, indices : List<Int>) {
        refreshAfterFlipCardsCalled = true
    }

    override fun refreshAfterDrawFromDrawPile(isAccepted: Boolean, card : Card, index : Int) {
        refreshAfterDrawFromDrawPileCalled = true
    }

    override fun refreshAfterDrawFromDiscardPile(card : Card, index: Int) {
        refreshAfterDrawFromDiscardPileCalled = true
    }

    override fun refreshAfterTurn(player : Player, logMessage : String) {
        refreshAfterTurnCalled = true
    }

    override fun refreshAfterGameEnd() {
        refreshAfterGameEndCalled = true
    }

    override fun refreshAfterLastRoundStarted() {
        refreshAfterLastRoundStartedCalled = true
    }
}