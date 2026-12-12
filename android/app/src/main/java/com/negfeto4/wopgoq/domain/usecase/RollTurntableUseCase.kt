package com.negfeto4.wopgoq.domain.usecase

import com.negfeto4.wopgoq.domain.model.Board
import com.negfeto4.wopgoq.domain.model.wrapDetent

class RollTurntableUseCase {

    operator fun invoke(board: Board, pieceId: Int, direction: Int): Board {
        if (pieceId !in board.pieces.indices) return board
        if (board.clusterFrozen(pieceId)) return board
        val cluster = board.clusterOf[pieceId]
        val shift = direction * board.signs[pieceId]
        val pieces = board.pieces.map { piece ->
            if (board.clusterOf[piece.id] != cluster) {
                piece
            } else {
                piece.copy(detent = wrapDetent(piece.detent + shift * board.signs[piece.id]))
            }
        }
        return board.copy(pieces = pieces)
    }
}
