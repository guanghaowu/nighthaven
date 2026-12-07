package com.nighthaven.app.platform

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticIntensity(val label: String, val scale: Float) {
    GENTLE("轻柔", 0.72f),
    BALANCED("适中", 1.0f),
    DEEP("沉稳", 1.25f)
}

/**
 * Affective Haptics engine tuned specifically for Redmi K70E's X-axis linear motor.
 * Uses sustained, deeper amplitude envelopes (65..225) so it feels like a warm,
 * unmistakable breathing wave in the palm rather than a faint tickle—while staying
 * completely silent in a shared dorm room.
 */
class AffectiveHapticsEngine(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun hasAmplitudeControl(): Boolean = vibrator?.hasAmplitudeControl() == true

    private fun scaled(base: Int, intensity: HapticIntensity): Int =
        (base * intensity.scale).toInt().coerceIn(30, 255)

    /**
     * 4-second smooth inhale swell: continuous rising wave that clearly fills the palm.
     */
    fun playInhaleWave(intensity: HapticIntensity = HapticIntensity.BALANCED) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (v.hasAmplitudeControl()) {
                val timings = longArrayOf(0, 420, 60, 480, 50, 520, 40, 580, 35, 620, 30, 680, 25, 460)
                val amplitudes = intArrayOf(
                    0,
                    scaled(65, intensity), 0,
                    scaled(95, intensity), 0,
                    scaled(125, intensity), 0,
                    scaled(155, intensity), 0,
                    scaled(185, intensity), 0,
                    scaled(210, intensity), 0,
                    scaled(225, intensity)
                )
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                v.vibrate(VibrationEffect.createOneShot(320, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    /**
     * 6-second slow exhale release: warm peak tapering smoothly into quiet stillness.
     */
    fun playExhaleWave(intensity: HapticIntensity = HapticIntensity.BALANCED) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (v.hasAmplitudeControl()) {
                val timings = longArrayOf(0, 650, 70, 650, 90, 620, 120, 600, 160, 580, 220, 560, 280, 500)
                val amplitudes = intArrayOf(
                    0,
                    scaled(205, intensity), 0,
                    scaled(175, intensity), 0,
                    scaled(145, intensity), 0,
                    scaled(115, intensity), 0,
                    scaled(90, intensity), 0,
                    scaled(68, intensity), 0,
                    scaled(45, intensity)
                )
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                v.vibrate(VibrationEffect.createOneShot(220, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    /**
     * Clear, warm double-thump heartbeat ("lub-dub") for immediate palm grounding.
     */
    fun playWarmHeartbeat(intensity: HapticIntensity = HapticIntensity.BALANCED) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (v.hasAmplitudeControl()) {
                val timings = longArrayOf(0, 110, 120, 145)
                val amplitudes = intArrayOf(
                    0,
                    scaled(185, intensity),
                    0,
                    scaled(140, intensity)
                )
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                v.vibrate(VibrationEffect.createOneShot(110, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    fun cancel() {
        runCatching { vibrator?.cancel() }
    }
}
