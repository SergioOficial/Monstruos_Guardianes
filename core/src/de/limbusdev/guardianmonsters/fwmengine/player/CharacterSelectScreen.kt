package de.limbusdev.guardianmonsters.fwmengine.player

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.*
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.FitViewport
import de.limbusdev.guardianmonsters.Constant
import de.limbusdev.guardianmonsters.fwmengine.managers.SaveGameManager
import de.limbusdev.guardianmonsters.fwmengine.menus.ui.LanBattleScreen
import de.limbusdev.guardianmonsters.fwmengine.world.ui.AnimatedPersonSprite
import de.limbusdev.guardianmonsters.fwmengine.world.ui.WorldScreen
import de.limbusdev.guardianmonsters.services.Services

/** Four independent character slots shared by Story and LAN modes. */
class CharacterSelectScreen(private val lanMode: Boolean) : Screen {
    private val stage = Stage(FitViewport(Constant.WIDTHf, Constant.HEIGHTf))
    private val skin = Services.UI().defaultSkin
    private var selectedSlot = 0
    private var profile = PlayerAppearance()
    private val nameField = TextField("", TextField.TextFieldStyle().apply {
        font = skin.getFont("font16")
        fontColor = com.badlogic.gdx.graphics.Color.WHITE
        background = skin.getDrawable("black")
        cursor = skin.getDrawable("black")
        selection = skin.getDrawable("black")
    })
    private val slotButtons = ArrayList<TextButton>()
    private val detail = Label("", skin, "default-white")
    private val hairLabel = Label("", skin, "default-white")
    private val clothesLabel = Label("", skin, "default-white")
    private val skinLabel = Label("", skin, "default-white")
    private val preview = Image()
    private val startButton = TextButton(if (lanMode) "ELEGIR PARA LAN" else "JUGAR HISTORIA", skin, "button-96x32")
    private val saveButton = TextButton("GUARDAR PERSONAJE", skin, "button-96x32")
    private val backButton = TextButton("VOLVER", skin, "button-96x32")

    init {
        val root = Table()
        root.top()
        root.width = Constant.WIDTHf - 10f
        root.pad(4f)
        root.defaults().pad(1f)
        val title = Label(if (lanMode) "ELIGE TU LUCHADOR" else "ELIGE TU PERSONAJE", skin, "default-white")
        title.setAlignment(Align.center)
        root.add(title).colspan(4).expandX().fillX().padBottom(3f)
        root.row()
        for (slot in 0..3) {
            val button = TextButton("${slot + 1}", skin, "button-96x32")
            button.addListener(click { chooseSlot(slot) })
            slotButtons.add(button)
            root.add(button).width(92f).height(25f).expandX().fillX()
        }
        root.row()
        root.add(detail).colspan(4).expandX().fillX().center()
        root.row()
        nameField.messageText = "Nombre del personaje"
        root.add(nameField).colspan(4).width(250f).height(25f)
        root.row()
        root.add(preview).colspan(4).size(28f, 42f).center().pad(2f)
        root.row()
        root.add(hairLabel).colspan(2).left()
        val hairControls = Table()
        val hairPrev = TextButton("<", skin, "button-64x24")
        val hairNext = TextButton(">", skin, "button-64x24")
        hairPrev.addListener(click { profile.hairStyle = (profile.hairStyle + 3) % 4; refreshAppearance() })
        hairNext.addListener(click { profile.hairStyle = (profile.hairStyle + 1) % 4; refreshAppearance() })
        hairControls.add(hairPrev).size(26f, 20f); hairControls.add(hairNext).size(28f, 24f)
        root.add(hairControls).colspan(2).right()
        root.row()
        root.add(clothesLabel).colspan(2).left()
        val clothesControls = Table()
        val clothesPrev = TextButton("<", skin, "button-64x24")
        val clothesNext = TextButton(">", skin, "button-64x24")
        clothesPrev.addListener(click { profile.clothesStyle = (profile.clothesStyle + 3) % 4; refreshAppearance() })
        clothesNext.addListener(click { profile.clothesStyle = (profile.clothesStyle + 1) % 4; refreshAppearance() })
        clothesControls.add(clothesPrev).size(28f, 24f); clothesControls.add(clothesNext).size(28f, 24f)
        root.add(clothesControls).colspan(2).right()
        root.row()
        root.add(skinLabel).colspan(2).left()
        val skinControls = Table()
        val skinPrev = TextButton("<", skin, "button-64x24")
        val skinNext = TextButton(">", skin, "button-64x24")
        skinPrev.addListener(click { profile.skinTone = (profile.skinTone + 3) % 4; refreshAppearance() })
        skinNext.addListener(click { profile.skinTone = (profile.skinTone + 1) % 4; refreshAppearance() })
        skinControls.add(skinPrev).size(28f, 24f); skinControls.add(skinNext).size(28f, 24f)
        root.add(skinControls).colspan(2).right()
        root.row()
        root.add(saveButton).colspan(2).width(145f).height(27f)
        root.add(startButton).colspan(2).width(145f).height(32f)
        root.row()
        root.add(backButton).colspan(4).width(112f).height(25f)
        val scroll = ScrollPane(root, skin)
        scroll.setFillParent(true)
        scroll.setScrollingDisabled(true, false)
        stage.addActor(scroll)

        saveButton.addListener(click { persistProfile() })
        startButton.addListener(click { launchSelectedMode() })
        backButton.addListener(click { Services.ScreenManager().popScreen() })
        chooseSlot(0)
    }

