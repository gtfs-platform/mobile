plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(plugin(libs.plugins.android.application))
    implementation(plugin(libs.plugins.hilt))
    implementation(plugin(libs.plugins.kotlin.compose))
    implementation(plugin(libs.plugins.kotlin.jvm))
    implementation(plugin(libs.plugins.kotlin.serialization))
    implementation(plugin(libs.plugins.ksp))
    implementation(plugin(libs.plugins.ktlint))
    implementation(plugin(libs.plugins.openapi.generator))
    implementation(plugin(libs.plugins.roborazzi))
}

fun plugin(plugin: Provider<PluginDependency>): Provider<String> =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
