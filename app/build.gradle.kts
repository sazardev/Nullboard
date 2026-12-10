plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.nullboard.keyboard"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "dev.nullboard.keyboard"
        minSdk = 26
        targetSdk = 36
        // CI overrides these from the git tag (see .github/workflows/release.yml).
        versionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 8
        versionName = System.getenv("VERSION_NAME") ?: "0.4.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("NULLBOARD_KEYSTORE")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("NULLBOARD_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("NULLBOARD_KEY_ALIAS")
                keyPassword = System.getenv("NULLBOARD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (!System.getenv("NULLBOARD_KEYSTORE").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.savedstate:savedstate-ktx:1.5.0")

    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
