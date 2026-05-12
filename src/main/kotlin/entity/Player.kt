package entity

/**
 * Represents a participant in the game.
 *
 * Each player maintains a personal [deck] of up to 6 cards
 *
 * @property name the display name of the player.
 * @property currentScore the player's accumulated score
 * @property deck the player's current hand of cards (0–6 cards).
 * @property turn the action the player has chosen for their current turn.
 */

data class Player (
    val name : String,
    var currentScore : Int = 0,
    var playedLastRound : Boolean = false,
    var playedFirstRound : Boolean = false,
    var deck : MutableList<Card> = mutableListOf(),
    var turn : PlayerAction? = null
)