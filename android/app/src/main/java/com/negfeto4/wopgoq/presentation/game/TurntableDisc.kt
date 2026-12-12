package com.negfeto4.wopgoq.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.config.GameConfig
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.SurfaceRaised
import com.negfeto4.wopgoq.core.theme.TableWood
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.core.ui.spriteResFor

@Composable
fun TurntableDisc(
    piece: PieceUi,
    selected: Boolean,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val angle by animateFloatAsState(
        targetValue = piece.detent * GameConfig.DEGREES_PER_DETENT,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "discAngle"
    )
    val stateLabel = if (piece.isSealed) {
        stringResource(R.string.cd_sealed)
    } else {
        stringResource(R.string.cd_selected)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .semantics { stateDescription = stateLabel }
            .clickable(enabled = !piece.isSealed, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(
                brush = Brush.linearGradient(
                    listOf(
                        SurfaceRaised,
                        TableWood,
                        LacquerBlack
                    )
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = RoyalGold.copy(alpha = if (selected) 0.85f else 0.35f),
                radius = radius * 0.97f,
                center = center,
                style = Stroke(width = if (selected) 2.4.dp.toPx() else 1.2.dp.toPx())
            )
            for (tick in 0 until GameConfig.DETENTS) {
                rotate(degrees = tick * GameConfig.DEGREES_PER_DETENT + angle, pivot = center) {
                    drawLine(
                        color = PaleGold.copy(alpha = 0.3f),
                        start = Offset(center.x, center.y - radius * 0.88f),
                        end = Offset(center.x, center.y - radius * 0.78f),
                        strokeWidth = 1.6f
                    )
                }
            }
            rotate(degrees = angle, pivot = center) {
                drawLine(
                    color = RoyalGold,
                    start = Offset(center.x, center.y - radius * 0.95f),
                    end = Offset(center.x, center.y - radius * 0.68f),
                    strokeWidth = 3.4f
                )
            }
            drawCircle(
                color = LacquerBlack.copy(alpha = 0.55f),
                radius = radius * 0.66f,
                center = center
            )
            if (selected) {
                drawCircle(
                    color = RoyalGold.copy(alpha = 0.16f),
                    radius = radius * 0.72f,
                    center = center
                )
            }
        }

        Image(
            painter = painterResource(spriteResFor(piece.spriteIndex)),
            contentDescription = stringResource(R.string.cd_disc),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.56f)
                .graphicsLayer {
                    rotationZ = angle
                    alpha = if (piece.isSealed) 0.82f else 1f
                }
        )

        if (piece.isSealed) {
            Canvas(modifier = Modifier.size(size * 0.34f)) {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                drawCircle(color = RoyalGold.copy(alpha = 0.92f), radius = radius, center = center)
                drawCircle(
                    color = TableWood,
                    radius = radius * 0.72f,
                    center = center,
                    style = Stroke(width = radius * 0.16f)
                )
                for (spike in 0 until 8) {
                    rotate(degrees = spike * 45f, pivot = center) {
                        drawLine(
                            color = TableWood.copy(alpha = 0.8f),
                            start = Offset(center.x, center.y - radius * 0.56f),
                            end = Offset(center.x, center.y - radius * 0.24f),
                            strokeWidth = radius * 0.14f
                        )
                    }
                }
            }
        }

        if (!piece.isSealed && piece.partnerDir != 0) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                drawCircle(
                    color = TextMuted.copy(alpha = 0.5f),
                    radius = radius * 0.5f,
                    center = Offset(center.x, center.y + radius * 0.62f),
                    style = Stroke(width = 1.4f)
                )
            }
        }
    }
}
