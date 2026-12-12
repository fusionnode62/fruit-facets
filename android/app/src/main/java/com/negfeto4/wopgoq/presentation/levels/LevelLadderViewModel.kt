package com.negfeto4.wopgoq.presentation.levels

import androidx.lifecycle.ViewModel
import com.negfeto4.wopgoq.data.sample.SampleData
import com.negfeto4.wopgoq.domain.model.BoardName
import com.negfeto4.wopgoq.domain.model.Grade
import com.negfeto4.wopgoq.domain.model.LampMode
import com.negfeto4.wopgoq.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LevelRow(
    val index: Int,
    val name: BoardName,
    val lampMode: LampMode,
    val pieces: Int,
    val coupled: Boolean,
    val grade: Grade,
    val bestScore: Int,
    val spriteIndex: Int,
    val unlocked: Boolean
)

data class LevelLadderUiState(
    val rows: List<LevelRow> = emptyList(),
    val sealedAny: Boolean = false
)

class LevelLadderViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LevelLadderUiState())
    val state: StateFlow<LevelLadderUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val unlocked = progress.highestUnlockedBoard()
        val rows = (1..SampleData.ladderSize()).map { index ->
            val spec = SampleData.specFor(index)
            LevelRow(
                index = index,
                name = spec.name,
                lampMode = spec.lampMode,
                pieces = spec.pieceCount,
                coupled = spec.links.isNotEmpty(),
                grade = progress.gradeFor(index),
                bestScore = progress.bestScoreFor(index),
                spriteIndex = ((index - 1) % 5) + 1,
                unlocked = index <= unlocked
            )
        }
        _state.update {
            it.copy(
                rows = rows,
                sealedAny = rows.any { row -> row.grade != Grade.NONE }
            )
        }
    }
}
