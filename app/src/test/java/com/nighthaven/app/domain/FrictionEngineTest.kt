package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.FrictionEngine
import com.nighthaven.app.domain.model.FrictionTier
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
}
