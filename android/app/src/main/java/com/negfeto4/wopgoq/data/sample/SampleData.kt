package com.negfeto4.wopgoq.data.sample

import com.negfeto4.wopgoq.core.config.GameConfig
import com.negfeto4.wopgoq.domain.model.Board
import com.negfeto4.wopgoq.domain.model.BoardName
import com.negfeto4.wopgoq.domain.model.BoardSpec
import com.negfeto4.wopgoq.domain.model.CouplingLink
import com.negfeto4.wopgoq.domain.model.FruitPiece
import com.negfeto4.wopgoq.domain.model.LampMode

object SampleData {

    val BOARDS: List<BoardSpec> = listOf(
        BoardSpec(1, BoardName.FIRST_LIGHT, LampMode.A_ONLY, 1, emptyList(), 3),
        BoardSpec(2, BoardName.WARM_RAY, LampMode.A_ONLY, 1, emptyList(), 5),
        BoardSpec(3, BoardName.COLD_RAY, LampMode.B_ONLY, 1, emptyList(), 3),
        BoardSpec(4, BoardName.SECOND_VIEW, LampMode.B_ONLY, 1, emptyList(), 5),
        BoardSpec(5, BoardName.BOTH_LAMPS, LampMode.BOTH, 1, emptyList(), 6),
        BoardSpec(6, BoardName.TWIN_PLATES, LampMode.BOTH, 2, emptyList(), 6),
        BoardSpec(7, BoardName.COUPLED_PAIR, LampMode.BOTH, 2, listOf(CouplingLink(0, 1, -1)), 7),
        BoardSpec(8, BoardName.ROYAL_BENCH, LampMode.BOTH, 3, listOf(CouplingLink(0, 1, -1)), 8)
    )

    val FALLBACK_BOARD: Board = Board(
        index = 1,
        name = BoardName.FIRST_LIGHT,
        lampMode = LampMode.BOTH,
        pieces = listOf(
            FruitPiece(
                id = 0,
                spriteIndex = 1,
                veins = listOf(0, 1, 2, 3, 0, 2, 1, 3, 0, 3, 2, 1),
                targetA = 0,
                targetB = 1,
                detent = 1,
                isSealed = false
            )
        ),
        links = emptyList(),
        clusterOf = listOf(0),
        signs = listOf(1),
        seed = 10007,
        optimalRolls = 5
    )

    fun specFor(index: Int): BoardSpec {
        val authored = BOARDS.getOrNull(index - 1)
        if (authored != null) return authored
        return BoardSpec(
            index = index,
            name = BoardName.ROYAL_ROTATION,
            lampMode = LampMode.BOTH,
            pieceCount = 3,
            links = listOf(CouplingLink(0, 1, -1), CouplingLink(1, 2, 1)),
            scrambleDepth = 7 + (index % 5)
        )
    }

    fun ladderSize(): Int = GameConfig.AUTHORED_BOARDS + 1
}