    private fun click(action: () -> Unit) = object : com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
        override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) { action() }
    }

    private fun chooseSlot(slot: Int) {
        selectedSlot = slot
        SaveGameManager.selectSlot(slot)
        profile = SaveGameManager.getProfile(slot)
        nameField.text = profile.playerName
        val exists = SaveGameManager.hasSlotSave(slot)
        val guardianCount = if (exists) runCatching {
            SaveGameManager.getCurrentGameState().team.size
        }.getOrDefault(0) else 0
        detail.setText(
            if (exists && lanMode && guardianCount == 0) "CASILLA ${slot + 1} · AÚN SIN GUARDIANES"
            else if (exists) "CASILLA ${slot + 1} · PARTIDA GUARDADA"
            else "CASILLA ${slot + 1} · PERSONAJE NUEVO"
        )
        slotButtons.forEachIndexed { index, button ->
            val p = SaveGameManager.getProfile(index)
            button.setText("${index + 1}: ${if (SaveGameManager.hasSlotSave(index)) p.playerName else "VACÍA"}")
            button.isChecked = index == slot
        }
        startButton.setText(if (lanMode) "ELEGIR PARA LAN" else if (exists) "CONTINUAR" else "INICIAR HISTORIA")
        startButton.isDisabled = lanMode && (!exists || guardianCount == 0)
        refreshAppearance()
    }

    private fun refreshAppearance() {
        hairLabel.setText("PELO: ${PlayerAppearance.HAIR_NAMES[profile.hairStyle]}")
        clothesLabel.setText("ROPA: ${PlayerAppearance.CLOTHES_NAMES[profile.clothesStyle]}")
        skinLabel.setText("PIEL: ${PlayerAppearance.SKIN_NAMES[profile.skinTone]}")
        val sprite = AnimatedPersonSprite(profile)
        preview.drawable = TextureRegionDrawable(sprite.currentFrame)
    }

    private fun persistProfile() {
        profile.playerName = nameField.text
        profile.normalized()
        SaveGameManager.saveProfile(profile, selectedSlot)
        if (!SaveGameManager.hasSlotSave(selectedSlot)) {
            SaveGameManager.newSaveGame(selectedSlot)
        }
        detail.setText("PERSONAJE GUARDADO: ${profile.playerName}")
        chooseSlot(selectedSlot)
    }

    private fun launchSelectedMode() {
        profile.playerName = nameField.text
        profile.normalized()
        SaveGameManager.saveProfile(profile, selectedSlot)
        SaveGameManager.selectSlot(selectedSlot)
        if (lanMode) {
            Services.ScreenManager().pushScreen(LanBattleScreen(selectedSlot))
        } else {
            val exists = SaveGameManager.hasSlotSave(selectedSlot)
            val state = if (exists) SaveGameManager.loadSaveGame() else SaveGameManager.newSaveGame(selectedSlot)
            Services.ScreenManager().pushScreen(WorldScreen(state.map, 1, exists))
        }
    }

    override fun show() { Gdx.input.inputProcessor = stage }
    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.035f, 0.045f, 0.09f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }
    override fun resize(width: Int, height: Int) { stage.viewport.update(width, height, true) }
    override fun pause() {}
    override fun resume() {}
    override fun hide() { if (Gdx.input.inputProcessor === stage) Gdx.input.inputProcessor = null }
    override fun dispose() { stage.dispose() }
}
