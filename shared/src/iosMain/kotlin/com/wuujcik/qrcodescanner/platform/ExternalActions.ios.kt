package com.wuujcik.qrcodescanner.platform

import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard

class IosExternalActions : ExternalActions {

    override fun openUrl(url: String) {
        val nsUrl = NSURL.URLWithString(url) ?: return
        UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    override fun openMaps(latitude: Double, longitude: Double) {
        openUrl("https://maps.apple.com/?ll=$latitude,$longitude&q=$latitude,$longitude")
    }

    override fun copyToClipboard(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }
}
