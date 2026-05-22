package gui


import service.RootService
import tools.aqua.bgw.core.BoardGameApplication
import java.lang.System.exit

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */

    private val rootService = RootService()

    /**
     * The main game scene displayed in the application.
     */
    private val helloScene = HelloScene()
    private val startGameMenuScene = StartGameMenuScene(rootService)
    private val cardGolfGameScene  = CardGolfGameScene(rootService)

    /**
     * Initializes the application by displaying the [HelloScene].
     */
    private var randomHelp = false
    init {
        rootService.addRefreshables(startGameMenuScene, cardGolfGameScene)
        startGameMenuScene.randomizeButton.onMouseClicked = {randomHelp = true}
        startGameMenuScene.startGameButton.onMouseClicked = {
            println("Button clicked!")
            val names = startGameMenuScene.getPlayerNames()
            println("Names: $names")
            if (names.size >= 2) {
                println("Starting game...")
                rootService.gameService.startGame(
                    playerNames = names,
                    isTestGame  = startGameMenuScene.isTestGame(),
                    isRandom    = randomHelp
                )
                println("Showing game scene...")
                hideMenuScene()
                showGameScene(cardGolfGameScene)
            }
        }

        startGameMenuScene.quitGameButton.onMouseClicked = { exit() }
        showMenuScene(startGameMenuScene)
    }
}

