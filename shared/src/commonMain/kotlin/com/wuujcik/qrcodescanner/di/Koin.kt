package com.wuujcik.qrcodescanner.di

import com.wuujcik.qrcodescanner.data.ScanRepository
import com.wuujcik.qrcodescanner.db.QRDatabase
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/** SqlDriver and ExternalActions implementations. */
expect val platformModule: Module

val sharedModule = module {
    single { QRDatabase(get()) }
    single { ScanRepository(get()) }
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(sharedModule, platformModule)
    }
}
