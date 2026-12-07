package de.limbusdev.guardianmonsters.fwmengine.menus.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.actions.Actions.*
import com.badlogic.gdx.scenes.scene2d.actions.Actions.show as showActor
import com.badlogic.gdx.scenes.scene2d.actions.Actions.hide as hideActor
import com.badlogic.gdx.scenes.scene2d.actions.Actions.run as runThis
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Dialog
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport

import de.limbusdev.guardianmonsters.Constant
import de.limbusdev.guardianmonsters.assets.paths.AssetPath
import de.limbusdev.guardianmonsters.fwmengine.managers.SaveGameManager
import de.limbusdev.guardianmonsters.fwmengine.world.ui.WorldScreen
import de.limbusdev.guardianmonsters.scene2d.*
import de.limbusdev.guardianmonsters.services.Services
import de.limbusdev.guardianmonsters.ui.widgets.CreditsScreenWidget
import de.limbusdev.guardianmonsters.ui.widgets.StartScreenWidget
import ktx.actors.then
import ktx.style.get

class MainMenuScreen : Screen
{
    private val black: Image
    private lateinit var stage: Stage
    private lateinit var startMenu: Group
    private lateinit var introScreen: Group
    private lateinit var logoScreen: StartScreenWidget
    private lateinit var credits: CreditsScreenWidget

    init
    {
        val skin = Services.UI().defaultSkin
        black = makeImage(skin["black"], Scene2DLayout(Constant.WIDTHf, Constant.HEIGHTf))
        setUpIntro(skin)
        setUpUI(skin)
        setUpStartMenu(skin)
        stage.addActor(black)
        stage.addActor(introScreen)
    }

    override fun show()
    {
        Gdx.input.inputProcessor = stage
        Services.Audio().playLoopMusic(AssetPath.Audio.Music.BG_TOWN_0)
        introScreen.addAction(fadeIn(1f) then delay(1f) then fadeOut(1f) then hideActor())
        black.addAction(delay(3f) then fadeOut(1f) then hideActor())
    }

