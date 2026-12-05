package korzeniowski.mateusz.dev.mobile.ui.sample

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import korzeniowski.mateusz.dev.mobile.appinfo.AppInfoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SampleUiState {
    data object Loading : SampleUiState

    data class Content(val versionName: String) : SampleUiState

    data object Error : SampleUiState
}

sealed interface SampleAction {
    data object Retry : SampleAction
}

@HiltViewModel
class SampleViewModel @Inject constructor(private val appInfoRepository: AppInfoRepository) : ViewModel() {
    private val mutableUiState = MutableStateFlow<SampleUiState>(SampleUiState.Loading)
    val uiState: StateFlow<SampleUiState> = mutableUiState.asStateFlow()

    init {
        load()
    }

    fun onAction(action: SampleAction) {
        when (action) {
            SampleAction.Retry -> load()
        }
    }

    private fun load() {
        mutableUiState.value = SampleUiState.Loading
        viewModelScope.launch {
            mutableUiState.value = try {
                SampleUiState.Content(appInfoRepository.versionName())
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (@Suppress("TooGenericExceptionCaught") exception: Exception) {
                SampleUiState.Error
            }
        }
    }
}
