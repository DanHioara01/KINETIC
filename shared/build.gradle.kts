plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    // NOTE: no CocoaPods plugin here on purpose — it refuses to even
    // configure on Windows. The Mac flow uses linkReleaseFramework* +
    // xcodebuild -create-xcframework manually (see iosApp/README.md).
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    // iOS targets are configured here but can only be COMPILED on macOS
    // with Xcode. On Windows/Linux, Gradle configures them without building
    // Apple binaries. See iosApp/README.md.
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    // Host target for running shared unit tests on this machine.
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            // Room KMP (F2): entities + DAOs compile to Android/iOS/JVM
            implementation(libs.room.runtime)
            implementation(libs.androidx.sqlite.bundled)
            // Ktor (F3.1): shared HTTP client; engines are per-platform below
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            // Compose Multiplatform UI (F4): shared screens
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            // Firebase Auth (F3.1): ID tokens for the shared Ktor client.
            // (BOM platform() doesn't propagate into KMP source sets, so the
            // version is pinned to match the app's BOM-resolved 24.1.0.)
            implementation(libs.firebase.auth.ktx)
            implementation(libs.kotlinx.coroutines.play.services)
            // Fused Location (F3.2)
            implementation(libs.play.services.location)
            // RevenueCat billing (F3.4, same version as the app module)
            implementation(libs.revenuecat.purchases)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}

dependencies {
    // Room compiler runs on each PLATFORM compilation (jvm/android/ios),
    // generating the _Impl + Ctor actuals there. It must NOT run on common
    // metadata (it would emit a duplicate Ctor actual in the same module).
    // (String notation: KSP per-target configurations have no type-safe accessors.)
    add("kspJvm", libs.room.compiler)
    add("kspAndroid", libs.room.compiler)
    add("kspIosArm64", libs.room.compiler)
    add("kspIosX64", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
}

android {
    namespace = "com.example.kinetic.shared"
    compileSdk = 35
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Room KMP schema export location (required by the androidx.room plugin).
room {
    schemaDirectory("$projectDir/schemas")
}
