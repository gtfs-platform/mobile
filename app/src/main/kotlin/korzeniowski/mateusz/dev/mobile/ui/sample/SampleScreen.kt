package korzeniowski.mateusz.dev.mobile.ui.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import korzeniowski.mateusz.dev.mobile.R
import korzeniowski.mateusz.dev.mobile.ui.theme.GtfsTheme

/**
 * The sample screen of the empty app: it shows the pattern every screen follows.
 * A route reads the state from a ViewModel; the screen is stateless and has a preview for every state.
 */
@Composable
fun SampleRoute(modifier: Modifier = Modifier, viewModel: SampleViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SampleScreen(uiState = uiState, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
fun SampleScreen(uiState: SampleUiState, onAction: (SampleAction) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            when (uiState) {
                SampleUiState.Loading -> {
                    val loading = stringResource(R.string.sample_loading)
                    CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = loading })
                }

                is SampleUiState.Content -> Text(
                    text = stringResource(R.string.sample_version, uiState.versionName),
                    style = MaterialTheme.typography.bodyLarge,
                )

                SampleUiState.Error -> {
                    Text(
                        text = stringResource(R.string.sample_error_title),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(onClick = { onAction(SampleAction.Retry) }) {
                        Text(text = stringResource(R.string.sample_error_retry))
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SampleScreenLoadingPreview() {
    GtfsTheme {
        SampleScreen(uiState = SampleUiState.Loading, onAction = {})
    }
}

@Preview
@Composable
private fun SampleScreenContentPreview() {
    GtfsTheme {
        SampleScreen(uiState = SampleUiState.Content(versionName = "0.1.0"), onAction = {})
    }
}

@Preview
@Composable
private fun SampleScreenErrorPreview() {
    GtfsTheme {
        SampleScreen(uiState = SampleUiState.Error, onAction = {})
    }
}

@Preview(locale = "pl", fontScale = 2f)
@Composable
private fun SampleScreenErrorLargeFontPreview() {
    GtfsTheme {
        SampleScreen(uiState = SampleUiState.Error, onAction = {})
    }
}
