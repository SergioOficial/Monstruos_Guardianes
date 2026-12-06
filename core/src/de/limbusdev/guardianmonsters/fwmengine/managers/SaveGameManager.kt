package de.limbusdev.guardianmonsters.fwmengine.managers

import com.badlogic.ashley.core.Engine
import com.badlogic.ashley.core.Entity
import com.badlogic.gdx.Gdx
import com.esotericsoftware.kryo.Kryo
import com.esotericsoftware.kryo.io.Input
import com.esotericsoftware.kryo.io.Output
import de.limbusdev.guardianmonsters.Constant
import de.limbusdev.guardianmonsters.CoreSL
import de.limbusdev.guardianmonsters.fwmengine.player.PlayerAppearance
import de.limbusdev.guardianmonsters.fwmengine.world.ecs.GameArea
import de.limbusdev.guardianmonsters.fwmengine.world.ecs.components.*
import de.limbusdev.guardianmonsters.guardians.GuardiansServiceLocator
import de.limbusdev.guardianmonsters.guardians.items.Inventory
import de.limbusdev.guardianmonsters.guardians.monsters.GuardoSphere
import de.limbusdev.guardianmonsters.model.gamestate.GameState
import de.limbusdev.guardianmonsters.model.gamestate.SerializableGameState
import de.limbusdev.guardianmonsters.utils.getComponent
import de.limbusdev.utils.logDebug

class SaveGameManager {
    private var gameArea: GameArea? = null

    constructor() { getCurrentGameState() }
    constructor(gameArea: GameArea) { this.gameArea = gameArea; activeMapId = gameArea.areaID }

    fun addedToEngine(engine: Engine) {}

    fun update(deltaTime: Float) {}

    fun saveGame() {
        gameArea?.let { activeMapId = it.areaID }
        saveActiveGame()
    }

