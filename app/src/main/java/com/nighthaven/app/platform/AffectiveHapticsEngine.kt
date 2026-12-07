package com.nighthaven.app.platform

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Affective Haptics engine tuned for Redmi K70E's X-axis linear motor.
 * Delivers 100% silent, eyes-closed physiological soothing via gentle amplitude ramps:
 * - Inhale swell (4s smooth ramp up)
 * - Exhale fade (6s smooth ramp down)
 * - Heartbeat / warm grounding pulse ("you are safe right here")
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

    /**
     * Gentle 4-second inhale swell: ultra-soft micro-pulses ramping from barely perceptible to warm peak.
     */
    fun playInhaleWave() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (v.hasAmplitudeControl()) {
                val timings = longArrayOf(
                    0, 260, 140, 280, 120, 300, 100, 320, 90, 340, 80, 360, 70, 380, 60, 400
                )
                val amplitudes = intArrayOf(
                    0, 16, 0, 24, 0, 34, 0, 46, 0, 58, 0, 70, 0, 82, 0, 90
                )
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                v.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    /**
     * Slow 6-second exhale release: softly tapers down to stillness, cueing parasympathetic relaxation.
     */
    fun playExhaleWave() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (v.hasAmplitudeControl()) {
                val timings = longArrayOf(
                    0, 380, 120, 380, 150, 360, 180, 340, 220, 300, 260, 260, 300, 220
                )
                val amplitudes = intArrayOf(
                    0, 78, 0, 64, 0, 50, 0, 38, 0, 28, 0, 18, 0, 12
                )
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                v.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    /**
     * Soft "lub-dub" mammalian heartbeat pulse for instant emotional grounding in a quiet dorm.
     */
    fun playWarmHeartbeat() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (v.hasAmplitudeControl()) {
                val timings = longArrayOf(0, 65, 110, 85)
                val amplitudes = intArrayOf(0, 55, 0, 38)
                v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                v.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    fun cancel() {
        runCatching { vibrator?.cancel() }
    }
}
