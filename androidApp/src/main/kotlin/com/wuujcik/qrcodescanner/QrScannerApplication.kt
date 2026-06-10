package com.wuujcik.qrcodescanner

import android.app.Application
import com.wuujcik.qrcodescanner.di.initKoin
import org.koin.android.ext.koin.androidContext

class QrScannerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@QrScannerApplication)
        }
    }
}
