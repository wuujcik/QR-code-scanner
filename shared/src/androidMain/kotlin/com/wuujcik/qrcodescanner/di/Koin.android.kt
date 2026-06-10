package com.wuujcik.qrcodescanner.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.wuujcik.qrcodescanner.db.QRDatabase
import com.wuujcik.qrcodescanner.platform.AndroidExternalActions
import com.wuujcik.qrcodescanner.platform.ExternalActions
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<SqlDriver> { AndroidSqliteDriver(QRDatabase.Schema, androidContext(), "qrscanner.db") }
    single<ExternalActions> { AndroidExternalActions(androidContext()) }
}
