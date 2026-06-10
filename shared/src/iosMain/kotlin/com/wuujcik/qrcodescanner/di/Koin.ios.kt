package com.wuujcik.qrcodescanner.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.wuujcik.qrcodescanner.db.QRDatabase
import com.wuujcik.qrcodescanner.platform.ExternalActions
import com.wuujcik.qrcodescanner.platform.IosExternalActions
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<SqlDriver> { NativeSqliteDriver(QRDatabase.Schema, "qrscanner.db") }
    single<ExternalActions> { IosExternalActions() }
}
