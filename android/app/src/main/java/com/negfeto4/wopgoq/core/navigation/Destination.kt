package com.negfeto4.wopgoq.core.navigation

import com.negfeto4.wopgoq.domain.model.BoardResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val boardIndex: Int, val round: Int) : Screen
    data class GameOver(val result: BoardResult) : Screen
    data object Levels : Screen
    data object Rules : Screen
    data object Settings : Screen
}
