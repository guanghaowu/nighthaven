package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.FlameCompanionEngine
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.FlameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlameCompanionEngineTest {

    @Test
    fun zeroPenaltyGuarantee_slipNeverResetsWarmthToZero() {
        var flame = FlameState(warmth = 30)
        repeat(10) {
            flame = FlameCompanionEngine.onProceededAnyway(flame, "2026-12-7")
        }
        assertEquals(25, flame.warmth)
        assertEquals(10, flame.tonightAttempts)
    }

    @Test
    fun slipRepairAndResistance_restoreWarmthAndTrackStats() {
        val initial = FlameState(warmth = 50, lastSessionDateKey = "2026-12-7")
        val afterResist = FlameCompanionEngine.onResistedUrge(initial, "2026-12-7")
        assertEquals(56, afterResist.warmth)
        assertEquals(1, afterResist.tonightResisted)

        val afterRepair = FlameCompanionEngine.onSlipRepaired(afterResist, "2026-12-7")
        assertEquals(60, afterRepair.warmth)
        assertEquals(1, afterRepair.totalSlipsRepaired)

        val greeting = FlameCompanionEngine.compassionateGreeting(
            afterRepair,
            isNight = true,
            lastEmotion = EmotionTag.POST_SLIP_EMPTY
        )
        assertTrue(greeting.contains("火苗没有熄灭"))
    }
}
