package com.negfeto4.wopgoq.domain.model

data class BoardResult(
    val boardIndex: Int,
    val boardName: BoardName,
    val win: Boolean,
    val score: Int,
    val grade: Grade,
    val rollsUsed: Int,
    val optimalRolls: Int,
    val bestStreak: Float,
    val newBest: Boolean
)
