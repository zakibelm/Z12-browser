package com.kododake.aabrowser

import android.app.Activity
import android.content.Context
import android.view.Display

/** Local launch facts only: an external display does not identify its host. */
internal object BrowserLaunchProbe {
    private const val PREFS = "browser_launch_probe_15"

    fun record(activity: Activity) {
        val displayId = activity.display?.displayId ?: return
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().apply {
            putLong("last_resume", System.currentTimeMillis())
            putInt("last_display", displayId)
            if (displayId != Display.DEFAULT_DISPLAY) {
                putLong("last_external_resume", System.currentTimeMillis())
                putInt("last_external_display", displayId)
            }
        }.apply()
    }

    fun preferences(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
