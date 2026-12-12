package com.negfeto4.wopgoq.presentation.menu

import androidx.lifecycle.ViewModel
import com.negfeto4.wopgoq.data.sample.SampleData
import com.negfeto4.wopgoq.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val next = progress.highestUnlockedBoard()
        val spec = SampleData.specFor(next)
        _state.update {
            it.copy(
                bestScore = progress.bestScore(),
                boardsCleared = progress.boardsCleared(),
                nextBoard = next,
                nextBoardName = spec.name,
                heroSprite = ((next - 1) % 5) + 1
            )
        }
    }
}
