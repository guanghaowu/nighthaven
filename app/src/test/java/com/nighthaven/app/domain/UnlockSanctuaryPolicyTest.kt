package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.UnlockSanctuaryPolicy
import com.nighthaven.app.domain.model.UnlockSanctuaryMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockSanctuaryPolicyTest {

    @Test
    fun allThreeModes_behaveAccuratelyAcrossDayAndNight() {
        assertFalse(UnlockSanctuaryPolicy.shouldLaunchOnUnlock(UnlockSanctuaryMode.OFF, true))
        assertFalse(UnlockSanctuaryPolicy.shouldLaunchOnUnlock(UnlockSanctuaryMode.OFF, false))

        assertTrue(UnlockSanctuaryPolicy.shouldLaunchOnUnlock(UnlockSanctuaryMode.NIGHT_ONLY, true))
        assertFalse(UnlockSanctuaryPolicy.shouldLaunchOnUnlock(UnlockSanctuaryMode.NIGHT_ONLY, false))

        assertTrue(UnlockSanctuaryPolicy.shouldLaunchOnUnlock(UnlockSanctuaryMode.ALWAYS_ON, true))
        assertTrue(UnlockSanctuaryPolicy.shouldLaunchOnUnlock(UnlockSanctuaryMode.ALWAYS_ON, false))
    }

    @Test
    fun homeRedirectPolicy_locksToSanctuaryWhenActiveOrScheduled() {
        assertTrue(UnlockSanctuaryPolicy.shouldRedirectHomeToSanctuary(true, UnlockSanctuaryMode.OFF, false))
        assertTrue(UnlockSanctuaryPolicy.shouldRedirectHomeToSanctuary(false, UnlockSanctuaryMode.ALWAYS_ON, false))
        assertTrue(UnlockSanctuaryPolicy.shouldRedirectHomeToSanctuary(false, UnlockSanctuaryMode.NIGHT_ONLY, true))
        assertFalse(UnlockSanctuaryPolicy.shouldRedirectHomeToSanctuary(false, UnlockSanctuaryMode.NIGHT_ONLY, false))
        assertFalse(UnlockSanctuaryPolicy.shouldRedirectHomeToSanctuary(false, UnlockSanctuaryMode.OFF, true))
    }
}
