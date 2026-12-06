package de.limbusdev.guardianmonsters.fwmengine.player

/** Appearance and identity saved independently for each of the four player slots. */
data class PlayerAppearance(
    var playerName: String = "Aventurero",
    var hairStyle: Int = 0,
    var clothesStyle: Int = 0,
    var skinTone: Int = 0
) {
    fun normalized(): PlayerAppearance {
        playerName = playerName.replace("|", "").replace("\n", " ").replace("\r", " ").trim().ifEmpty { "Aventurero" }.take(18)
        hairStyle = hairStyle.coerceIn(0, 3)
        clothesStyle = clothesStyle.coerceIn(0, 3)
        skinTone = skinTone.coerceIn(0, 3)
        return this
    }

    companion object {
        val HAIR_NAMES = arrayOf("Corto", "Puntiagudo", "Largo", "Rizado")
        val CLOTHES_NAMES = arrayOf("Azul", "Rojo", "Verde", "Violeta")
        val SKIN_NAMES = arrayOf("Claro", "Trigueño", "Moreno", "Oscuro")
    }
}
