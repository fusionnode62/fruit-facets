package com.negfeto4.wopgoq.presentation.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.theme.BronzeWarm
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.SilverCool
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.domain.model.BoardName
import com.negfeto4.wopgoq.domain.model.Grade
import com.negfeto4.wopgoq.domain.model.LampMode

@Composable
fun boardNameLabel(name: BoardName): String = stringResource(
    when (name) {
        BoardName.FIRST_LIGHT -> R.string.board_first_light
        BoardName.WARM_RAY -> R.string.board_warm_ray
        BoardName.COLD_RAY -> R.string.board_cold_ray
        BoardName.SECOND_VIEW -> R.string.board_second_view
        BoardName.BOTH_LAMPS -> R.string.board_both_lamps
        BoardName.TWIN_PLATES -> R.string.board_twin_plates
        BoardName.COUPLED_PAIR -> R.string.board_coupled_pair
        BoardName.ROYAL_BENCH -> R.string.board_royal_bench
        BoardName.ROYAL_ROTATION -> R.string.board_royal_rotation
    }
)

@Composable
fun lampModeLabel(mode: LampMode): String = stringResource(
    when (mode) {
        LampMode.A_ONLY -> R.string.lamp_mode_a
        LampMode.B_ONLY -> R.string.lamp_mode_b
        LampMode.BOTH -> R.string.lamp_mode_both
    }
)

@Composable
fun gradeLabel(grade: Grade): String = stringResource(
    when (grade) {
        Grade.GOLD -> R.string.grade_gold
        Grade.SILVER -> R.string.grade_silver
        Grade.BRONZE -> R.string.grade_bronze
        Grade.NONE -> R.string.grade_none
    }
)

@Composable
fun veinLabel(kind: Int): String = stringResource(
    when (kind) {
        0 -> R.string.vein_rib
        1 -> R.string.vein_star
        2 -> R.string.vein_wave
        else -> R.string.vein_core
    }
)

fun gradeColor(grade: Grade): Color = when (grade) {
    Grade.GOLD -> RoyalGold
    Grade.SILVER -> SilverCool
    Grade.BRONZE -> BronzeWarm
    Grade.NONE -> TextMuted
}
