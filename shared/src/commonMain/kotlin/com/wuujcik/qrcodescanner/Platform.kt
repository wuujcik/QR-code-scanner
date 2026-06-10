package com.wuujcik.qrcodescanner

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
