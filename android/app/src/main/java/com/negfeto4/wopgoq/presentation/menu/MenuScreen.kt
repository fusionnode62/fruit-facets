package com.negfeto4.wopgoq.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.di.ServiceLocator
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.LampAzure
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.SurfaceBrass
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.FacetBackground
import com.negfeto4.wopgoq.core.ui.PrimaryButton
import com.negfeto4.wopgoq.core.ui.SecondaryButton
import com.negfeto4.wopgoq.core.ui.StatCard
import com.negfeto4.wopgoq.core.ui.formatScore
import com.negfeto4.wopgoq.core.ui.spriteResFor
import com.negfeto4.wopgoq.presentation.app.boardNameLabel

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by viewModel.state.collectAsStateWithLifecycle()
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refresh()
        entered = true
    }

    MenuContent(
        state = state,
        entered = entered,
        onPlay = onPlay,
        onLevels = onLevels,
        onRules = onRules,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    entered: Boolean,
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = listOf(
                LacquerBlack.copy(alpha = 0.24f),
                LacquerBlack.copy(alpha = 0.6f),
                LacquerBlack.copy(alpha = 0.95f)
            )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val warm = Path().apply {
                moveTo(size.width * 0.02f, size.height * 0.02f)
                lineTo(size.width * 0.26f, size.height * 0.0f)
                lineTo(size.width * 0.58f, size.height * 0.42f)
                lineTo(size.width * 0.2f, size.height * 0.46f)
                close()
            }
            val cold = Path().apply {
                moveTo(size.width * 0.98f, size.height * 0.02f)
                lineTo(size.width * 0.74f, size.height * 0.0f)
                lineTo(size.width * 0.42f, size.height * 0.42f)
                lineTo(size.width * 0.8f, size.height * 0.46f)
                close()
            }
            drawPath(
                path = warm,
                brush = Brush.verticalGradient(
                    listOf(RoyalGold.copy(alpha = 0.18f), RoyalGold.copy(alpha = 0f))
                )
            )
            drawPath(
                path = cold,
                brush = Brush.verticalGradient(
                    listOf(LampAzure.copy(alpha = 0.16f), LampAzure.copy(alpha = 0f))
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                        .size(104.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                        .size(196.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height * 0.74f)
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    RoyalGold.copy(alpha = 0.3f),
                                    RoyalGold.copy(alpha = 0.02f)
                                ),
                                center = center,
                                radius = radius
                            ),
                            topLeft = Offset(size.width * 0.06f, size.height * 0.6f),
                            size = androidx.compose.ui.geometry.Size(
                                size.width * 0.88f,
                                size.height * 0.3f
                            )
                        )
                        drawCircle(
                            color = PaleGold.copy(alpha = 0.3f),
                            radius = radius * 0.82f,
                            center = Offset(size.width / 2f, size.height / 2f),
                            style = Stroke(width = 1.4f)
                        )
                    }
                    Image(
                        painter = painterResource(spriteResFor(state.heroSprite)),
                        contentDescription = stringResource(R.string.cd_menu_hero),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(146.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(animationSpec = tween(320)) + slideInVertically(
                    animationSpec = tween(320),
                    initialOffsetY = { height -> height / 6 }
                ),
                modifier = Modifier.weight(0.46f)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = SurfaceBrass.copy(alpha = 0.96f),
                    shadowElevation = 18.dp,
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.3f))
                ) {
                    MenuSheet(
                        state = state,
                        onPlay = onPlay,
                        onLevels = onLevels,
                        onRules = onRules,
                        onSettings = onSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.brand_title),
            style = MaterialTheme.typography.headlineMedium,
            color = PaleGold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.menu_tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.bestScore > 0 && state.boardsCleared > 0) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_best_score),
                    value = formatScore(state.bestScore),
                    accent = RoyalGold,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_boards_cleared),
                    value = state.boardsCleared.toString(),
                    accent = LampAzure,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = LacquerBlack.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.3f))
        ) {
            Text(
                text = stringResource(
                    R.string.board_chip,
                    state.nextBoard,
                    boardNameLabel(state.nextBoardName)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = PaleGold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        PrimaryButton(
            text = stringResource(R.string.play),
            onClick = { onPlay(state.nextBoard) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.levels),
                onClick = onLevels,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(R.string.game_rules),
                onClick = onRules,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(R.string.settings),
                onClick = onSettings,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
