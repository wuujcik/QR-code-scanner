package com.wuujcik.qrcodescanner.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

class AndroidExternalActions(private val context: Context) : ExternalActions {

    override fun openUrl(url: String) {
        startViewIntent(Uri.parse(url))
    }

    override fun openMaps(latitude: Double, longitude: Double) {
        val opened = startViewIntent(Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude"))
        if (!opened) {
            // no maps app installed — fall back to the browser
            startViewIntent(Uri.parse("https://maps.google.com/?q=$latitude,$longitude"))
        }
    }

    override fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("QR code", text))
    }

    private fun startViewIntent(uri: Uri): Boolean = try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    } catch (e: Exception) {
        Log.e("ExternalActions", "No activity found for $uri", e)
        false
    }
}
