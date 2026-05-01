package entity
/**
 * Represents a single playing card in the game.
 *
 * A card has a [CardValue], a [CardSuit], and a flip state ([isFlipped]).
 * Cards are distributed between the draw pile, discard pile, and player decks
 *
 * @property isFlipped `true` if the card is currently face-up, `false` if face-down.
 * @property CardValue the face value of the card (e.g. [CardValue.ACE], [CardValue.TEN]).
 * @property CardSuit the suit of the card (e.g. [CardSuit.HEARTS], [CardSuit.SPADES]).
 *
 */
data class Card (
    var isFlipped : Boolean = false,
    val cardValue : CardValue,
    val cardSuit : CardSuit
)