    override fun render(delta: Float)
    {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int)
    {
        stage.viewport.update(width, height)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {}

    fun setUpUI(skin: Skin)
    {
        stage = Stage(FitViewport(Constant.WIDTHf, Constant.HEIGHTf))
        Gdx.input.inputProcessor = stage
        logoScreen = StartScreenWidget(skin)
        logoScreen.startButton.replaceOnButtonClick {
            logoScreen.addAction(fadeOut(1f) then hideActor())
            startMenu.addAction(alpha(0f) then showActor() then delay(1f) then fadeIn(1f))
        }
        stage.addActor(logoScreen)
    }

    fun setUpStartMenu(skin: Skin)
    {
        startMenu = Group()
        val bg = makeImage(skin["black"], Scene2DLayout(Constant.WIDTHf, Constant.HEIGHTf), startMenu)
        bg.addAction(alpha(.75f))
        val mon = Image(Services.Media().getMonsterSprite(100, 0))
        mon.setup(PositionXYA(Constant.WIDTHf - 8, 8f, Align.bottomRight))
        startMenu.addActor(mon)

        val i18n = Services.I18N().General()
        var label = i18n.get("main_menu_start_new")
        val buttonStart = TextButton(label, skin, "button-96x32")
        buttonStart.replaceOnButtonClick {
            SaveGameManager.selectSlot(0)
            val state = SaveGameManager.newSaveGame(0)
            Services.ScreenManager().pushScreen(WorldScreen(state.map, 1, false))
        }

        label = i18n.get("main_menu_load_saved")
        val buttonContinue = TextButton(label, skin, "button-96x32")
        buttonContinue.replaceOnButtonClick {
            SaveGameManager.selectSlot(0)
            val state = SaveGameManager.loadSaveGame()
            Services.ScreenManager().pushScreen(WorldScreen(state.map, 1, true))
        }

        credits = CreditsScreenWidget(skin)
        val buttonCredits = TextButton(i18n.get("main_menu_credits"), skin, "button-96x32")
        buttonCredits.replaceOnButtonClick {
            startMenu.addAction(fadeOut(1f) then hideActor() then delay(20f) then showActor() then fadeIn(1f))
            stage.addActor(credits)
            credits.start(20f)
        }

        val tableButtons = Table()
        tableButtons.top().left()
        tableButtons.debug = false
        tableButtons.setSize(112f, Constant.HEIGHTf)
        tableButtons.setPosition(4f, Constant.HEIGHTf - 4, Align.topLeft)

        if (SaveGameManager.hasAnySlotSave()) {
            tableButtons.add(buttonContinue).size(112f, 32f).spaceBottom(2f)
            tableButtons.row()
        }
        tableButtons.add(buttonStart).size(112f, 32f).spaceBottom(2f)
        tableButtons.row()
        tableButtons.add(buttonCredits).size(112f, 32f).spaceBottom(2f)

        val guidePanel = Table()
        guidePanel.background = skin.getDrawable("black")
        guidePanel.pad(8f)
        guidePanel.defaults().pad(4f)
        guidePanel.setSize(Constant.WIDTHf - 24f, Constant.HEIGHTf - 24f)
        guidePanel.setPosition(Constant.WIDTHf / 2f, Constant.HEIGHTf / 2f, Align.center)

        val guideTitle = Label("GUÍA DE MONSTRUOS GUARDIANES", skin, "default-white")
        guideTitle.setAlignment(Align.center)
        guidePanel.add(guideTitle).expandX().fillX().padBottom(6f)
        guidePanel.row()

        val guideText = Label(
            "MOVIMIENTO\nUsa la cruceta para caminar.\n\n" +
            "BOTONES\nA: hablar, examinar y avanzar diálogos.  B: cerrar diálogos.  C: abrir equipo e inventario.\n\n" +
            "AVENTURA\nHabla con los habitantes, lee letreros, busca pistas, pisa interruptores y empuja cajas.\n\n" +
            "TU PRIMER GUARDIÁN\nHabla con tus padres y vuelve con el tío Fir. Él te entregará a Fordin antes de la ceremonia en la Catedral.\n\n" +
            "PARTIDA\nEl progreso de tu aventura se guarda automáticamente mientras juegas y al salir o pausar. No necesitas pulsar GUARDAR.",
            skin,
            "default-white"
        )
        guideText.setWrap(true)
        guidePanel.add(guideText).width(Constant.WIDTHf - 52f).height(Constant.HEIGHTf - 112f).expand().fill().padBottom(6f)
        guidePanel.row()

        val guideButtons = Table()
        val htmlGuideButton = TextButton("ABRIR GUÍA HTML", skin, "button-96x32")
        htmlGuideButton.replaceOnButtonClick {
            Gdx.net.openURI("https://htmlpreview.github.io/?https://raw.githubusercontent.com/SergioOficial/Monstruos_Guardianes/main/docs/tutorial.html")
        }
        val closeGuideButton = TextButton("CERRAR", skin, "button-96x32")
        closeGuideButton.replaceOnButtonClick { guidePanel.isVisible = false }
        guideButtons.add(htmlGuideButton).width(170f).height(32f).padRight(8f)
        guideButtons.add(closeGuideButton).width(112f).height(32f)
        guidePanel.add(guideButtons).center()
        guidePanel.isVisible = false

        val buttonGuide = TextButton("CÓMO JUGAR", skin, "button-96x32")
        buttonGuide.replaceOnButtonClick { guidePanel.isVisible = true }
        tableButtons.add(buttonGuide).size(112f, 32f).spaceBottom(2f)
        tableButtons.row()
        val buttonLan = TextButton("COMBATE LAN", skin, "button-96x32")
        buttonLan.replaceOnButtonClick {
            SaveGameManager.selectSlot(0)
            Services.ScreenManager().pushScreen(LanBattleScreen(0))
        }
        tableButtons.add(buttonLan).size(112f, 32f).spaceBottom(2f)
        tableButtons.row()

        val buttonWhatsApp = TextButton("REPORTAR ERROR", skin, "button-96x32")
        buttonWhatsApp.replaceOnButtonClick {
            Gdx.net.openURI("https://wa.me/5358090650?text=Hola%2C%20encontr%C3%A9%20un%20error%20o%20un%20texto%20sin%20traducir%20en%20Monstruos%20Guardianes.")
        }
        tableButtons.add(buttonWhatsApp).size(112f, 32f).spaceBottom(2f)
        tableButtons.row()

        startMenu.addActor(tableButtons)
        startMenu.isVisible = false
        stage.addActor(startMenu)
        stage.addActor(guidePanel)
    }

    fun setUpIntro(skin: Skin)
    {
        val logos = Services.Media().getTextureAtlas(AssetPath.Spritesheet.LOGOS)
        introScreen = Group()
        makeImage(skin["black"], Scene2DLayout(Constant.WIDTHf, Constant.HEIGHTf), introScreen)
        val logo = Image(logos.findRegion("limbusdevIntro"))
        logo.setup(PositionXYA(Constant.WIDTHf / 2, Constant.HEIGHTf / 2, Align.center), introScreen)
    }
}
