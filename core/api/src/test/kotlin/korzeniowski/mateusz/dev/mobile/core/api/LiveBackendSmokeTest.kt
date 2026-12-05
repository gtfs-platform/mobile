package korzeniowski.mateusz.dev.mobile.core.api

import korzeniowski.mateusz.dev.mobile.core.api.client.DepartureControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.client.RouteControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.client.StopControllerApi
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * The generated client against a running backend. Skipped unless `GTFS_API_BASE_URL` is set:
 * `GTFS_API_BASE_URL=http://localhost:8080 ./gradlew :core:api:test --tests '*LiveBackendSmokeTest'`.
 */
class LiveBackendSmokeTest {
    private val baseUrl: String? = System.getenv("GTFS_API_BASE_URL")?.takeIf { it.isNotBlank() }
    private val retrofit by lazy { GtfsApi.retrofit(checkNotNull(baseUrl).toHttpUrl(), OkHttpClient()) }

    @Test
    fun `finds a stop, reads its details and departures, and lists the routes`() = runTest {
        assumeTrue("GTFS_API_BASE_URL is not set", baseUrl != null)
        val stops = retrofit.create(StopControllerApi::class.java)

        val stopId = checkNotNull(stops.findAll(name = "Piotrkowska Centrum", size = 1).body()?.content?.single()?.id)
        val details = stops.findById(stopId).body()
        val departures = retrofit.create(DepartureControllerApi::class.java).findByStop(stopId)
        val routes = retrofit.create(RouteControllerApi::class.java).findAll1()

        assertEquals("Piotrkowska Centrum", details?.name)
        assertTrue(details?.routes.orEmpty().isNotEmpty())
        assertEquals(200, departures.code())
        assertTrue(routes.body().orEmpty().isNotEmpty())
    }
}
