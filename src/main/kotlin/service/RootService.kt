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
    fun addRefreshable(refreshable: Refreshable) {
        refreshables.add(refreshable)
        gameService.addRefreshable(refreshable)
        playerActionService.addRefreshable(refreshable)
    }

    fun addRefreshables(vararg toAdd: Refreshable) {
        toAdd.forEach(::addRefreshable)
    }
}