package com.negfeto4.wopgoq.presentation.game

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.SurfaceRaised
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.presentation.app.veinLabel

@Composable
fun ProjectionPanel(
    label: String,
    accent: Color,
    targetOutline: Int,
    liveOutline: Int,
    shuttered: Boolean,
    dimmed: Boolean,
    showTags: Boolean,
    modifier: Modifier = Modifier
) {
    val description = stringResource(
        R.string.cd_projection,
        label,
        veinLabel(liveOutline),
        veinLabel(targetOutline)
    )
    Surface(
        modifier = modifier.semantics { contentDescription = description },
        shape = RoundedCornerShape(12.dp),
        color = SurfaceRaised.copy(alpha = if (dimmed) 0.5f else 0.93f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (dimmed) 0.18f else 0.48f)),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (dimmed) TextMuted else accent
                )
                if (shuttered) {
                    Text(
                        text = stringResource(R.string.shuttered),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (shuttered) {
                ShutterFace(modifier = Modifier.weight(1f))
            } else {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlineCell(
                        caption = stringResource(R.string.target_tag),
                        kind = targetOutline,
                        color = accent.copy(alpha = if (dimmed) 0.25f else 0.6f),
                        dashed = true,
                        showTags = showTags,
                        modifier = Modifier.weight(1f)
                    )
                    OutlineCell(
                        caption = stringResource(R.string.live_tag),
                        kind = liveOutline,
                        color = if (dimmed) accent.copy(alpha = 0.3f) else accent,
                        dashed = false,
                        showTags = showTags,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OutlineCell(
    caption: String,
    kind: Int,
    color: Color,
    dashed: Boolean,
    showTags: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            LacquerBlack.copy(alpha = 0.35f),
                            LacquerBlack.copy(alpha = 0.75f)
                        )
                    ),
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(
                targetState = kind,
                animationSpec = tween(160),
                label = "outline"
            ) { current ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawVeinOutline(
                        kind = current,
                        color = color,
                        strokeWidth = if (dashed) 1.6f else 2.6f,
                        dashed = dashed
                    )
                }
            }
        }
        Text(
            text = if (showTags) caption + " " + veinLabel(kind) else caption,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun ShutterFace(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth()) {
        val step = size.height / 6f
        for (index in 0 until 6) {
            drawLine(
                color = TextMuted.copy(alpha = 0.55f),
                start = Offset(size.width * 0.08f, step * index + step / 2f),
                end = Offset(size.width * 0.92f, step * index + step / 2f),
                strokeWidth = step * 0.46f
            )
        }
        drawCircle(
            color = TextMuted.copy(alpha = 0.7f),
            radius = size.minDimension * 0.12f,
            center = Offset(size.width / 2f, size.height / 2f),
            style = Stroke(width = 2f)
        )
    }
}
