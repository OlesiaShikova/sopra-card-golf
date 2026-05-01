package entity

/**
 * Records a single event that occurred during the game.
 *
 * Each log entry captures which [Player] performed which [Playeraction]
 * and which [Card]s were involved in that action.
 * A [Game] holds an ordered list of log messages to reconstruct the full game history.
 *
 * @property logId unique identifier of this log entry (ascending order).
 * @property cards the cards involved in this action (0 to 2 cards).
 * @property player the player who triggered this event, or `null` if system-generated.
 * @property playerAction the action that was performed, or `null` if not action-related.
 */
data class LogMessage (
    private val logId : Int,

    val cards : List<Card> = emptyList(),
    val player : Player? = null,
    val playerAction: Playeraction? = null
)