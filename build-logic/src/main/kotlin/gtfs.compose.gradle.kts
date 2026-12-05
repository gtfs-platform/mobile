import com.android.build.api.dsl.ApplicationExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

pluginManager.withPlugin("com.android.application") {
    extensions.configure<ApplicationExtension> {
        buildFeatures {
            compose = true
        }
    }
}

dependencies {
    "implementation"(platform(libs.library("androidx-compose-bom")))
    "implementation"(libs.library("androidx-compose-ui"))
    "implementation"(libs.library("androidx-compose-material3"))
    "implementation"(libs.library("androidx-compose-ui-tooling-preview"))
    "debugImplementation"(libs.library("androidx-compose-ui-tooling"))
}
