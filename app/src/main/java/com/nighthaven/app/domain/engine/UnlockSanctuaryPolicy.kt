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
}
