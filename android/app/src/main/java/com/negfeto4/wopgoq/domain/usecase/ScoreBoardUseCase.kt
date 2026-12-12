package com.negfeto4.wopgoq.domain.usecase

import com.negfeto4.wopgoq.core.config.GameConfig
import com.negfeto4.wopgoq.domain.model.Grade

class ScoreBoardUseCase {

    fun sealScore(streak: Float): Int = (GameConfig.SEAL_SCORE * streak).toInt()

    fun raiseStreak(streak: Float): Float =
        (streak + GameConfig.STREAK_STEP).coerceAtMost(GameConfig.MAX_STREAK)

    fun gradeFor(rollsUsed: Int, optimalRolls: Int): Grade = when {
        rollsUsed <= optimalRolls + GameConfig.GOLD_SLACK -> Grade.GOLD
        rollsUsed <= optimalRolls + GameConfig.SILVER_SLACK -> Grade.SILVER
        else -> Grade.BRONZE
    }

    fun bonusFor(grade: Grade): Int = when (grade) {
        Grade.GOLD -> GameConfig.GOLD_BONUS
        Grade.SILVER -> GameConfig.SILVER_BONUS
        Grade.BRONZE -> GameConfig.BRONZE_BONUS
        Grade.NONE -> 0
    }
}
