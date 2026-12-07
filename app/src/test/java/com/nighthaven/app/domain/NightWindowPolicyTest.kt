package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.NightWindowPolicy
import com.nighthaven.app.domain.model.NightWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NightWindowPolicyTest {

    @Test
    fun crossMidnightWindow_handlesEveningAndEarlyMorningCorrectly() {
        val window = NightWindow(startHour = 22, startMinute = 30, endHour = 2, endMinute = 30)

        assertFalse(NightWindowPolicy.isInsideNightWindow(22, 29, window))
        assertTrue(NightWindowPolicy.isInsideNightWindow(22, 30, window))
        assertTrue(NightWindowPolicy.isInsideNightWindow(23, 59, window))
        assertTrue(NightWindowPolicy.isInsideNightWindow(0, 0, window))
        assertTrue(NightWindowPolicy.isInsideNightWindow(2, 29, window))
        assertFalse(NightWindowPolicy.isInsideNightWindow(2, 30, window))
        assertFalse(NightWindowPolicy.isInsideNightWindow(14, 0, window))
    }

    @Test
    fun sameDayWindow_worksForDaytimeRange() {
        val window = NightWindow(startHour = 12, startMinute = 0, endHour = 14, endMinute = 0)
        assertTrue(NightWindowPolicy.isInsideNightWindow(13, 15, window))
        assertFalse(NightWindowPolicy.isInsideNightWindow(14, 0, window))
    }

    @Test
    fun nightSessionDateKey_marksEarlyMorningAsLateSession() {
        assertEquals("2026-12-7", NightWindowPolicy.nightSessionDateKey(2026, 12, 7, 23))
        assertEquals("2026-12-8-late", NightWindowPolicy.nightSessionDateKey(2026, 12, 8, 1))
    }
}
