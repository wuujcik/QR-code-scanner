import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqlDelight)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // SQLDelight's native driver links against the system sqlite3
            linkerOpts("-lsqlite3")
        }
    }

    androidLibrary {
       namespace = "com.wuujcik.qrcodescanner.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()

       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
    }

    sourceSets {
        commonMain.dependencies {
            // Compose UI
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.core)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            // Dependency injection — api so the app modules can call initKoin
            api(libs.koin.core)
            implementation(libs.koin.compose)

            // Navigation
            implementation(libs.voyager.navigator)
            implementation(libs.voyager.tab.navigator)
            implementation(libs.voyager.transitions)

            // Persistence (scan history)
            implementation(libs.sql.delight.extensions)
            implementation(libs.sql.delight.primitive.adapters)
        }

        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)

            // Koin for Android (startKoin / Android context) — api so androidApp can pass androidContext
            api(libs.koin.android)
            implementation(libs.koin.androidx.compose)

            // SQLDelight driver
            implementation(libs.sql.delight.driver.android)

            // CameraX — actual impl for the expect/actual camera
            implementation(libs.androidx.camera.view)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.google.guava)

            // QR decoding + runtime permission handling
            implementation(libs.journeyapps.zxing)
            implementation(libs.google.accompanist.permissions)
        }

        iosMain.dependencies {
            // SQLDelight driver
            implementation(libs.sql.delight.driver.native)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

sqldelight {
    databases {
        create("QRDatabase") {
            packageName.set("com.wuujcik.qrcodescanner.db")
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
