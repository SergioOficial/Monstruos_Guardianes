package de.limbusdev.guardianmonsters.guardians.monsters

/**
 * Rango de rareza de una especie de Guardián.
 * Los rangos se guardan en guardians.json para que los eventos futuros
 * puedan consultar la rareza sin depender de la interfaz.
 */
enum class GuardianRank(val code: String, val displayName: String, val order: Int) {
    COMMON("C", "Común", 1),
    UNCOMMON("B", "Poco común", 2),
    RARE("A", "Raro", 3),
    EPIC("S", "Épico", 4),
    LEGENDARY("SS", "Legendario", 5);

    companion object {
        fun fromCode(code: String?): GuardianRank =
            values().firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) }
                ?: COMMON
    }
}
