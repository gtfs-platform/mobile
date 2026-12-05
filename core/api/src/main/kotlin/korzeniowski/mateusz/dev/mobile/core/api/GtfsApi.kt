package korzeniowski.mateusz.dev.mobile.core.api

import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Entry point to the backend API. The interfaces and models in `client` and `model` are generated from
 * `openapi/gtfs-api.json`; this is the only hand-written part.
 */
object GtfsApi {
    // A field the backend adds later must not break an app that does not know it yet
    private val json = Json { ignoreUnknownKeys = true }

    /** Create the generated interfaces from the result: `retrofit(...).create(StopControllerApi::class.java)`. */
    fun retrofit(baseUrl: HttpUrl, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
