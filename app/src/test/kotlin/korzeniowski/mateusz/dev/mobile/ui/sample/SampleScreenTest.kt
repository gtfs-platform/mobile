package korzeniowski.mateusz.dev.mobile.ui.sample

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import korzeniowski.mateusz.dev.mobile.ui.theme.GtfsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SampleScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `shows the version name`() {
        composeRule.setContent {
            GtfsTheme {
                SampleScreen(uiState = SampleUiState.Content(versionName = "1.2.3"), onAction = {})
            }
        }

        composeRule.onNodeWithText("Version 1.2.3").assertIsDisplayed()
    }

    @Test
    fun `asks to retry after an error`() {
        val actions = mutableListOf<SampleAction>()
        composeRule.setContent {
            GtfsTheme {
                SampleScreen(uiState = SampleUiState.Error, onAction = actions::add)
            }
        }

        composeRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf<SampleAction>(SampleAction.Retry), actions)
    }
}
