package gui

import entity.*
import service.*
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.visual.ColorVisual

class StartGameMenuScene(private val rootService: RootService) :
    MenuScene(width = 1920, height = 1080, background = ColorVisual(Color.GREEN)), Refreshable {



    private val titleLabel = Label(
        posX = 560, posY = 80,
        width = 800, height = 100,
        text = "6-KARTEN GOLF",
        font = Font(size = 60, fontWeight = Font.FontWeight.BOLD, color = Color.BLACK)
    )

    val gameTypeComboBox = ComboBox<String>(
        posX = 760, posY = 200,
        width = 400, height = 45,
        font = Font(size = 20, Color.BLACK),
        prompt = "Choose Game Type",
        visual = ColorVisual(Color.WHITE),
    )

    val randomizeButton = Button(
        posX = 780, posY = 260,
        width = 360, height = 40,
        font = Font(size = 20, color = Color.BLACK),
        text = "RANDOMIZE PLAYER ORDER",
        alignment = Alignment.CENTER,
        visual = ColorVisual(Color(60, 130, 60))
    )

    private val playerSelectLabel = Label(
        posX = 435, posY = 318,
        width = 600, height = 30,
        font = Font(size = 16, color = Color.BLACK),
        text = "Players (min 2, max 4):",
    )

    private val namePromtLabel = Label(
        posX = 660, posY = 348,
        width = 550, height = 38,
        font = Font(size = 20, color = Color.BLACK),
        text = "Enter Name:",
        visual = ColorVisual(Color.WHITE),
        alignment = Alignment.CENTER_LEFT
    )

    val addPlayerButton = Button(
        posX = 1220, posY = 348,
        width = 200, height = 38,
        font = Font(size = 20, color = Color.BLACK),
        text = "ADD PLAYER",
        visual = ColorVisual(Color(60, 130, 60))
    )

    val nameField1 = TextField(
        posX = 660, posY = 446,
        width = 550, height = 38,
        font = Font(size = 20),
        prompt = "Player 1"
    )

    val removePlayer1Button = Button(
        posX = 1220, posY = 446,
        width = 40, height = 38,
        font = Font(size = 20, color = Color.BLACK),
        text = "x",
        visual = ColorVisual(Color.RED)
    )

    val nameField2 = TextField(
        posX = 660, posY = 494,
        width = 550, height = 38,
        font = Font(size = 20),
        prompt = "Player 2"
    )

    val removePlayer2Button = Button(
        posX = 1220, posY = 494,
        width = 40, height = 38,
        font = Font(size = 20, color = Color.BLACK),
        text = "x",
        visual = ColorVisual(Color.RED)
    )

    val nameField3 = TextField(
        posX = 660, posY = 542,
        width = 550, height = 38,
        font = Font(size = 20),
        prompt = "Player 3",
    )

    val removePlayer3Button = Button(
        posX = 1220, posY = 542,
        width = 40, height = 38,
        font = Font(size = 20, color = Color.BLACK),
        text = "x",
        visual = ColorVisual(Color.RED)
    )

    val nameField4 = TextField(
        posX = 660, posY = 590,
        width = 550, height = 38,
        font = Font(size = 20),
        prompt = "Player 4"
    )

    val removePlayer4Button = Button(
        posX = 1220, posY = 590,
        width = 40, height = 38,
        font = Font(size = 20, color = Color.BLACK),
        text = "x",
        visual = ColorVisual(Color.RED)
    )

    val startGameButton = Button(
        posX = 750, posY = 670,
        width = 250, height = 48,
        font = Font(size = 20, color = Color.BLACK),
        visual = ColorVisual(Color(60, 130, 60)),
        text = "START GAME",
    )

    val quitGameButton = Button(
        posX = 1100, posY = 670,
        width = 250, height = 48,
        font = Font(size = 20, color = Color.BLACK),
        visual = ColorVisual(Color.RED),
        text = "QUIT GAME",
    )
    fun getPlayerNames(): List<String> =
        listOf(nameField1, nameField2, nameField3, nameField4)
            .filter { it.isVisible }
            .map { it.text.trim() }
            .filter { it.isNotEmpty() }

    fun isTestGame(): Boolean = gameTypeComboBox.selectedItem == "Test-Modus"

    init {
        gameTypeComboBox.items = listOf("Normal", "Test-Modus")
        //gameTypeComboBox.selectedItem = "Normal"
        nameField3.isVisible = false
        removePlayer3Button.isVisible = false
        nameField4.isVisible = false
        removePlayer4Button.isVisible = false
        addComponents(titleLabel, gameTypeComboBox,
                    randomizeButton, playerSelectLabel, namePromtLabel,
                    addPlayerButton,
                    removePlayer1Button, removePlayer2Button,
                    removePlayer3Button, removePlayer4Button,
                    nameField1, nameField2, nameField3, nameField4,
                    quitGameButton, startGameButton
        )
        var visiblePlayersCounter = 2

        addPlayerButton.onMouseClicked = {
            if (visiblePlayersCounter == 2) {
                nameField3.isVisible = true;
                removePlayer3Button.isVisible = true;
                visiblePlayersCounter++;
            } else if (visiblePlayersCounter == 3) {
                nameField4.isVisible = true;
                removePlayer4Button.isVisible = true;
                visiblePlayersCounter++;
                addPlayerButton.isVisible = true
            }
        }

        removePlayer3Button.onMouseClicked = {
            nameField3.text = "Player 3"
            nameField3.isVisible = false;
            removePlayer3Button.isVisible = false;
            addPlayerButton.isDisabled = false;
            visiblePlayersCounter --;
        }

        removePlayer4Button.onMouseClicked = {
            nameField4.text = "Player 4"
            nameField4.isVisible = false;
            removePlayer4Button.isVisible = false;
            addPlayerButton.isDisabled = false;
            visiblePlayersCounter --;
        }
    }

}