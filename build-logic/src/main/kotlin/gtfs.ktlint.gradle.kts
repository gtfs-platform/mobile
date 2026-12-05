plugins {
    id("org.jlleitschuh.gradle.ktlint")
}

ktlint {
    version = libs.version("ktlint")
    android = true
    filter {
        // Generated sources are not ours to format
        exclude { element -> element.file.invariantSeparatorsPath.contains("/build/") }
    }
}

dependencies {
    "ktlintRuleset"(libs.library("compose-rules-ktlint"))
}
