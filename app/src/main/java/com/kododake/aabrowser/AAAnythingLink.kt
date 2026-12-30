package com.kododake.aabrowser

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder

internal object AAAnythingLink {
    // SHA-256 du certificat de signature de l’APK officiel AAAnything-1.0.3.apk.
    private val certificate = "c030d01d59536f21e060176a6494cba353c5c48ff82a6629ccfba9b2a91520b1"
        .chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private const val pkg = AppConstants.AA_ANYTHING_PACKAGE_NAME

    private fun verified(pm: PackageManager) =
        pm.hasSigningCertificate(pkg, certificate, PackageManager.CERT_INPUT_SHA256)

    fun show(activity: Activity) {
        val pm = activity.packageManager
        val info = try {
            pm.getPackageInfo(pkg, 0)
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
        val status = when {
            Build.VERSION.SDK_INT < 35 -> R.string.aa_link_unsupported
            info == null -> R.string.aa_link_missing
            !verified(pm) -> R.string.aa_link_unknown
            info.longVersionCode < 4 -> R.string.aa_link_outdated
            pm.getLaunchIntentForPackage(pkg) == null -> R.string.aa_link_disabled
            else -> R.string.aa_link_ready
        }
        val dialog = MaterialAlertDialogBuilder(activity)
            .setTitle("AA Anything")
            .setMessage(activity.getString(status, info?.versionName.orEmpty()) +
                "\n\n" + activity.getString(R.string.aa_link_notice))
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton("GitHub • 1.0.3") { _, _ ->
                launch(activity) {
                    Intent(Intent.ACTION_VIEW, Uri.parse(AppConstants.AA_ANYTHING_RELEASE_URL))
                }
            }
        if (status == R.string.aa_link_ready) {
            dialog.setPositiveButton(R.string.aa_link_open) { _, _ ->
                launch(activity) {
                    check(verified(pm) && pm.getPackageInfo(pkg, 0).longVersionCode >= 4)
                    checkNotNull(pm.getLaunchIntentForPackage(pkg)).setPackage(pkg)
                }
            }
        }
        dialog.show()
    }

    private fun launch(activity: Activity, intent: () -> Intent) {
        try {
            activity.startActivity(intent())
        } catch (_: Exception) {
            Toast.makeText(activity, R.string.error_generic_message, Toast.LENGTH_SHORT).show()
        }
    }
}
