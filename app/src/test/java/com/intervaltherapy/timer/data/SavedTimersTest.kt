package com.intervaltherapy.timer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedTimersTest {
    private fun t(n: String, c: Int = 5, e: Int = 30, p: Int = 15) = SavedTimer(n, c, e, p)

    @Test fun cleanName_trims_and_replaces_tabs_and_newlines() {
        assertEquals("Knee A B", SavedTimers.cleanName("  Knee\tA\nB "))
    }

    @Test fun add_rejects_blank_name() {
        assertEquals(SaveResult.BadName, SavedTimers.add(emptyList(), t("   ")))
    }

    @Test fun add_rejects_name_over_30() {
        assertEquals(SaveResult.TooLong, SavedTimers.add(emptyList(), t("a".repeat(31))))
        assertTrue(SavedTimers.add(emptyList(), t("a".repeat(30))) is SaveResult.Ok)
    }

    @Test fun add_rejects_21st_timer() {
        val list = (1..20).map { t("T$it") }
        assertEquals(SaveResult.Full, SavedTimers.add(list, t("T21")))
        assertEquals(20, list.size)
    }

    @Test fun add_detects_duplicate_ignoring_case() {
        assertEquals(SaveResult.Duplicate("Knee"), SavedTimers.add(listOf(t("Knee")), t("knee")))
    }

    @Test fun add_duplicate_beats_full_when_20_saved() {
        val list = (1..20).map { t("T$it") }
        assertEquals(SaveResult.Duplicate("T3"), SavedTimers.add(list, t("t3")))
    }

    @Test fun add_trims_name_when_storing() {
        val r = SavedTimers.add(emptyList(), t("  Neck ")) as SaveResult.Ok
        assertEquals("Neck", r.list[0].name)
    }

    @Test fun overwrite_replaces_values_keeps_position() {
        val r = SavedTimers.overwrite(listOf(t("A"), t("B"), t("C")), t("b", 9, 99, 9))
        assertEquals(listOf("A", "B", "C"), r.map { it.name })
        assertEquals(t("B", 9, 99, 9), r[1])
    }

    @Test fun rename_to_existing_other_name_is_duplicate() {
        val r = SavedTimers.rename(listOf(t("A"), t("B")), "A", "b")
        assertEquals(SaveResult.Duplicate("B"), r)
    }

    @Test fun rename_to_same_name_with_different_case_is_allowed() {
        val r = SavedTimers.rename(listOf(t("knee")), "knee", "Knee") as SaveResult.Ok
        assertEquals("Knee", r.list[0].name)
    }

    @Test fun delete_removes_by_name_ignoring_case() {
        assertEquals(listOf("B"), SavedTimers.delete(listOf(t("A"), t("B")), "a").map { it.name })
    }

    @Test fun encode_decode_roundtrip_keeps_accents_and_emoji() {
        val list = listOf(t("Ginocchio più forte \uD83D\uDCAA", 3, 45, 10), t("Spalla", 8, 20, 0))
        assertEquals(list, SavedTimers.decode(SavedTimers.encode(list)))
    }

    @Test fun decode_skips_bad_lines_and_clamps_numbers() {
        val r = SavedTimers.decode("garbage\nNeck\t0\t9999\t-5\n\nOnly\tx\t1\t1")
        assertEquals(listOf(t("Neck", 1, 600, 0)), r)
        assertTrue(SavedTimers.decode(null).isEmpty())
        assertTrue(SavedTimers.decode("").isEmpty())
    }
}
