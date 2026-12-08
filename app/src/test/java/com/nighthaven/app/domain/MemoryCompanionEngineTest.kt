package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.MemoryCompanionEngine
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.NightEvent
import com.nighthaven.app.domain.model.NightHavenState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneOffset

class MemoryCompanionEngineTest {

    @Test
    fun weeklyInsight_computesAttributionSuccessRateAndPeakHour() {
        val zone = ZoneOffset.UTC
        val nowMs = LocalDateTime.of(2026, 12, 8, 12, 0).toInstant(zone).toEpochMilli()
        val at23 = LocalDateTime.of(2026, 12, 7, 23, 30).toInstant(zone).toEpochMilli()
        val oldMs = LocalDateTime.of(2026, 11, 20, 23, 30).toInstant(zone).toEpochMilli()

        val events = listOf(
            NightEvent(at23, "RESISTED", "tv.danmaku.bili", EmotionTag.JOB_STRESS.name),
            NightEvent(at23 + 1000, "RESISTED", "tv.danmaku.bili", EmotionTag.JOB_STRESS.name),
            NightEvent(at23 + 2000, "RESISTED", "tv.danmaku.bili", EmotionTag.LONELY.name),
            NightEvent(at23 + 3000, "PROCEEDED", "tv.danmaku.bili", EmotionTag.JOB_STRESS.name),
            NightEvent(at23 + 4000, "WORRY_RELEASED", "", EmotionTag.JOB_STRESS.name, "简历石沉大海"),
            NightEvent(oldMs, "PROCEEDED", "tv.danmaku.bili", EmotionTag.BORED_DRIFT.name)
        )

        val insight = MemoryCompanionEngine.computeWeeklyInsight(events, nowMs, zone)
        assertEquals(3, insight.resistedLast7Days)
        assertEquals(1, insight.proceededLast7Days)
        assertEquals(1, insight.worriesReleasedLast7Days)
        assertEquals(75, insight.successRatePercent)
        assertEquals(EmotionTag.JOB_STRESS, insight.topTriggerEmotion)
        assertEquals(23, insight.peakRiskHour)

        val greeting = MemoryCompanionEngine.memoryAwareGreeting(NightHavenState(), insight, isNight = true)
        assertTrue(greeting.contains("3 次"))
        assertTrue(greeting.contains("求职/备考压力大"))
    }
}
