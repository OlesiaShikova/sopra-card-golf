package service

import entity.Game


/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 *
 */
class RootService {
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)

    var currentGame: Game? = null
    val refreshables: MutableList<Refreshable> = mutableListOf()

    /**
     * Adds a refreshable observer to receive game state updates.
     * @param refreshable The observer to be added
     */
    fun addRefreshable(refreshable: Refreshable) {
        refreshables.add(refreshable)
        gameService.addRefreshable(refreshable)
        playerActionService.addRefreshable(refreshable)
    }

    /**
     * Adds multiple refreshable observers at once.
     * @param toAdd One or more Refreshable objects to be added
     */
    fun addRefreshables(vararg toAdd: Refreshable) {
        toAdd.forEach(::addRefreshable)
    }
}