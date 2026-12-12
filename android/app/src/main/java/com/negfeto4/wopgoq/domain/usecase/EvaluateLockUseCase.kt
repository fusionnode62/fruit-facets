package com.negfeto4.wopgoq.domain.usecase

import com.negfeto4.wopgoq.domain.model.Board
import com.negfeto4.wopgoq.domain.model.isAligned

class EvaluateLockUseCase {

    operator fun invoke(board: Board, pieceId: Int): Boolean {
        val piece = board.pieces.getOrNull(pieceId) ?: return false
        if (piece.isSealed) return false
        return piece.isAligned(board.lampMode)
    }
}
