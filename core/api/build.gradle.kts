plugins {
    id("gtfs.api-client")
}

val basePackage = "korzeniowski.mateusz.dev.mobile.core.api"
val generatedDir = layout.buildDirectory.dir("generated/openapi")

openApiGenerate {
    generatorName = "kotlin"
    library = "jvm-retrofit2"
    inputSpec = layout.projectDirectory.file("openapi/gtfs-api.json")
    outputDir = generatedDir
    packageName = basePackage
    apiPackage = "$basePackage.client"
    modelPackage = "$basePackage.model"
    // Only the Retrofit interfaces and the models: no docs, no test stubs, no bundled HTTP client
    globalProperties = mapOf(
        "apis" to "",
        "models" to "",
        "apiDocs" to "false",
        "modelDocs" to "false",
        "apiTests" to "false",
        "modelTests" to "false",
        // The one support file the generated interfaces import
        "supportingFiles" to "CollectionFormats.kt",
    )
    configOptions = mapOf(
        "serializationLibrary" to "kotlinx_serialization",
        "useCoroutines" to "true",
        "dateLibrary" to "java8",
        "enumPropertyNaming" to "UPPERCASE",
    )
}

sourceSets {
    main {
        kotlin.srcDir(tasks.openApiGenerate.map { generatedDir.get().dir("src/main/kotlin") })
    }
}

dependencies {
    api(libs.retrofit)
    api(libs.okhttp)
    api(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.test {
    // The smoke test against a running backend is skipped unless this variable is set
    inputs.property("gtfsApiBaseUrl", providers.environmentVariable("GTFS_API_BASE_URL").orElse(""))
}
