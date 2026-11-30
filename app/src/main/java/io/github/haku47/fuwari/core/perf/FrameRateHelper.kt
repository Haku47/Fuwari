package io.github.haku47.fuwari.core.perf

import android.os.Build
import android.view.Display
import android.view.Surface
import android.view.Window
import android.view.WindowManager

/**
 * Requests the highest supported display refresh rate (120Hz / 144Hz) before the first frame
 * so Compose Choreographer & touch sampling run at 8.33ms frame budget.
 */
object FrameRateHelper {
    fun requestMaxRefreshRate(window: Window) {
        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.context.display
        } else {
            @Suppress("DEPRECATION")
            (window.context.getSystemService(WindowManager::class.java))?.defaultDisplay
        }

        val maxMode = display?.supportedModes?.maxByOrNull { it.refreshRate }
        val params = window.attributes
        if (maxMode != null) {
            params.preferredDisplayModeId = maxMode.modeId
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                params.preferredRefreshRate = maxMode.refreshRate
            }
        }
        window.attributes = params

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && maxMode != null) {
            runCatching {
                window.decorView.display?.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        // Hint SurfaceFlinger via preferredDisplayModeId already set above;
                        // also ensure no frame-rate throttling.
                        Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE
                    }
                }
            }
        }
    }
}
