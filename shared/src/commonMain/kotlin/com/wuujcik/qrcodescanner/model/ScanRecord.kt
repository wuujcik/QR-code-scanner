package com.wuujcik.qrcodescanner.model

data class ScanRecord(
    val id: Long,
    val content: QrContent,
    val createdAt: Long,
)
