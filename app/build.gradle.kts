import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties()
if (keystorePropsFile.exists()) {
    keystoreProps.load(FileInputStream(keystorePropsFile))
}

// Cheile Gemini/Groq NU mai intră în APK: scanarea foto trece prin backend,
// care le citește din variabilele de environment de pe Render.

// Cheia RevenueCat stă în local.properties (gitignored), nu hardcodată în cod.
// Dacă lipsește (build pe alt calculator / CI), billingul pornește dezactivat.
val localPropsFile = rootProject.file("local.properties")
val localProps = Properties()
if (localPropsFile.exists()) {
    localProps.load(FileInputStream(localPropsFile))
}
val revenueCatApiKey: String = localProps.getProperty("revenuecat.api.key") ?: ""

android {
    namespace = "com.example.kinetic"
    compileSdk = 35

    signingConfigs {
        create("release") {
            if (keystorePropsFile.exists()) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    defaultConfig {
        applicationId = "com.example.kinetic"
        minSdk = 24
        targetSdk = 35
        versionCode = 42
        versionName = "3.12"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // AdMob rewarded ad unit ID (replace with production unit before release)
        buildConfigField("String", "ADMOB_REWARDED_AD_UNIT_ID", "\"ca-app-pub-3940256099942544/5224354917\"")
        // Public SDK key RevenueCat (din local.properties, vezi mai sus)
        buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenueCatApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    packaging {
        jniLibs {
            // 16 KB page-size: bibliotecile native trebuie sa fie NECOMPRESATE si
            // aligmate (AGP 8.7+ aliniaza automat la 16 KB). useLegacyPackaging=true
            // era workaround-ul pentru AGP<8.5 si o sa declanseze warning-ul 16 KB.
            useLegacyPackaging = false
        }
    }
    sourceSets {
        // Schemele JSON exportate de Room sunt citite de MigrationTestHelper din androidTest.
        getByName("androidTest").assets.srcDir("$projectDir/schemas")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // java.time (LocalDate etc.) needs core library desugaring on API < 26
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    lint {
        disable += setOf(
            "GradleDependency",
            "UseTomlInstead",
            "AndroidGradlePluginVersion",
            "HardcodedText",
            "SmallSp",
            "NestedWeights",
            "DisableBaselineAlignment",
            "UselessParent",
            "IconLocation",
            "IconLauncherShape",
            "IconDuplicates",
            "VectorRaster",
            "VectorPath",
            "UnusedResources",
            "UnusedAttribute",
            "PictureInPictureIssue",
            "RedundantLabel",
            "ModifierParameter",
            "AutoboxingStateCreation",
            "ObsoleteLintCustomCheck",
            "UseOfNonLambdaOffsetOverload"
        )
    }

}

// Room exportă schema fiecărei versiuni în app/schemas — folosită de testele de migrare.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // KMP shared module (F1+ moves pure logic here; F0 proves wiring)
    implementation(project(":shared"))

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Room database
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // ViewModel Compose
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // WebViewAssetLoader — servim mapbox/map.html peste https://appassets (origin real, blob workers merg)
    implementation("androidx.webkit:webkit:1.12.1")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-crashlytics")

    // Google Sign-In
    implementation(libs.play.services.auth)

    // Facebook SDK
    implementation(libs.facebook.login)

    // Coil (image loading)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)

    // Retrofit (networking)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)

    // Google Code Scanner (no native .so, 16KB compatible)
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")

    // OkHttp (for OpenFoodFacts)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // WorkManager (background sync)
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Jetpack Glance (Compose app widgets)
    implementation(libs.glance.appwidget)
    // CameraX (AI rep counter) + MediaPipe Pose Landmarker
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mediapipe.tasks.vision)

    // Core library desugaring (java.time on API 24/25)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")

    // Google Play Services Location (GPS tracking)
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Health Connect (somn citit de pe smartwatch/band)
    implementation(libs.androidx.health.connect.client)

    // RevenueCat (Google Play Billing wrapper + UI Paywall/Customers)
    implementation(libs.revenuecat.purchases)
    implementation(libs.revenuecat.purchases.ui)

    // AdMob (rewarded ads)
    implementation(libs.play.services.ads)

    // Firestore coroutines (kotlinx-coroutines-play-services)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    // Haze (frosted glass blur)
    implementation("dev.chrisbanes.haze:haze:1.5.4")
    implementation("dev.chrisbanes.haze:haze-materials:1.5.4")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.room.testing)
    debugImplementation(libs.androidx.ui.test.manifest)
    debugImplementation(libs.androidx.ui.tooling)

}