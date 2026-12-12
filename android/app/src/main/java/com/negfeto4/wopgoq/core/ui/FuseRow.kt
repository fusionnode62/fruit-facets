package com.negfeto4.wopgoq.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.negfeto4.wopgoq.core.theme.DeadFuse
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.RoyalGold

@Composable
fun FuseRow(
    remaining: Int,
    total: Int,
    description: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics {
            stateDescription = description
            liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val lit = index < remaining
            Canvas(modifier = Modifier.size(14.dp)) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                if (lit) {
                    drawCircle(color = RoyalGold.copy(alpha = 0.22f), radius = radius, center = center)
                    drawCircle(color = RoyalGold, radius = radius * 0.62f, center = center)
                    drawCircle(
                        color = PaleGold,
                        radius = radius * 0.26f,
                        center = Offset(center.x - radius * 0.18f, center.y - radius * 0.18f)
                    )
                } else {
                    drawCircle(
                        color = DeadFuse,
                        radius = radius * 0.62f,
                        center = center,
                        style = Stroke(width = radius * 0.3f)
                    )
                    drawLine(
                        color = DeadFuse,
                        start = Offset(center.x - radius * 0.5f, center.y - radius * 0.5f),
                        end = Offset(center.x + radius * 0.5f, center.y + radius * 0.5f),
                        strokeWidth = radius * 0.26f
                    )
                }
            }
        }
    }
}
