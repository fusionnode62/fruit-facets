package com.negfeto4.wopgoq.presentation.game

import com.negfeto4.wopgoq.core.config.GameConfig
import com.negfeto4.wopgoq.domain.model.BoardName
import com.negfeto4.wopgoq.domain.model.CouplingLink
import com.negfeto4.wopgoq.domain.model.LampMode
import com.negfeto4.wopgoq.domain.model.LampView

enum class GamePhase {
    IDLE,
    ROLLING,
    EVALUATING,
    WIN,
    LOSE
}

data class PieceUi(
    val id: Int,
    val spriteIndex: Int,
    val detent: Int,
    val liveA: Int,
    val liveB: Int,
    val targetA: Int,
    val targetB: Int,
    val isSealed: Boolean,
    val clusterId: Int,
    val partnerDir: Int
)

data class GameUiState(
    val ready: Boolean = false,
    val boardIndex: Int = 1,
    val boardName: BoardName = BoardName.FIRST_LIGHT,
    val lampMode: LampMode = LampMode.A_ONLY,
    val pieces: List<PieceUi> = emptyList(),
    val links: List<CouplingLink> = emptyList(),
    val selected: Int = 0,
    val lampView: LampView = LampView.BOTH,
    val fuses: Int = GameConfig.FUSES,
    val totalFuses: Int = GameConfig.FUSES,
    val score: Int = 0,
    val streak: Float = GameConfig.START_STREAK,
    val bestStreak: Float = GameConfig.START_STREAK,
    val rollsUsed: Int = 0,
    val optimalRolls: Int = 0,
    val seed: Int = 0,
    val sealedCount: Int = 0,
    val phase: GamePhase = GamePhase.IDLE,
    val shakeTick: Int = 0,
    val sealTick: Int = 0,
    val paused: Boolean = false,
    val facetTags: Boolean = true,
    val leftHandBar: Boolean = false
) {
    val busy: Boolean
        get() = phase != GamePhase.IDLE || paused

    val selectedPiece: PieceUi?
        get() = pieces.getOrNull(selected)

    val canSeal: Boolean
        get() = ready && !busy && selectedPiece?.isSealed == false

    val canRoll: Boolean
        get() {
            val piece = selectedPiece ?: return false
            if (!ready || busy || piece.isSealed) return false
            return pieces.none { it.clusterId == piece.clusterId && it.isSealed }
        }
}
