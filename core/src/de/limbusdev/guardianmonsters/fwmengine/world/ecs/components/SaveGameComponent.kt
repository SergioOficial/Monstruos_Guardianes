package de.limbusdev.guardianmonsters.fwmengine.world.ecs.components

import de.limbusdev.guardianmonsters.fwmengine.world.ecs.LimbusBehaviour
import de.limbusdev.guardianmonsters.fwmengine.managers.SaveGameManager
import de.limbusdev.guardianmonsters.model.gamestate.GameState

object SaveGameComponent : LimbusBehaviour()
{
    var gameState: GameState? = null
    private val checkPoints = mutableSetOf<Int>()

    fun resetCheckPoints() { checkPoints.clear() }

    fun enableCheckPoint(checkPointID: Int) {
        checkPoints.add(checkPointID)
        SaveGameManager.setCheckpoint(checkPointID, true)
    }

    fun isCheckPointEnabled(checkPointID: Int): Boolean =
        checkPoints.contains(checkPointID) || SaveGameManager.isCheckpointEnabled(checkPointID)
}
