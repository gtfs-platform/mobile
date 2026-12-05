package korzeniowski.mateusz.dev.mobile.core.api

import java.time.LocalDate
import korzeniowski.mateusz.dev.mobile.core.api.client.DepartureControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.client.RouteControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.client.StopControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.model.DepartureResponse
import korzeniowski.mateusz.dev.mobile.core.api.model.RouteResponse
import korzeniowski.mateusz.dev.mobile.core.api.model.StopDetailsResponse
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** The generated client against responses recorded from the real backend with the Łódź feed. */
class GeneratedClientTest {
    private val server = MockWebServer()
    private val retrofit by lazy { GtfsApi.retrofit(server.url("/"), OkHttpClient()) }

    @Before
    fun startServer() {
        server.start()
    }

    @After
    fun stopServer() {
        server.close()
    }

    @Test
    fun `reads the departures of a stop on a date`() = runTest {
        enqueue("departures-744.json")

        val response = retrofit.create(DepartureControllerApi::class.java)
            .findByStop(stopId = "744", date = LocalDate.of(2026, 12, 5))

        assertEquals("/stops/744/departures?date=2026-12-05", server.takeRequest().target)
        assertEquals(
            DepartureResponse(
                tripId = "11566_16090",
                routeShortName = "8",
                routeType = "TRAM",
                headsign = "TEOFILÓW",
                departureTime = "04:02:00",
            ),
            response.body()?.first(),
        )
    }

    @Test
    fun `reads the details of a stop`() = runTest {
        enqueue("stop-744.json")

        val response = retrofit.create(StopControllerApi::class.java).findById("744")

        assertEquals("/stops/744", server.takeRequest().target)
        assertEquals(
            StopDetailsResponse(
                id = "744",
                code = "0573",
                name = "Piotrkowska Centrum",
                latitude = 51.75924,
                longitude = 19.45654,
                routes = listOf("13", "16", "18", "10B", "12", "10A", "14", "8"),
            ),
            response.body(),
        )
    }

    @Test
    fun `sends the filter, sorting and paging of a stop search`() = runTest {
        enqueue("stops-piotrkowska-centrum.json")

        val response = retrofit.create(StopControllerApi::class.java).findAll(
            name = "Piotrkowska Centrum",
            sortBy = StopControllerApi.SortByFindAll.CODE,
            sortDir = StopControllerApi.SortDirFindAll.DESC,
        )

        assertEquals(
            "/stops?name=Piotrkowska%20Centrum&sortBy=CODE&sortDir=DESC&page=0&size=20",
            server.takeRequest().target,
        )
        assertEquals(4L, response.body()?.total)
        assertEquals("Piotrkowska Centrum", response.body()?.content?.first()?.name)
    }

    @Test
    fun `reads the routes filtered by short name`() = runTest {
        enqueue("routes-10b.json")

        val response = retrofit.create(RouteControllerApi::class.java).findAll1(shortName = "10B")

        assertEquals("/routes?shortName=10B", server.takeRequest().target)
        assertEquals(listOf(RouteResponse(id = "10B", shortName = "10B", type = "TRAM")), response.body())
    }

    @Test
    fun `keeps the status and the problem body of an unknown stop`() = runTest {
        enqueue("stop-not-found.json", code = 404, contentType = "application/problem+json")

        val response = retrofit.create(StopControllerApi::class.java).findById("does-not-exist")

        assertEquals(404, response.code())
        assertEquals(null, response.body())
        assertEquals(true, response.errorBody()?.string()?.contains("\"title\":\"Not Found\""))
    }

    private fun enqueue(fixture: String, code: Int = 200, contentType: String = "application/json") {
        val body = checkNotNull(javaClass.getResource("/responses/$fixture")) { "missing fixture $fixture" }.readText()
        server.enqueue(
            MockResponse.Builder()
                .code(code)
                .addHeader("Content-Type", contentType)
                .body(body)
                .build(),
        )
    }
}
