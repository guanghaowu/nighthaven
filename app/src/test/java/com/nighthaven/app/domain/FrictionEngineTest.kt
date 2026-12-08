package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.FrictionEngine
import com.nighthaven.app.domain.model.FrictionTier
import com.nighthaven.app.domain.model.UsageIntention
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FrictionEngineTest {

    @Test
    fun daytime_returnsGentle8SecondPause() {
        val challenge = FrictionEngine.buildChallenge(
            isNightWindow = false,
            tonightAttemptsSoFar = 5,
            appName = "哔哩哔哩"
        )
        assertEquals(FrictionTier.DAYTIME_GENTLE, challenge.tier)
        assertEquals(8, challenge.waitSeconds)
    }

    @Test
    fun nightWindow_escalatesAcrossThreeTiers() {
        val t1 = FrictionEngine.buildChallenge(true, 0, "哔哩哔哩", Random(42))
        val t2 = FrictionEngine.buildChallenge(true, 1, "哔哩哔哩", Random(42))
        val t3 = FrictionEngine.buildChallenge(true, 2, "哔哩哔哩", Random(42))

        assertEquals(FrictionTier.NIGHT_TIER_1_BREATH, t1.tier)
        assertEquals(15, t1.waitSeconds)

        assertEquals(FrictionTier.NIGHT_TIER_2_MATH, t2.tier)
        assertEquals(20, t2.waitSeconds)
        assertEquals(2, t2.mathQuestions.size)

        assertEquals(FrictionTier.NIGHT_TIER_3_SOBER_TYPING, t3.tier)
        assertEquals(45, t3.waitSeconds)
        assertTrue(t3.requiredPhrase.length >= 16)
    }

    @Test
    fun mathAndSoberPhraseValidators_enforceAccuracy() {
        val qs = FrictionEngine.generateMathQuestions(2, Random(7))
        assertTrue(FrictionEngine.isMathSolved(qs, qs.map { it.answer.toString() }))
        assertFalse(FrictionEngine.isMathSolved(qs, listOf("9999", "0")))

        val phrase = "此刻我清醒选择放行，看完即刻放下手机去睡觉"
        assertTrue(FrictionEngine.isSoberPhraseMatched(phrase, "此刻我清醒选择放行 看完即刻放下手机去睡觉"))
        assertFalse(FrictionEngine.isSoberPhraseMatched(phrase, "随便打几个字"))
    }

    @Test
    fun intentGatedGrace_grantsLongerStudyAndGuardsNightSelfDeception() {
        assertEquals(3, FrictionEngine.computeGraceMinutes(UsageIntention.MINDLESS, false))
        assertEquals(10, FrictionEngine.computeGraceMinutes(UsageIntention.QUICK_BREAK, false))
        assertEquals(45, FrictionEngine.computeGraceMinutes(UsageIntention.STUDY_45, false))
        assertEquals(60, FrictionEngine.computeGraceMinutes(UsageIntention.STUDY_60, false))

        assertEquals(5, FrictionEngine.computeGraceMinutes(UsageIntention.QUICK_BREAK, true))
        assertEquals(30, FrictionEngine.computeGraceMinutes(UsageIntention.STUDY_45, true))

        assertTrue(FrictionEngine.isStudyGoalValid(UsageIntention.STUDY_45, false, ""))
        assertFalse(FrictionEngine.isStudyGoalValid(UsageIntention.STUDY_45, true, "学习"))
        assertTrue(FrictionEngine.isStudyGoalValid(UsageIntention.STUDY_45, true, "计网第三章"))
    }
}
