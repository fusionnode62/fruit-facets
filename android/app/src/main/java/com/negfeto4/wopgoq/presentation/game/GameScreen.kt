package com.negfeto4.wopgoq.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.di.ServiceLocator
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.SurfaceBrass
import com.negfeto4.wopgoq.core.theme.TableWood
import com.negfeto4.wopgoq.core.theme.TextPrimary
import com.negfeto4.wopgoq.core.ui.FacetBackground
import com.negfeto4.wopgoq.core.ui.FuseRow
import com.negfeto4.wopgoq.core.ui.PrimaryButton
import com.negfeto4.wopgoq.core.ui.ScreenHeader
import com.negfeto4.wopgoq.core.ui.SecondaryButton
import com.negfeto4.wopgoq.core.ui.formatScore
import com.negfeto4.wopgoq.core.ui.formatStreak
import com.negfeto4.wopgoq.domain.model.BoardResult
import com.negfeto4.wopgoq.presentation.app.boardNameLabel
import com.negfeto4.wopgoq.presentation.dialog.PauseDialog
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GameScreen(
    boardIndex: Int,
    round: Int,
    onFinished: (BoardResult) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(boardIndex, round) {
        viewModel.openBoard(boardIndex, round)
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { result -> onFinished(result) }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.pauseBoard() }
    }

    GameContent(
        state = state,
        onSelect = viewModel::select,
        onRoll = viewModel::roll,
        onFlip = viewModel::flipLamp,
        onSeal = viewModel::seal,
        onHold = { viewModel.setPaused(true) },
        onResume = { viewModel.setPaused(false) },
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onSelect: (Int) -> Unit,
    onRoll: (Int) -> Unit,
    onFlip: () -> Unit,
    onSeal: () -> Unit,
    onHold: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val shake = remember { Animatable(1f) }
    LaunchedEffect(state.shakeTick) {
        if (state.shakeTick > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 260, easing = LinearEasing)
            )
        }
    }
    val shakeOffset = sin(shake.value * 3f * PI.toFloat()) * 6f * (1f - shake.value)
    val animatedScore by animateIntAsState(
        targetValue = state.score,
        animationSpec = tween(300),
        label = "score"
    )
    val scoreText = formatScore(animatedScore)

    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = listOf(
                LacquerBlack.copy(alpha = 0.86f),
                TableWood.copy(alpha = 0.72f),
                LacquerBlack.copy(alpha = 0.95f)
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.board_label, state.boardIndex),
                subtitle = boardNameLabel(state.boardName),
                center = {
                    FuseRow(
                        remaining = state.fuses,
                        total = state.totalFuses,
                        description = stringResource(
                            R.string.cd_fuses,
                            state.fuses,
                            state.totalFuses
                        )
                    )
                },
                trailing = {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        painter = painterResource(R.drawable.icon_pause),
                        contentDescription = stringResource(R.string.cd_pause),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(onClick = onHold)
                    )
                }
            )

            InspectionTable(
                state = state,
                onSelect = onSelect,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp)
                    .graphicsLayer { translationX = shakeOffset.dp.toPx() }
            )

            ReadoutStrip(state = state, modifier = Modifier.padding(top = 10.dp))

            ControlBlock(
                state = state,
                onRoll = onRoll,
                onFlip = onFlip,
                onSeal = onSeal
            )
        }

        if (state.paused) {
            PauseDialog(onResume = onResume, onMenu = onMenu)
        }
    }
}

@Composable
private fun ReadoutStrip(state: GameUiState, modifier: Modifier = Modifier) {
    val total = state.pieces.size.coerceAtLeast(1)
    val rollsPill = stringResource(R.string.rolls_format, state.rollsUsed, state.optimalRolls)
    val streakPill = if (state.streak > 1f) {
        stringResource(R.string.streak_format, formatStreak(state.streak))
    } else {
        null
    }
    val piecePill = stringResource(
        R.string.piece_format,
        (state.sealedCount + 1).coerceAtMost(total),
        total
    )
    val seedPill = stringResource(R.string.seed_format, state.seed)
    val pills = listOfNotNull(rollsPill, streakPill, piecePill, seedPill)
    if (pills.size < 2 || !state.ready) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(SurfaceBrass.copy(alpha = 0.9f))
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        pills.forEach { pill ->
            Text(
                text = pill,
                style = MaterialTheme.typography.labelSmall,
                color = PaleGold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ControlBlock(
    state: GameUiState,
    onRoll: (Int) -> Unit,
    onFlip: () -> Unit,
    onSeal: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = SurfaceBrass.copy(alpha = 0.97f),
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val leftFirst = !state.leftHandBar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (leftFirst) {
                    SecondaryButton(
                        text = stringResource(R.string.roll_left),
                        onClick = { onRoll(-1) },
                        enabled = state.canRoll,
                        height = 54.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.roll_right),
                        onClick = { onRoll(1) },
                        enabled = state.canRoll,
                        height = 54.dp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    SecondaryButton(
                        text = stringResource(R.string.roll_right),
                        onClick = { onRoll(1) },
                        enabled = state.canRoll,
                        height = 54.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.roll_left),
                        onClick = { onRoll(-1) },
                        enabled = state.canRoll,
                        height = 54.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            SecondaryButton(
                text = stringResource(R.string.flip_lamp),
                onClick = onFlip,
                enabled = state.ready && !state.paused,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth()
            )
            PrimaryButton(
                text = stringResource(R.string.drop_seal),
                onClick = onSeal,
                enabled = state.canSeal,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
