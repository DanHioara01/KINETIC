plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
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
            // Ktor (F2.K): shared HTTP client; engines are per-platform below
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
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
    // Room compiler for common code (KSP metadata); each platform compilation
    // needs it too, otherwise no _Impl is generated for that target.
    // (String notation: KSP per-target configurations have no type-safe accessors.)
    kspCommonMainMetadata(libs.room.compiler)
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
