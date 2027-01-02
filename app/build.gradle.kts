plugins {
    alias(libs.plugins.android.application)
//    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.mmushtaq04.coupoop"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.mmushtaq04.coupoop"
        minSdk = 24
        targetSdk = 37
        versionCode = 6
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-3940256099942544/6300978111\"")
        }
        release {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-5966317256433132~4400242525"
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-5966317256433132/6315959425\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)

    // Compose BOM — pulls in matching versions for everything below it
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.ui.google.fonts)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.konfetti.compose)
    implementation(libs.coil.compose)
    implementation(libs.androidx.work.runtime.ktx)
    // Firebase BOM and KTX libraries
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.firebase.storage.ktx)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.functions)

    // Optional Google Sign-In for account recovery
    implementation(libs.play.services.auth)

    // Jetpack Glance for App Widget
    implementation(libs.glance.appwidget)
    implementation(libs.glance.material3)

    // Play In-App Review (rating prompt)
    implementation(libs.play.review.ktx)

    // Google Mobile Ads (banner + interstitial)
    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform)

    // Google Play Billing for premium upgrades
    implementation(libs.billing.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}