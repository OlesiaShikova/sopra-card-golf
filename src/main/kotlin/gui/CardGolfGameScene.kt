package gui


import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.visual.ColorVisual
import java.awt.Color
import java.awt.Font
import java.awt.Label


/**
 * Main game scene using real card images via [CardImageLoader].
 *
 * Layout:
 *  - Game Log        (top-left)
 *  - 4 player grids  (2×3 CardViews each, in the 4 screen quadrants)
 *  - Draw / Discard  (center, real CardViews)
 *  - DRAW / FLIP ONE / FLIP TWO buttons (center)
 *  - END TURN        (bottom-left)
 *  - Current player  (bottom-right)
 */
class CardGolfGameScene(private val rootService: RootService) :
    BoardGameScene(width = 1920, height = 1200, background = ColorVisual(Color(30, 110, 50))),
    Refreshable {

    private val imageLoader = CardImageLoader()

    private val logTitleLabel = Label(
        posX = 30, posY = 30, width = 280, height = 28,
        text = "Game Log",
        font = Font(size = 16, fontWeight = Font.FontWeight.BOLD, color = Color.WHITE)
    )

    val logEntryLabels: List<Label> = (0..5).map { i ->
        Label(
            posX = 30, posY = 62 + i * 28, width = 320, height = 26,
            text = "",
            font = Font(size = 12, color = Color(200, 230, 200))
        )
    }



    private fun fullPlayerNameLabel(list : MutableList<Label>) : MutableList<Label> {
        list.add(Label(posX = 370, posY = 56, width = 340, height = 30, text = "aaa",
                                    font = Font(size = 16, color = Color(200, 230, 200))))
        list.add(Label(posX = 1110, posY = 56, width = 340, height = 30, text = "bbb",
            font = Font(size = 16, color = Color(200, 230, 200))))

        list.add(Label(posX = 370, posY = 626, width = 340, height = 30, text = "ccc",
            font = Font(size = 16, color = Color(200, 230, 200))))
        list.add(Label(posX = 1110, posY = 626, width = 340, height = 30, text = "ddd",
            font = Font(size = 16, color = Color(200, 230, 200))))
        return list
    }
    private val helpList = mutableListOf<Label>()
    val playerNameLabels = fullPlayerNameLabel(helpList)


    private fun fullPlayerCardViews(list : MutableList<CardView>) : MutableList<CardView> {
        list.add(CardView(posX = 370, posY = 90, width = 100, height = 170, front = imageLoader.backImage,
                                                                    back = imageLoader.backImage))
        list.add(CardView(posX = 370+110, posY = 90, width = 100, height = 170, front = imageLoader.backImage,
                                                                    back = imageLoader.backImage))
        list.add(CardView(posX = 370+220, posY = 90, width = 100, height = 170, front = imageLoader.backImage,
                                                                    back = imageLoader.backImage))
        list.add(CardView(posX = 370, posY = 90+210,width = 100, height = 170, front = imageLoader.backImage,
                                                                    back = imageLoader.backImage))
        list.add(CardView(posX = 370+110, posY = 90+210,width = 100, height = 170, front = imageLoader.backImage,
                                                                    back = imageLoader.backImage))
        list.add(CardView(posX = 370+220, posY = 90+210,width = 100, height = 170, front = imageLoader.backImage,
                                                                    back = imageLoader.backImage))

        list.add(CardView(posX = 1110, posY = 90, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+110, posY = 90, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+220, posY = 90, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110, posY = 90+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+110, posY = 90+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+220, posY = 90+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))

        list.add(CardView(posX = 370, posY = 660, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 370+110, posY = 660, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 370+220, posY = 660, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 370, posY = 660+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 370+110, posY = 660+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 370+220, posY = 660+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))

        list.add(CardView(posX = 1110, posY = 660, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+110, posY = 660, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+220, posY = 660, width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110, posY = 660+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+110, posY = 660+210,width = 100, height = 170, front = imageLoader.backImage,
            back = imageLoader.backImage))
        list.add(CardView(posX = 1110+220, posY = 660+210,width = 100, height = 170,front = imageLoader.backImage,
            back = imageLoader.backImage))
        return list
    }
    private val helpList2 = mutableListOf<CardView>()
    val playerCardViews = fullPlayerCardViews(helpList2)

    val drawPileTopView = CardView(
        posX = 780, posY = 450, width = 100, height = 145,
        front = imageLoader.blankImage,
        back  = imageLoader.backImage
    )

    val discardPileTopView = CardView(
        posX = 920, posY = 450, width = 100, height = 145,
        front = imageLoader.blankImage,
        back  = imageLoader.backImage
    )

    private val drawHeaderLabel = Label(
        posX = 780, posY = 500, width = 100, height = 24,
        text = "Draw",
        font = Font(size = 14, color = Color.BLACK),
        visual = ColorVisual(Color.WHITE)
    )

    private val discardHeaderLabel = Label(
        posX = 920, posY = 500, width = 100, height = 24,
        text = "Discard",
        font = Font(size = 14, color = Color.BLACK),
        visual = ColorVisual(Color.WHITE)
    )

    val game = checkNotNull(rootService.currentGame)
    private val playerNameLabel = Label(
        posX = 1800, posY = 1180, width = 100, height = 24, text = game.currentPlayer.name,
        font = Font(size = 14, color = Color.BLACK),
        visual = ColorVisual(Color.WHITE)
    )

    init {
        addComponents(logTitleLabel, drawPileTopView, discardPileTopView, drawHeaderLabel, discardHeaderLabel, playerNameLabel)
//        logEntryLabels.forEach {addComponents(it)}
//        playerNameLabels.forEach {addComponents(it)}
        playerCardViews.forEach {it.apply {showBack()}}
        playerCardViews.forEach {addComponents(it)}
        drawPileTopView.apply {showBack()}
        discardPileTopView.apply {showBack()}

    }

}