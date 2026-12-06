plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

dependencies {
    "implementation"(libs.library("hilt-android"))
    "ksp"(libs.library("hilt-compiler"))
    // Tests that build the real Hilt graph and replace single modules (@HiltAndroidTest, @TestInstallIn)
    "testImplementation"(libs.library("hilt-android-testing"))
    "kspTest"(libs.library("hilt-compiler"))
}
