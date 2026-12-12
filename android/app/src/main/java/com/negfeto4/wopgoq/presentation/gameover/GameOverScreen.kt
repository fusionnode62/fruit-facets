package com.negfeto4.wopgoq.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.di.ServiceLocator
import com.negfeto4.wopgoq.core.theme.FuseRed
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.LampAzure
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.TableWood
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.FacetBackground
import com.negfeto4.wopgoq.core.ui.PrimaryButton
import com.negfeto4.wopgoq.core.ui.SecondaryButton
import com.negfeto4.wopgoq.core.ui.StatCard
import com.negfeto4.wopgoq.core.ui.formatScore
import com.negfeto4.wopgoq.core.ui.formatStreak
import com.negfeto4.wopgoq.domain.model.BoardResult
import com.negfeto4.wopgoq.presentation.app.boardNameLabel
import com.negfeto4.wopgoq.presentation.app.gradeColor
import com.negfeto4.wopgoq.presentation.app.gradeLabel

@Composable
fun GameOverScreen(
    result: BoardResult,
    onNextBoard: () -> Unit,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by viewModel.state.collectAsStateWithLifecycle()
    var stamped by remember { mutableStateOf(false) }

    LaunchedEffect(result) {
        viewModel.refresh()
        stamped = true
    }

    val accent = gradeColor(result.grade)

    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = if (result.win) {
                listOf(
                    TableWood.copy(alpha = 0.82f),
                    LacquerBlack.copy(alpha = 0.9f),
                    LacquerBlack.copy(alpha = 0.97f)
                )
            } else {
                listOf(
                    FuseRed.copy(alpha = 0.22f),
                    LacquerBlack.copy(alpha = 0.9f),
                    LacquerBlack.copy(alpha = 0.97f)
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.board_chip, result.boardIndex, boardNameLabel(result.boardName)),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(if (result.win) R.string.result_win else R.string.result_lose),
                style = MaterialTheme.typography.headlineMedium,
                color = if (result.win) PaleGold else FuseRed,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            AnimatedVisibility(
                visible = stamped,
                enter = fadeIn(animationSpec = tween(260)) + scaleIn(
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    initialScale = 1.3f
                )
            ) {
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = accent.copy(alpha = if (result.win) 0.9f else 0.35f),
                            radius = radius * 0.86f,
                            center = center
                        )
                        drawCircle(
                            color = LacquerBlack.copy(alpha = 0.6f),
                            radius = radius * 0.62f,
                            center = center,
                            style = Stroke(width = radius * 0.1f)
                        )
                        repeat(16) { spike ->
                            rotate(degrees = spike * 22.5f, pivot = center) {
                                drawLine(
                                    color = LacquerBlack.copy(alpha = 0.45f),
                                    start = Offset(center.x, center.y - radius * 0.86f),
                                    end = Offset(center.x, center.y - radius * 0.68f),
                                    strokeWidth = radius * 0.12f
                                )
                            }
                        }
                        drawCircle(
                            color = accent,
                            radius = radius * 0.97f,
                            center = center,
                            style = Stroke(width = 2.4f)
                        )
                    }
                    Text(
                        text = gradeLabel(result.grade),
                        style = MaterialTheme.typography.labelSmall,
                        color = LacquerBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_score),
                    value = formatScore(result.score),
                    accent = RoyalGold,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_rolls_used),
                    value = result.rollsUsed.toString(),
                    accent = LampAzure,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_best_streak),
                    value = formatStreak(result.bestStreak),
                    accent = PaleGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.best_score_format, formatScore(state.bestScore)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                if (result.newBest) {
                    Spacer(modifier = Modifier.size(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LacquerBlack.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = stringResource(R.string.new_best),
                            style = MaterialTheme.typography.labelSmall,
                            color = PaleGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (result.win) {
                PrimaryButton(
                    text = stringResource(R.string.next_board),
                    onClick = onNextBoard,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton(
                    text = stringResource(R.string.play_again),
                    onClick = onPlayAgain,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.play_again),
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                iconPainter = painterResource(R.drawable.icon_home),
                iconDescription = stringResource(R.string.cd_home),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
