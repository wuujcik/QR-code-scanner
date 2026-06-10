package com.wuujcik.qrcodescanner.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Camera preview that scans for QR codes.
 * [onQrCodeScanned] is invoked on the main thread, possibly repeatedly while a code is visible.
 * Handles the camera permission request itself.
 */
@Composable
expect fun QrScannerView(
    modifier: Modifier = Modifier,
    onQrCodeScanned: (String) -> Unit,
)
