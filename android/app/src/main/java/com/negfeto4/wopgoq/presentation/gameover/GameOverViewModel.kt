package com.negfeto4.wopgoq.presentation.gameover

import androidx.lifecycle.ViewModel
import com.negfeto4.wopgoq.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val bestScore: Int = 0,
    val boardsCleared: Int = 0
)

class GameOverViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                bestScore = progress.bestScore(),
                boardsCleared = progress.boardsCleared()
            )
        }
    }
}
