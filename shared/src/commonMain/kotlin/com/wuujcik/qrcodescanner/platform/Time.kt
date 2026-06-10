package com.wuujcik.qrcodescanner.platform

expect fun currentTimeMillis(): Long

expect fun formatTimestamp(epochMillis: Long): String