    companion object {
        private const val TAG = "SaveGameManager"
        private const val SLOT_COUNT = 4
        private var gameState: GameState? = null
        private var activeSlot: Int = 0
        private var activeMapId: Int = Constant.startMap

        private fun savePath(slot: Int = activeSlot) = "gamestate/slot$slot.sav"
        private fun prefs() = Gdx.app.getPreferences("MonstruosGuardianesProfiles")

        fun activeSlot(): Int = activeSlot
        fun activeMap(): Int = activeMapId

        fun selectSlot(slot: Int) {
            require(slot in 0 until SLOT_COUNT)
            activeSlot = slot
            prefs().putInteger("activeSlot", slot).flush()
            SaveGameComponent.resetCheckPoints()
            // Do not deserialize a save merely because the player is browsing slots.
            // Load it only when Story/LAN actually needs it. This avoids triggering
            // asset/save initialization while the character-selection screen is opening.
            gameState = null
        }

        fun hasSlotSave(slot: Int): Boolean {
            if (slot !in 0 until SLOT_COUNT) return false
            val target = Gdx.files.local(savePath(slot))
            if (slot == 0 && !target.exists()) {
                val legacy = Gdx.files.local("gamestate/gamestate0.sav")
                if (legacy.exists()) {
                    target.parent().mkdirs()
                    runCatching { legacy.copyTo(target) }
                }
            }
            return target.exists()
        }

        fun doesGameSaveExist() = hasSlotSave(activeSlot)

        fun hasAnySlotSave(): Boolean = (0 until SLOT_COUNT).any { hasSlotSave(it) }

        fun getProfile(slot: Int = activeSlot): PlayerAppearance {
            val p = prefs()
            val prefix = "slot$slot."
            return PlayerAppearance(
                p.getString(prefix + "name", "Aventurero"),
                p.getInteger(prefix + "hair", 0),
                p.getInteger(prefix + "clothes", 0),
                p.getInteger(prefix + "skin", 0)
            ).normalized()
        }

        fun saveProfile(profile: PlayerAppearance, slot: Int = activeSlot) {
            if (slot !in 0 until SLOT_COUNT) return
            val normalized = profile.normalized()
            val p = prefs()
            val prefix = "slot$slot."
            p.putString(prefix + "name", normalized.playerName)
            p.putInteger(prefix + "hair", normalized.hairStyle)
            p.putInteger(prefix + "clothes", normalized.clothesStyle)
            p.putInteger(prefix + "skin", normalized.skinTone)
            p.flush()
        }

        fun getActiveProfile(): PlayerAppearance = getProfile(activeSlot)

        fun setCheckpoint(id: Int, enabled: Boolean = true) {
            val p = prefs()
            val key = "slot$activeSlot.checkpoint.$id"
            p.putBoolean(key, enabled)
            p.flush()
        }

        fun isCheckpointEnabled(id: Int): Boolean =
            prefs().getBoolean("slot$activeSlot.checkpoint.$id", false)

        fun newSaveGame(slot: Int = activeSlot): GameState {
            selectSlot(slot)
            val items = GuardiansServiceLocator.items
            val inventory = Inventory()
            repeat(4) { inventory.putIntoInventory(items.getItem("bread")) }
            repeat(3) { inventory.putIntoInventory(items.getItem("potion-blue")) }
            inventory.putIntoInventory(items.getItem("angel-tear"))
            inventory.putIntoInventory(items.getItem("sword-wood"))
            inventory.putIntoInventory(items.getItem("claws-wood"))
            val team = TeamComponent()
            gameState = GameState(Constant.startMap, Constant.startX, Constant.startY,
                1, 1, team.team, inventory, GuardoSphere())
            activeMapId = Constant.startMap
            for (id in 1..32) setCheckpoint(id, false)
            persistState()
            return gameState!!
        }

        fun getCurrentGameState(): GameState {
            if (gameState == null) {
                activeSlot = prefs().getInteger("activeSlot", activeSlot).coerceIn(0, SLOT_COUNT - 1)
                gameState = loadSaveGame()
            }
            return gameState!!
        }

        fun loadSaveGame(): GameState {
            val kryo = Kryo()
            KryoSerializer.addLibGdxSerializers(kryo)
            if (hasSlotSave(activeSlot)) {
                try {
                    val handle = Gdx.files.local(savePath())
                    Input(handle.read()).use { input ->
                        val state = kryo.readObject(input, SerializableGameState::class.java)
                        gameState = SerializableGameState.deserialize(state)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Preserve the original save before recovering. Never destroy the
                    // only copy of a player's progress when a newer build cannot read it.
                    runCatching {
                        val original = Gdx.files.local(savePath())
                        if (original.exists()) {
                            val backup = Gdx.files.local(savePath() + ".backup")
                            if (!backup.exists()) original.copyTo(backup)
                        }
                    }
                    gameState = createFreshState()
                    // Do not overwrite the unreadable original save automatically.
                }
            } else {
                gameState = createFreshState()
            }
            activeMapId = gameState!!.map
            return gameState!!
        }

        private fun createFreshState(): GameState {
            val items = GuardiansServiceLocator.items
            val inventory = Inventory()
            repeat(4) { inventory.putIntoInventory(items.getItem("bread")) }
            repeat(3) { inventory.putIntoInventory(items.getItem("potion-blue")) }
            inventory.putIntoInventory(items.getItem("angel-tear"))
            inventory.putIntoInventory(items.getItem("sword-wood"))
            inventory.putIntoInventory(items.getItem("claws-wood"))
            return GameState(Constant.startMap, Constant.startX, Constant.startY, 1, 1,
                TeamComponent().team, inventory, GuardoSphere())
        }

        fun saveActiveGame() {
            try {
                val hero = CoreSL.world.hero
                val state = getCurrentGameState()
                state.gridx = hero.transform.onGrid.x
                state.gridy = hero.transform.onGrid.y
                state.map = activeMapId
                hero.get<TeamComponent>()?.let { state.team = it.team }
                hero.get<InventoryComponent>()?.let { state.inventory = it.inventory }
                hero.get<GuardoSphereComponent>()?.let { state.guardoSphere = it.guardoSphere }
                gameState = state
                persistState()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        private fun persistState() {
            val state = gameState ?: return
            try {
                val kryo = Kryo()
                KryoSerializer.addLibGdxSerializers(kryo)
                val handle = Gdx.files.local(savePath())
                handle.parent().mkdirs()
                Output(handle.write(false)).use { output ->
                    kryo.writeObject(output, SerializableGameState(state))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
}
