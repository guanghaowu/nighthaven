package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.FlameState

/**
 * Zero-penalty, non-shaming companion engine inspired by Finch & Gentler Streak.
 * Warmth fluctuates gently (floor = 25, ceiling = 100) so a slip NEVER triggers
 * punitive "streak reset to 0" shame spirals.
 */
object FlameCompanionEngine {

    private const val MIN_WARMTH = 25
    private const val MAX_WARMTH = 100

    fun onResistedUrge(state: FlameState, sessionKey: String): FlameState {
        val aligned = alignNightSession(state, sessionKey)
        return aligned.copy(
            warmth = (aligned.warmth + 6).coerceAtMost(MAX_WARMTH),
            totalResisted = aligned.totalResisted + 1,
            tonightResisted = aligned.tonightResisted + 1
        )
    }

    fun onProceededAnyway(state: FlameState, sessionKey: String): FlameState {
        val aligned = alignNightSession(state, sessionKey)
        // Gentle dip, never crashes to 0
        return aligned.copy(
            warmth = (aligned.warmth - 3).coerceAtLeast(MIN_WARMTH),
            tonightAttempts = aligned.tonightAttempts + 1
        )
    }

    fun onBreathingCompleted(state: FlameState, sessionKey: String): FlameState {
        val aligned = alignNightSession(state, sessionKey)
        return aligned.copy(
            warmth = (aligned.warmth + 5).coerceAtMost(MAX_WARMTH),
            totalBreathingSessions = aligned.totalBreathingSessions + 1
        )
    }

    /**
     * Anti-shame post-slip repair: coming back to name the trigger actually restores warmth!
     */
    fun onSlipRepaired(state: FlameState, sessionKey: String): FlameState {
        val aligned = alignNightSession(state, sessionKey)
        return aligned.copy(
            warmth = (aligned.warmth + 4).coerceAtMost(MAX_WARMTH),
            totalSlipsRepaired = aligned.totalSlipsRepaired + 1
        )
    }

    fun alignNightSession(state: FlameState, sessionKey: String): FlameState {
        return if (state.lastSessionDateKey == sessionKey) {
            state
        } else {
            state.copy(
                tonightAttempts = 0,
                tonightResisted = 0,
                lastSessionDateKey = sessionKey
            )
        }
    }

    fun compassionateGreeting(state: FlameState, isNight: Boolean, lastEmotion: EmotionTag?): String {
        return when {
            lastEmotion == EmotionTag.POST_SLIP_EMPTY ->
                "刚才被算法勾走了也没关系。火苗没有熄灭，先把那阵空虚放下，今晚早点歇息。"
            lastEmotion == EmotionTag.JOB_STRESS ->
                "求职和备考本来就很耗神，大脑想找廉价多巴胺麻痹太正常了。闭眼握着我呼吸一分钟吧。"
            lastEmotion == EmotionTag.LONELY ->
                "黑漆漆的宿舍里觉得孤单，是很正常的人类需求。不需要用擦边直播填满它，我陪你静静待会儿。"
            isNight && state.tonightResisted > 0 ->
                "今晚已经稳稳拉回自己 ${state.tonightResisted} 次了。明天的清醒和精力，是今晚送给自己的礼物。"
            isNight ->
                "夜深了，前额叶电量见底的时刻最容易滑进直播流。把手机握在掌心，慢下来。"
            else ->
                "白天专注你的求职与学习，夜晚的边界交给栖夜来守。"
        }
    }
}
