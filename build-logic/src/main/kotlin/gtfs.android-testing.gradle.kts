import com.android.build.api.dsl.ApplicationExtension
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

plugins {
    id("io.github.takahirom.roborazzi")
}

pluginManager.withPlugin("com.android.application") {
    extensions.configure<ApplicationExtension> {
        testOptions {
            unitTests {
                // Robolectric reads the merged resources and manifest
                isIncludeAndroidResources = true
                all { test ->
                    test.maxHeapSize = "1g"
                    // Screenshots are drawn by the real rendering pipeline, shadows included
                    test.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
                }
            }
        }
    }
}

@OptIn(ExperimentalRoborazziApi::class)
roborazzi {
    // Reference screenshots are sources: they live in the repository and are reviewed in pull requests
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))

    // Every @Preview becomes a screenshot test
    generateComposePreviewRobolectricTests {
        enable.set(true)
        packages.set(provider { listOf(requireNotNull(extensions.getByType<ApplicationExtension>().namespace)) })
        includePrivatePreviews.set(true)
        robolectricConfig.set(
            mapOf(
                "sdk" to "[36]",
                "qualifiers" to "RobolectricDeviceQualifiers.Pixel7",
            ),
        )
    }
}

dependencies {
    "testImplementation"(platform(libs.library("androidx-compose-bom")))
    "testImplementation"(libs.library("junit"))
    "testImplementation"(libs.library("kotlinx-coroutines-test"))
    "testImplementation"(libs.library("robolectric"))
    "testImplementation"(libs.library("androidx-compose-ui-test-junit4"))
    "testImplementation"(libs.library("roborazzi"))
    "testImplementation"(libs.library("roborazzi-compose"))
    "testImplementation"(libs.library("roborazzi-junit-rule"))
    "testImplementation"(libs.library("roborazzi-compose-preview-scanner-support"))
    "testImplementation"(libs.library("composable-preview-scanner-android"))
    // The empty activity that hosts composables under test
    "debugImplementation"(libs.library("androidx-compose-ui-test-manifest"))
}

// `check` compares the screenshots with the references in src/test/screenshots
tasks.matching { it.name == "check" }.configureEach {
    dependsOn("verifyRoborazziDebug")
}
