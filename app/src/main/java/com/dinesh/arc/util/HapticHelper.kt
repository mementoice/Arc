package com.dinesh.arc.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

enum class HapticType {
    LIGHT_TICK,
    TAP,
    ACTION,
    HEAVY
}

object HapticHelper {
    @Volatile
    var currentIntensity: Float = 0.33f

    @Volatile
    private var cachedVibrator: Vibrator? = null

    private fun getVibrator(context: Context): Vibrator? {
        val existing = cachedVibrator
        if (existing != null) return existing

        val vibrator = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
        cachedVibrator = vibrator
        return vibrator
    }

    fun updateIntensity(intensity: Float) {
        currentIntensity = intensity
    }

    /**
     * Primary haptic trigger for buttons, tabs, toggles, and interactions.
     * Automatically respects the user's selected haptics level in settings (Level 1 default).
     * Dispatched instantaneously with zero delay.
     */
    fun trigger(
        context: Context? = null,
        composeHaptic: HapticFeedback? = null,
        type: HapticType = HapticType.TAP
    ) {
        performHaptic(
            context = context,
            intensity = currentIntensity,
            type = type,
            composeHaptic = composeHaptic
        )
    }

    fun performHaptic(
        context: Context?,
        intensity: Float = currentIntensity,
        type: HapticType = HapticType.TAP,
        composeHaptic: HapticFeedback? = null
    ) {
        // Level 0 • Off: Completely silent / zero vibration
        if (intensity <= 0.05f) return

        if (context != null) {
            try {
                val vibrator = getVibrator(context)

                if (vibrator != null && vibrator.hasVibrator()) {
                    // 4 Subtle Levels:
                    // Level 0 (0.0): Off (handled above)
                    // Level 1 (~0.33): Subtle micro-tick (API predefined TICK, or 6ms / amp 25)
                    // Level 2 (~0.66): Soft click (API predefined CLICK, or 10ms / amp 50)
                    // Level 3 (1.0): Crisp pulse (API predefined CLICK/HEAVY_CLICK, or 14ms / amp 75 - strictly avoiding harsh max 255)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val effect = when {
                            intensity <= 0.45f -> {
                                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                            }
                            intensity <= 0.80f -> {
                                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                            }
                            else -> {
                                if (type == HapticType.HEAVY || type == HapticType.ACTION) {
                                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                                } else {
                                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                                }
                            }
                        }
                        vibrator.vibrate(effect)
                        return
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val duration = when {
                            intensity <= 0.45f -> 6L
                            intensity <= 0.80f -> 10L
                            else -> 14L
                        }
                        val amplitude = when {
                            intensity <= 0.45f -> 25
                            intensity <= 0.80f -> 50
                            else -> 75 // Gentle and crisp, never 255 harsh buzzer
                        }
                        val effect = if (vibrator.hasAmplitudeControl()) {
                            VibrationEffect.createOneShot(duration, amplitude)
                        } else {
                            VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
                        }
                        vibrator.vibrate(effect)
                        return
                    } else {
                        @Suppress("DEPRECATION")
                        val duration = when {
                            intensity <= 0.45f -> 6L
                            intensity <= 0.80f -> 10L
                            else -> 14L
                        }
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(duration)
                        return
                    }
                }
            } catch (_: Exception) {
                // Fallback to Compose haptic
            }
        }

        // Fallback Compose Haptic: Always use subtle TextHandleMove (never harsh LongPress)
        composeHaptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
}
