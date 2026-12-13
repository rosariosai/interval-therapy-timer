package com.intervaltherapy.timer.data

/** Turns a minutes target into a whole number of cycles (pure, unit-tested). */
object Duration {
    const val MINUTES_MIN = 1
    const val MINUTES_MAX = 180

    /**
     * The whole number of cycles whose total time is nearest to [minutes] (it can be a little over or under);
     * at least 1, at most [Limits.CYCLES_MAX]. A tie rounds up.
     */
    fun cyclesFor(minutes: Int, exerciseSec: Int, pauseSec: Int, restAfterLast: Boolean): Int {
        val budget = minutes * 60 + if (restAfterLast) 0 else pauseSec
        val cycle = exerciseSec + pauseSec
        return ((2 * budget + cycle) / (2 * cycle)).coerceIn(Limits.CYCLES_MIN, Limits.CYCLES_MAX)
    }
}
