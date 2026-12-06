import com.android.build.api.variant.BuildConfigField
import java.net.URI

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

    buildFeatures {
        // API_BASE_URL, set per variant below
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

// The backend's address: `-PgtfsApiBaseUrl=<url>` or `gtfsApiBaseUrl` in a gradle.properties overrides the default.
// Debug defaults to the development machine as the emulator sees it. Release defaults to a placeholder in the
// reserved `.invalid` domain until the API has its public address (gtfs-platform/mobile#26).
// Why: docs/decisions/backend-connection.md
val apiBaseUrlOverride = providers.gradleProperty("gtfsApiBaseUrl")

androidComponents {
    onVariants { variant ->
        val release = variant.buildType == "release"
        val variantName = variant.name
        val apiBaseUrl = apiBaseUrlOverride
            .orElse(if (release) "https://api.invalid/" else "http://10.0.2.2:8080/")
            // Checked only when this variant's BuildConfig is generated, so an http address given for a debug build
            // does not trip the release rule. Only local values in here: the configuration cache cannot store the script.
            .map { url ->
                val uri = URI(url)
                val schemes = if (release) setOf("https") else setOf("http", "https")
                require(uri.scheme in schemes) {
                    "gtfsApiBaseUrl for $variantName must be ${schemes.joinToString(" or ")}: $url"
                }
                require(!uri.host.isNullOrEmpty() && url.endsWith("/")) {
                    "gtfsApiBaseUrl for $variantName must have a host and end with /: $url"
                }
                BuildConfigField("String", "\"$url\"", "The backend API, ending with /")
            }
        variant.buildConfigFields?.put("API_BASE_URL", apiBaseUrl)
    }
}

dependencies {
    implementation(project(":core:api"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.okhttp.mockwebserver)
}
