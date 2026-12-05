plugins {
    id("org.jlleitschuh.gradle.ktlint")
}

ktlint {
    version = libs.version("ktlint")
    android = true
}

dependencies {
    "ktlintRuleset"(libs.library("compose-rules-ktlint"))
}
