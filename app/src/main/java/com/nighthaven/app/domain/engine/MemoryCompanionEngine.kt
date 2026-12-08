package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.NightEvent
import com.nighthaven.app.domain.model.NightHavenState
import java.time.Instant
import java.time.ZoneId

data class WeeklyBehaviorInsight(
    val resistedLast7Days: Int,
    val proceededLast7Days: Int,
    val breathingLast7Days: Int,
    val worriesReleasedLast7Days: Int,
    val topTriggerEmotion: EmotionTag?,
    val peakRiskHour: Int?,
    val successRatePercent: Int
)

/**
 * Memory-Aware Companion & Local Behavioral Attribution Engine (v2.0).
 * Replaces static scripts with real, zero-cost memory of the user's actual 7-day patterns.
 */
object MemoryCompanionEngine {

    private const val SEVEN_DAYS_MS = 7L * 24L * 60L * 60L * 1000L

    fun computeWeeklyInsight(
        events: List<NightEvent>,
        nowMs: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WeeklyBehaviorInsight {
        val cutoff = nowMs - SEVEN_DAYS_MS
        val recent = events.filter { it.timestampMs >= cutoff }

        val resisted = recent.count { it.type == "RESISTED" }
        val proceeded = recent.count { it.type == "PROCEEDED" }
        val breathing = recent.count { it.type == "BREATHING_DONE" }
        val worries = recent.count { it.type == "WORRY_RELEASED" }

        val topEmotion = recent
            .mapNotNull { ev -> EmotionTag.entries.firstOrNull { it.name == ev.emotion } }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        val riskEvents = recent.filter { it.type == "RESISTED" || it.type == "PROCEEDED" }
        val peakHour = riskEvents
            .map { ev -> Instant.ofEpochMilli(ev.timestampMs).atZone(zoneId).hour }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        val totalDecisions = resisted + proceeded
        val rate = if (totalDecisions == 0) 100 else ((resisted * 100) / totalDecisions)

        return WeeklyBehaviorInsight(
            resistedLast7Days = resisted,
            proceededLast7Days = proceeded,
            breathingLast7Days = breathing,
            worriesReleasedLast7Days = worries,
            topTriggerEmotion = topEmotion,
            peakRiskHour = peakHour,
            successRatePercent = rate
        )
    }

    /**
     * Generates a memory-grounded greeting referencing real recent wins, dominant trigger emotion,
     * or peak vulnerability hour so companionship never goes stale.
     */
    fun memoryAwareGreeting(
        state: NightHavenState,
        insight: WeeklyBehaviorInsight,
        isNight: Boolean
    ): String {
        if (state.lastEmotion == EmotionTag.POST_SLIP_EMPTY) {
            return "刚才被算法勾走了也没关系。火苗没有熄灭，先把那阵空虚放下，今晚早点歇息。"
        }
        if (insight.resistedLast7Days >= 3 && insight.topTriggerEmotion != null) {
            val hourHint = insight.peakRiskHour?.let { "（高危时段在 %02d:00 左右）".format(it) } ?: ""
            return "我记得这 7 天你已经稳稳拉回自己 ${insight.resistedLast7Days} 次了$hourHint。最近最常勾起冲动的是「${insight.topTriggerEmotion.label}」——你已经很努力了，今晚别再硬扛。"
        }
        if (insight.worriesReleasedLast7Days > 0 && isNight) {
            return "这周你已经把 ${insight.worriesReleasedLast7Days} 件烦心事交给我烧成火星了。今晚如果心里还压着事，也丢给我吧。"
        }
        if (insight.resistedLast7Days > 0) {
            return "过去 7 天你已经守住了 ${insight.resistedLast7Days} 次冲动（守住率 ${insight.successRatePercent}%）。每一次停下来，都是在把精力抢回自己手里。"
        }
        return FlameCompanionEngine.compassionateGreeting(state.flame, isNight, state.lastEmotion)
    }
}
