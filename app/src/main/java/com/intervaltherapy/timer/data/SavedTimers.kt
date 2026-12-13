package com.intervaltherapy.timer.data

/** [minutes] is the minutes target when the timer was saved in Minutes mode, null in Cycles mode. */
data class SavedTimer(val name: String, val cycles: Int, val exerciseSec: Int, val pauseSec: Int, val minutes: Int? = null)

sealed interface SaveResult {
    data class Ok(val list: List<SavedTimer>) : SaveResult
    data object BadName : SaveResult
    data object TooLong : SaveResult
    data object Full : SaveResult
    data class Duplicate(val existing: String) : SaveResult
}

/** Pure rules for the list of saved timers; no Android classes so it is unit-testable on the JVM. */
object SavedTimers {
    const val MAX_COUNT = 20
    const val MAX_NAME = 30

    fun cleanName(raw: String): String =
        raw.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ').trim()

    private fun nameError(clean: String): SaveResult? = when {
        clean.isEmpty() -> SaveResult.BadName
        clean.length > MAX_NAME -> SaveResult.TooLong
        else -> null
    }

    fun find(list: List<SavedTimer>, name: String?): SavedTimer? =
        if (name == null) null else list.firstOrNull { it.name.equals(name, ignoreCase = true) }

    fun add(list: List<SavedTimer>, t: SavedTimer): SaveResult {
        val name = cleanName(t.name)
        nameError(name)?.let { return it }
        find(list, name)?.let { return SaveResult.Duplicate(it.name) }
        if (list.size >= MAX_COUNT) return SaveResult.Full
        return SaveResult.Ok(list + t.copy(name = name))
    }

    /** Replaces the values of the timer with the same name (ignoring case), keeping its position and stored name. */
    fun overwrite(list: List<SavedTimer>, t: SavedTimer): List<SavedTimer> =
        list.map { if (it.name.equals(cleanName(t.name), ignoreCase = true)) t.copy(name = it.name) else it }

    fun rename(list: List<SavedTimer>, old: String, newName: String): SaveResult {
        val name = cleanName(newName)
        nameError(name)?.let { return it }
        list.firstOrNull { !it.name.equals(old, ignoreCase = true) && it.name.equals(name, ignoreCase = true) }
            ?.let { return SaveResult.Duplicate(it.name) }
        return SaveResult.Ok(list.map { if (it.name.equals(old, ignoreCase = true)) it.copy(name = name) else it })
    }

    fun delete(list: List<SavedTimer>, name: String): List<SavedTimer> =
        list.filterNot { it.name.equals(name, ignoreCase = true) }

    fun encode(list: List<SavedTimer>): String =
        list.joinToString("\n") { "${cleanName(it.name)}\t${it.cycles}\t${it.exerciseSec}\t${it.pauseSec}\t${it.minutes ?: 0}" }

    fun decode(text: String?): List<SavedTimer> {
        if (text.isNullOrEmpty()) return emptyList()
        val out = ArrayList<SavedTimer>()
        for (line in text.split('\n')) {
            val f = line.split('\t')
            if (f.size != 4 && f.size != 5) continue
            val name = cleanName(f[0])
            val c = f[1].toIntOrNull()
            val e = f[2].toIntOrNull()
            val p = f[3].toIntOrNull()
            val m = f.getOrNull(4)?.toIntOrNull()?.takeIf { it > 0 }?.coerceIn(Duration.MINUTES_MIN, Duration.MINUTES_MAX)
            if (name.isEmpty() || name.length > MAX_NAME || c == null || e == null || p == null) continue
            if (out.size >= MAX_COUNT || out.any { it.name.equals(name, ignoreCase = true) }) continue
            out += SavedTimer(
                name,
                c.coerceIn(Limits.CYCLES_MIN, Limits.CYCLES_MAX),
                e.coerceIn(Limits.EXERCISE_MIN, Limits.EXERCISE_MAX),
                p.coerceIn(Limits.PAUSE_MIN, Limits.PAUSE_MAX),
                m,
            )
        }
        return out
    }
}
