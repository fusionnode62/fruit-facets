package com.negfeto4.wopgoq.presentation.settings

import androidx.lifecycle.ViewModel
import com.negfeto4.wopgoq.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val facetTags: Boolean = true,
    val leftHandBar: Boolean = false
)

class SettingsViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                facetTags = progress.facetTagsEnabled(),
                leftHandBar = progress.leftHandBarEnabled()
            )
        }
    }

    fun toggleFacetTags() {
        val value = !_state.value.facetTags
        progress.setFacetTagsEnabled(value)
        _state.update { it.copy(facetTags = value) }
    }

    fun toggleLeftHandBar() {
        val value = !_state.value.leftHandBar
        progress.setLeftHandBarEnabled(value)
        _state.update { it.copy(leftHandBar = value) }
    }
}
