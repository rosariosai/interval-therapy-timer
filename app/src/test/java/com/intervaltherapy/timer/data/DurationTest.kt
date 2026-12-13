package com.intervaltherapy.timer.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationTest {
    @Test fun ten_minutes_30_15_without_rest_after_last_rounds_to_14_cycles() {
        assertEquals(14, Duration.cyclesFor(10, 30, 15, false)) // 14*45-15 = 615 s (15 s over) beats 13 -> 570 s (30 s under)
    }
    @Test fun ten_minutes_30_15_with_rest_after_last_rounds_to_13_cycles() {
        assertEquals(13, Duration.cyclesFor(10, 30, 15, true)) // 13*45 = 585 s (15 s under) beats 14 -> 630 s (30 s over)
    }
    @Test fun result_is_never_further_from_target_than_half_a_cycle() {
        for (m in listOf(2, 3, 7, 10, 45)) for (e in listOf(7, 30, 41)) for (p in listOf(0, 15, 22)) for (r in listOf(true, false)) {
            val c = Duration.cyclesFor(m, e, p, r)
            val total = c * (e + p) - if (r) 0 else p
            if (c > Limits.CYCLES_MIN && c < Limits.CYCLES_MAX) assert(Math.abs(total - m * 60) * 2 <= (e + p)) { "m=$m e=$e p=$p r=$r c=$c total=$total" }
        }
    }
    @Test fun at_least_one_cycle_even_if_exercise_longer_than_target() {
        assertEquals(1, Duration.cyclesFor(1, 600, 600, true))
    }
    @Test fun capped_at_99_cycles() {
        assertEquals(99, Duration.cyclesFor(180, 1, 0, true))
    }
    @Test fun settings_normalized_derives_cycles_only_in_minutes_mode() {
        val s = AppSettings(cycles = 7, exerciseSec = 30, pauseSec = 15, minutesMode = false, targetMinutes = 10)
        assertEquals(7, s.normalized().cycles)
        assertEquals(14, s.copy(minutesMode = true).normalized().cycles)
    }
    @Test fun isModified_in_minutes_mode_compares_minutes() {
        val t = SavedTimer("A", 13, 30, 15, 10)
        val s = AppSettings(cycles = 13, exerciseSec = 30, pauseSec = 15, minutesMode = true, targetMinutes = 10, savedTimers = listOf(t), selectedTimer = "A")
        assertEquals(false, s.isModified)
        assertEquals(true, s.copy(targetMinutes = 11).isModified)
        assertEquals(true, s.copy(minutesMode = false).isModified)
    }
    @Test fun saved_timer_with_minutes_roundtrips_and_old_four_field_lines_load() {
        val l = listOf(SavedTimer("A", 13, 30, 15, 10), SavedTimer("B", 5, 30, 15))
        assertEquals(l, SavedTimers.decode(SavedTimers.encode(l)))
        assertEquals(listOf(SavedTimer("Old", 4, 20, 10)), SavedTimers.decode("Old\t4\t20\t10"))
    }
}

class PaletteTest {
    @org.junit.Test fun unknown_or_missing_palette_falls_back_to_teal() {
        assertEquals(Palette.TEAL, Palette.from(null))
        assertEquals(Palette.TEAL, Palette.from("nonsense"))
        assertEquals(Palette.LAZIO, Palette.from("LAZIO"))
        assertEquals(Palette.ROMA, Palette.from("ROMA"))
    }
}
