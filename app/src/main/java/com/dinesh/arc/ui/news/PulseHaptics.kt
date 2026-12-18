package com.dinesh.arc.ui.news

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

object PulseHaptics {

    fun init(@Suppress("UNUSED_PARAMETER") context: Context) {
        // No-op: View/Compose haptics are pre-wired through SurfaceFlinger with zero Binder lookup.
    }

    /**
     * Triggers an immediate, zero-latency haptic tick aligned with the touch/UI frame.
     */
    fun tick(
        @Suppress("UNUSED_PARAMETER") context: Context? = null,
        hapticFeedback: HapticFeedback? = null,
        view: View? = null
    ) {
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            return
        }
        try {
            hapticFeedback?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } catch (_: Throwable) {
        }
    }
}
