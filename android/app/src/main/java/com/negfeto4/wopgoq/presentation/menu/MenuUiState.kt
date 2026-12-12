package com.negfeto4.wopgoq.presentation.menu

import com.negfeto4.wopgoq.domain.model.BoardName

data class MenuUiState(
    val bestScore: Int = 0,
    val boardsCleared: Int = 0,
    val nextBoard: Int = 1,
    val nextBoardName: BoardName = BoardName.FIRST_LIGHT,
    val heroSprite: Int = 1
)
