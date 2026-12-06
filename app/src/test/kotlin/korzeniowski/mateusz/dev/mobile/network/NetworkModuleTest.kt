package korzeniowski.mateusz.dev.mobile.network

import dagger.Module
import dagger.Provides
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Inject
import korzeniowski.mateusz.dev.mobile.core.api.client.StopControllerApi
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.HttpUrl
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The app's own Hilt graph, with only the backend's address pointing at a local server. */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class NetworkModuleTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var stops: StopControllerApi

    @Before
    fun inject() {
        hiltRule.inject()
    }

    @Test
    fun `an injected API interface calls the backend at the configured address`() = runTest {
        server.enqueue(
            MockResponse.Builder()
                .addHeader("Content-Type", "application/json")
                .body(
                    """{"id":"744","code":"0573","name":"Piotrkowska Centrum","latitude":51.75924,"longitude":19.45654,"routes":["8"]}""",
                )
                .build(),
        )

        val response = stops.findById("744")

        assertEquals("/stops/744", server.takeRequest().target)
        assertEquals("Piotrkowska Centrum", response.body()?.name)
    }

    @Test
    fun `the address this build was given is a URL the API paths resolve under`() {
        val backendUrl = BackendUrlModule.backendUrl()

        assertEquals(backendUrl, backendUrl.resolve("."))
        assertEquals("$backendUrl" + "stops/744", backendUrl.resolve("stops/744").toString())
    }

    companion object {
        /** Started before Hilt builds the graph, which reads its address. */
        val server = MockWebServer().apply { start() }

        @JvmStatic
        @AfterClass
        fun stopServer() {
            server.close()
        }
    }
}

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [BackendUrlModule::class])
object LocalServerBackendUrlModule {
    @Provides
    @BackendUrl
    fun backendUrl(): HttpUrl = NetworkModuleTest.server.url("/")
}
