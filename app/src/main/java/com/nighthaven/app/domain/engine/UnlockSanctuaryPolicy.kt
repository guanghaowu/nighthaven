package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.UnlockSanctuaryMode

/**
 * Pure domain policy deciding whether unlocking the phone should open
 * the Minimalist Sanctuary automatically while keeping Xiaomi's native
 * Home Launcher (preserving Full-Screen Gestures 100%).
 */
object UnlockSanctuaryPolicy {

    fun shouldLaunchOnUnlock(mode: UnlockSanctuaryMode, isNightWindow: Boolean): Boolean {
        return when (mode) {
            UnlockSanctuaryMode.OFF -> false
            UnlockSanctuaryMode.NIGHT_ONLY -> isNightWindow
            UnlockSanctuaryMode.ALWAYS_ON -> true
        }
    }

    /**
     * When Ultra-Minimalist Sanctuary Lock is active (or Unlock Mode is ALWAYS_ON / NIGHT_ONLY in window),
     * swiping Home to Xiaomi's com.miui.home redirects right back into NightHaven's minimalist desk,
     * mimicking HyperOS Ultra Battery Saver while keeping Full-Screen Gestures 100% intact!
     */
    fun shouldRedirectHomeToSanctuary(
        sanctuaryLockActive: Boolean,
        mode: UnlockSanctuaryMode,
        isNightWindow: Boolean
    ): Boolean {
        if (sanctuaryLockActive) return true
        return when (mode) {
            UnlockSanctuaryMode.ALWAYS_ON -> true
            UnlockSanctuaryMode.NIGHT_ONLY -> isNightWindow
            UnlockSanctuaryMode.OFF -> false
        }
    }
}
