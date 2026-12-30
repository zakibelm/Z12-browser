package com.kododake.aabrowser

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.media.browse.MediaBrowser
import android.media.session.MediaController
import android.os.Handler
import android.os.Looper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DateFormat
import java.util.Date

internal object AutoProbe {
    fun show(activity: Activity) {
        val handler = Handler(Looper.getMainLooper())
        val dialog = MaterialAlertDialogBuilder(activity)
            .setTitle("Diagnostic Android Auto")
            .setMessage("Connexion au service audio…")
            .setPositiveButton(android.R.string.ok, null)
            .show()
        lateinit var browser: MediaBrowser
        fun report(status: String) {
            handler.removeCallbacksAndMessages(null)
            if (!dialog.isShowing || activity.isDestroyed) return
            val last = activity.getSharedPreferences("auto_probe", Context.MODE_PRIVATE)
                .getLong("last_root", 0)
            val contact = if (last == 0L) "aucun depuis la mise à jour 1.3.0"
                else DateFormat.getDateTimeInstance().format(Date(last))
            dialog.setMessage("z12 Browser ${BuildConfig.VERSION_NAME} • Android ${android.os.Build.VERSION.RELEASE}\n\n" +
                "Service audio local — $status\n\nDernier accès d’Android Auto au catalogue — $contact\n\n" +
                "Ce test local ne confirme pas la présence dans le lanceur. Charge un flux audio sur le téléphone avant la connexion.")
        }
        browser = MediaBrowser(activity, ComponentName(activity, RideBrowser::class.java),
            object : MediaBrowser.ConnectionCallback() {
                override fun onConnectionFailed() = report("connexion refusée")
                override fun onConnectionSuspended() = report("connexion interrompue")
                override fun onConnected() {
                    if (!dialog.isShowing) return
                    if (MediaController(activity, browser.sessionToken).playbackState == null) {
                        report("état de lecture absent")
                        return
                    }
                    browser.subscribe(browser.root, object : MediaBrowser.SubscriptionCallback() {
                        override fun onChildrenLoaded(id: String, items: MutableList<MediaBrowser.MediaItem>) {
                            report(if (items.isEmpty()) "OK, aucun flux chargé" else "OK, flux disponible")
                        }
                        override fun onError(id: String) = report("catalogue inaccessible")
                    })
                }
            }, null)
        dialog.setOnDismissListener {
            handler.removeCallbacksAndMessages(null)
            browser.disconnect()
        }
        handler.postDelayed({ report("délai dépassé") }, 5000)
        browser.connect()
    }
}
