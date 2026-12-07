package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.NightWindow

/**
 * Pure domain policy for determining whether a given time falls inside
 * the user's high-risk night window (supports cross-midnight spans like 22:30 - 02:30).
 */
object NightWindowPolicy {

    fun isInsideNightWindow(hour: Int, minute: Int, window: NightWindow): Boolean {
        val nowMinutes = hour * 60 + minute
        val startMinutes = window.startHour * 60 + window.startMinute
        val endMinutes = window.endHour * 60 + window.endMinute

        return if (startMinutes == endMinutes) {
            true // 24-hour protection
        } else if (startMinutes < endMinutes) {
            nowMinutes in startMinutes until endMinutes
        } else {
            // Crosses midnight, e.g. 22:30 -> 02:30
            nowMinutes >= startMinutes || nowMinutes < endMinutes
        }
    }

    /**
     * Logical "night session key" so attempts at 23:40 and 00:30 count toward the SAME night
     * rather than resetting at midnight.
     */
    fun nightSessionDateKey(year: Int, month: Int, day: Int, hour: Int): String {
        val effectiveDay = if (hour < 6) {
            // Treat 00:00 - 05:59 as continuation of previous evening
            "$year-$month-$day-late"
        } else {
            "$year-$month-$day"
        }
        return effectiveDay
    }
}
