package entity
import java.util.*
/**
 * A [Game] object organizes gameplay for 2 to 4 [players], handles both the shared [drawPile]
 * and [discardPile], and keeps a history of all actions in [logMessages].
 *
 * @property isTestGame`true` if the game is in test mode.
 * @property currentPlayer index into [playingOrder] indicating whose turn it currently is.
 * @property playingOrder ordered list of player names defining the turn sequence.
 * @property players the active participants in the game (2–4 players).
 * @property discardPile the face-up pile of discarded cards.
 * @property drawPile the face-down pile of remaining cards to draw from (0–52 cards).
 * @property logMessages chronological log of all actions performed during the game.
 *
 * @throws IllegalArgumentException Thrown if more than four players are specified when creating the game.
 */
data class Game (
    val isTestGame : Boolean = false,
    var currentPlayer : Player,
    var lastRoundStarted : Boolean = false,

    val players : MutableList<Player> = mutableListOf(),
    var discardPile : Stack<Card> = Stack(),
    var drawPile : Stack<Card> = Stack(),
    val logMessages: MutableList<LogMessage> = mutableListOf(),
) {
    init {
        require(players.size in 2..4) {
            "A game requires between 2 and 4 players, but got ${players.size}"
        }
    }
}