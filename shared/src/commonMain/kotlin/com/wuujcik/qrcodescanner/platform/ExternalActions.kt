package com.wuujcik.qrcodescanner.platform

/**
 * Platform side-effects triggered from shared UI (intents on Android, UIApplication on iOS).
 */
interface ExternalActions {
    fun openUrl(url: String)
    fun openMaps(latitude: Double, longitude: Double)
    fun copyToClipboard(text: String)
}
