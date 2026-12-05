package korzeniowski.mateusz.dev.mobile.ui.sample

import korzeniowski.mateusz.dev.mobile.appinfo.AppInfoRepository
import korzeniowski.mateusz.dev.mobile.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SampleViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val appInfoRepository = FakeAppInfoRepository()

    @Test
    fun `shows the version name once it is read`() {
        appInfoRepository.versionName = "1.2.3"

        val viewModel = SampleViewModel(appInfoRepository)

        assertEquals(SampleUiState.Content(versionName = "1.2.3"), viewModel.uiState.value)
    }

    @Test
    fun `shows the error when the version name cannot be read`() {
        appInfoRepository.versionName = null

        val viewModel = SampleViewModel(appInfoRepository)

        assertEquals(SampleUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `reads the version name again on retry`() {
        appInfoRepository.versionName = null
        val viewModel = SampleViewModel(appInfoRepository)
        appInfoRepository.versionName = "1.2.3"

        viewModel.onAction(SampleAction.Retry)

        assertEquals(SampleUiState.Content(versionName = "1.2.3"), viewModel.uiState.value)
    }
}

/** A fake, not a mock: it behaves like the real repository, with the answer set by the test. */
private class FakeAppInfoRepository : AppInfoRepository {
    var versionName: String? = "0.0.0"

    override suspend fun versionName(): String = checkNotNull(versionName) { "version name unavailable" }
}
