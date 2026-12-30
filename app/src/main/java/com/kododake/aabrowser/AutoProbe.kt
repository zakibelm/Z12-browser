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
            val prefs = activity.getSharedPreferences("auto_probe_14", Context.MODE_PRIVATE)
            fun time(key: String): String {
                val value = prefs.getLong(key, 0L)
                return if (value == 0L) "—" else DateFormat.getDateTimeInstance().format(Date(value))
            }
            dialog.setMessage("""
                z12 ${BuildConfig.VERSION_NAME} • Android ${android.os.Build.VERSION.RELEASE}

                Test local — $status

                Dernières demandes depuis la 1.4.0
                Android Auto • Connexion — ${time("auto")}
                Android Auto • Catalogue — ${time("catalog")}
                Autre client auto autorisé — ${time("other")}
                Client inconnu refusé — ${time("rejected")}

                Un tiret indique qu’aucune demande n’a été enregistrée. Un refus peut venir d’une autre application. Vérifie ces dates après connexion à la voiture.
            """.trimIndent())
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
                            report(when (items.firstOrNull()?.mediaId) {
                                "current" -> "OK, lecture chargée"
                                "test" -> "OK, test audio disponible"
                                else -> "catalogue incomplet"
                            })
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
