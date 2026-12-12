package com.negfeto4.wopgoq.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.negfeto4.wopgoq.core.config.GameConfig
import com.negfeto4.wopgoq.data.sample.SampleData
import com.negfeto4.wopgoq.domain.model.Board
import com.negfeto4.wopgoq.domain.model.BoardResult
import com.negfeto4.wopgoq.domain.model.Grade
import com.negfeto4.wopgoq.domain.model.lampA
import com.negfeto4.wopgoq.domain.model.lampB
import com.negfeto4.wopgoq.domain.repository.ProgressRepository
import com.negfeto4.wopgoq.domain.usecase.EvaluateLockUseCase
import com.negfeto4.wopgoq.domain.usecase.GenerateBoardUseCase
import com.negfeto4.wopgoq.domain.usecase.RollTurntableUseCase
import com.negfeto4.wopgoq.domain.usecase.ScoreBoardUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val progress: ProgressRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val rollTurntable: RollTurntableUseCase,
    private val evaluateLock: EvaluateLockUseCase,
    private val scoreBoard: ScoreBoardUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val results = Channel<BoardResult>(Channel.BUFFERED)
    val events: Flow<BoardResult> = results.receiveAsFlow()

    private var board: Board? = null
    private var loadedRound = -1
    private var pending: Job? = null

    fun openBoard(boardIndex: Int, round: Int) {
        if (loadedRound == round) return
        loadedRound = round
        pending?.cancel()
        val spec = SampleData.specFor(boardIndex)
        val fresh = generateBoard(spec, round)
        board = fresh
        _state.value = GameUiState(
            ready = true,
            boardIndex = fresh.index,
            boardName = fresh.name,
            lampMode = fresh.lampMode,
            pieces = fresh.toUi(),
            links = fresh.links,
            selected = 0,
            fuses = GameConfig.FUSES,
            totalFuses = GameConfig.FUSES,
            optimalRolls = fresh.optimalRolls,
            seed = fresh.seed,
            facetTags = progress.facetTagsEnabled(),
            leftHandBar = progress.leftHandBarEnabled()
        )
    }

    fun select(pieceId: Int) {
        val current = board ?: return
        val piece = current.pieces.getOrNull(pieceId) ?: return
        if (piece.isSealed) return
        if (_state.value.busy) return
        _state.update { it.copy(selected = pieceId) }
    }

    fun roll(direction: Int) {
        val current = board ?: return
        val snapshot = _state.value
        if (!snapshot.canRoll) return
        val next = rollTurntable(current, snapshot.selected, direction)
        if (next === current) return
        board = next
        _state.update {
            it.copy(
                pieces = next.toUi(),
                rollsUsed = it.rollsUsed + 1,
                phase = GamePhase.ROLLING
            )
        }
        pending?.cancel()
        pending = viewModelScope.launch {
            delay(GameConfig.ROLL_ANIM_MS)
            _state.update { if (it.phase == GamePhase.ROLLING) it.copy(phase = GamePhase.IDLE) else it }
        }
    }

    fun flipLamp() {
        val snapshot = _state.value
        if (!snapshot.ready || snapshot.paused) return
        _state.update { it.copy(lampView = it.lampView.next()) }
    }

    fun seal() {
        val current = board ?: return
        val snapshot = _state.value
        if (!snapshot.canSeal) return
        val aligned = evaluateLock(current, snapshot.selected)
        _state.update { it.copy(phase = GamePhase.EVALUATING) }
        pending?.cancel()
        pending = viewModelScope.launch {
            delay(GameConfig.EVALUATE_MS)
            if (aligned) applySeal() else burnFuse()
        }
    }

    fun setPaused(value: Boolean) {
        _state.update { it.copy(paused = value) }
    }

    fun pauseBoard() {
        pending?.cancel()
        pending = null
    }

    override fun onCleared() {
        super.onCleared()
        pending?.cancel()
    }

    private suspend fun applySeal() {
        val current = board ?: return
        val snapshot = _state.value
        val gain = scoreBoard.sealScore(snapshot.streak)
        val pieces = current.pieces.map {
            if (it.id == snapshot.selected) it.copy(isSealed = true) else it
        }
        val next = current.copy(pieces = pieces)
        board = next
        val sealedCount = pieces.count { it.isSealed }
        val won = sealedCount == pieces.size
        val raised = scoreBoard.raiseStreak(snapshot.streak)
        val nextSelected = pieces.firstOrNull { !it.isSealed }?.id ?: snapshot.selected
        _state.update {
            it.copy(
                pieces = next.toUi(),
                score = it.score + gain,
                streak = raised,
                bestStreak = maxOf(it.bestStreak, raised),
                sealedCount = sealedCount,
                selected = nextSelected,
                sealTick = it.sealTick + 1,
                phase = if (won) GamePhase.WIN else GamePhase.IDLE
            )
        }
        if (won) {
            delay(GameConfig.WIN_DELAY_MS)
            finish(true)
        }
    }

    private suspend fun burnFuse() {
        val remaining = (_state.value.fuses - 1).coerceAtLeast(0)
        val lost = remaining == 0
        _state.update {
            it.copy(
                fuses = remaining,
                streak = GameConfig.START_STREAK,
                shakeTick = it.shakeTick + 1,
                phase = if (lost) GamePhase.LOSE else GamePhase.IDLE
            )
        }
        if (lost) {
            delay(GameConfig.LOSE_DELAY_MS)
            finish(false)
        }
    }

    private fun finish(win: Boolean) {
        val snapshot = _state.value
        val grade = if (win) {
            scoreBoard.gradeFor(snapshot.rollsUsed, snapshot.optimalRolls)
        } else {
            Grade.NONE
        }
        val total = snapshot.score + scoreBoard.bonusFor(grade)
        val result = BoardResult(
            boardIndex = snapshot.boardIndex,
            boardName = snapshot.boardName,
            win = win,
            score = total,
            grade = grade,
            rollsUsed = snapshot.rollsUsed,
            optimalRolls = snapshot.optimalRolls,
            bestStreak = snapshot.bestStreak,
            newBest = total > progress.bestScore()
        )
        progress.saveBoardResult(result)
        results.trySend(result)
    }

    private fun Board.toUi(): List<PieceUi> = pieces.map { piece ->
        PieceUi(
            id = piece.id,
            spriteIndex = piece.spriteIndex,
            detent = piece.detent,
            liveA = piece.lampA(),
            liveB = piece.lampB(),
            targetA = piece.targetA,
            targetB = piece.targetB,
            isSealed = piece.isSealed,
            clusterId = clusterOf[piece.id],
            partnerDir = links.firstOrNull { it.a == piece.id || it.b == piece.id }?.dir ?: 0
        )
    }
}
