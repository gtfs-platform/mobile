plugins {
    id("gtfs.android-application")
    id("gtfs.compose")
    id("gtfs.hilt")
    id("gtfs.android-testing")
}

android {
    namespace = "korzeniowski.mateusz.dev.mobile"

    defaultConfig {
        applicationId = "korzeniowski.mateusz.dev.mobile"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
}
