package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.FrictionChallenge
import com.nighthaven.app.domain.model.FrictionTier
import com.nighthaven.app.domain.model.MathQuestion
import com.nighthaven.app.domain.model.UsageIntention
import kotlin.random.Random

/**
 * Adaptive 3-tier behavioral economics friction engine.
 * - Daytime: gentle mindful pause (8s) so legitimate study/lookup is not obstructed.
 * - Night attempt #1: 15s haptic breath buffer.
 * - Night attempt #2: 20s cooldown + 2 mental arithmetic questions (forces prefrontal activation).
 * - Night attempt #3+: 45s cooldown + 20-char sober commitment typing (high cognitive friction).
 */
object FrictionEngine {

    private val SOBER_PHRASES = listOf(
        "此刻我清醒选择放行，看完即刻放下手机去睡觉",
        "我知道这是算法钩子，我只停留五分钟不沉溺",
        "比起短暂刺激，我更珍惜明天的精力与求职状态"
    )

    fun buildChallenge(
        isNightWindow: Boolean,
        tonightAttemptsSoFar: Int,
        appName: String,
        random: Random = Random.Default
    ): FrictionChallenge {
        if (!isNightWindow) {
            return FrictionChallenge(
                tier = FrictionTier.DAYTIME_GENTLE,
                waitSeconds = 8,
                headline = "先停 8 秒，确认打开「$appName」的目的",
                subline = "白天轻提醒：如果是查资料或放松一下，8 秒后即可正常进入。",
                graceMinutesIfProceed = 15
            )
        }

        val attemptNumber = tonightAttemptsSoFar + 1
        return when {
            attemptNumber <= 1 -> FrictionChallenge(
                tier = FrictionTier.NIGHT_TIER_1_BREATH,
                waitSeconds = 15,
                headline = "深夜第 1 道护栏 · 先把手机握在掌心",
                subline = "跟着 15 秒极轻触觉呼吸停一停。你是真的有事要查，还是现在有点累或孤单？",
                graceMinutesIfProceed = 8
            )

            attemptNumber == 2 -> FrictionChallenge(
                tier = FrictionTier.NIGHT_TIER_2_MATH,
                waitSeconds = 20,
                mathQuestions = generateMathQuestions(2, random),
                headline = "深夜第 2 道护栏 · 唤醒前额叶",
                subline = "今晚已第 2 次试图滑入「$appName」。完成 2 道心算题 + 20 秒冷却后才可放行。",
                graceMinutesIfProceed = 5
            )

            else -> {
                val phrase = SOBER_PHRASES[random.nextInt(SOBER_PHRASES.size)]
                FrictionChallenge(
                    tier = FrictionTier.NIGHT_TIER_3_SOBER_TYPING,
                    waitSeconds = 45,
                    requiredPhrase = phrase,
                    headline = "深夜第 $attemptNumber 次尝试 · 强阻力清醒锁",
                    subline = "此刻最容易被擦边直播吸走 1 小时。若仍坚持进入，请等待 45 秒并完整手打清醒确认语。",
                    graceMinutesIfProceed = 3
                )
            }
        }
    }

    fun generateMathQuestions(count: Int, random: Random = Random.Default): List<MathQuestion> {
        return List(count) {
            val a = random.nextInt(13, 39)
            val b = random.nextInt(7, 29)
            if (random.nextBoolean()) {
                MathQuestion("$a + $b = ?", a + b)
            } else {
                val big = maxOf(a, b) + 10
                val small = minOf(a, b)
                MathQuestion("$big - $small = ?", big - small)
            }
        }
    }

    fun isMathSolved(questions: List<MathQuestion>, userInputs: List<String>): Boolean {
        if (questions.size != userInputs.size) return false
        return questions.indices.all { idx ->
            userInputs[idx].trim().toIntOrNull() == questions[idx].answer
        }
    }

    fun isSoberPhraseMatched(required: String, input: String): Boolean {
        val normalize: (String) -> String = { s ->
            s.trim()
                .replace("，", "")
                .replace(",", "")
                .replace(" ", "")
        }
        val normReq = normalize(required)
        return normReq.isNotEmpty() && normalize(input) == normReq
    }

    /**
     * Intent-Gated Dynamic Grace:
     * - Mindless drift -> 3 min
     * - Quick break -> 10 min (day) / 5 min (night)
     * - Explicit study -> 45 or 60 min (day) / 30 min (night, requires >=3-char topic)
     */
    fun computeGraceMinutes(intention: UsageIntention, isNightWindow: Boolean): Int {
        return when (intention) {
            UsageIntention.MINDLESS -> 3
            UsageIntention.QUICK_BREAK -> if (isNightWindow) 5 else 10
            UsageIntention.STUDY_45 -> if (isNightWindow) 30 else 45
            UsageIntention.STUDY_60 -> if (isNightWindow) 30 else 60
        }
    }

    fun requiresStudyTopic(intention: UsageIntention, isNightWindow: Boolean): Boolean {
        return isNightWindow && (intention == UsageIntention.STUDY_45 || intention == UsageIntention.STUDY_60)
    }

    fun isStudyGoalValid(intention: UsageIntention, isNightWindow: Boolean, topicInput: String): Boolean {
        if (!requiresStudyTopic(intention, isNightWindow)) return true
        return topicInput.trim().length >= 3
    }
}
