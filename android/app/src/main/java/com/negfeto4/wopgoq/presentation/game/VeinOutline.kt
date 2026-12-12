package com.negfeto4.wopgoq.presentation.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

fun DrawScope.drawVeinOutline(
    kind: Int,
    color: Color,
    strokeWidth: Float,
    dashed: Boolean
) {
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val radius = size.minDimension / 2f * 0.78f
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(9f, 7f)) else null
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, pathEffect = effect)

    when (kind) {
        0 -> {
            for (step in -2..2) {
                val y = centerY + step * radius * 0.36f
                val dy = y - centerY
                val half = sqrt((radius * radius - dy * dy).coerceAtLeast(0f))
                if (half <= 1f) continue
                drawLine(
                    color = color,
                    start = Offset(centerX - half, y),
                    end = Offset(centerX + half, y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                    pathEffect = effect
                )
            }
        }

        1 -> {
            for (step in 0 until 8) {
                val angle = step * PI.toFloat() / 4f
                drawLine(
                    color = color,
                    start = Offset(
                        centerX + cos(angle) * radius * 0.22f,
                        centerY + sin(angle) * radius * 0.22f
                    ),
                    end = Offset(
                        centerX + cos(angle) * radius,
                        centerY + sin(angle) * radius
                    ),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                    pathEffect = effect
                )
            }
        }

        2 -> {
            val path = Path()
            var x = centerX - radius
            path.moveTo(x, centerY)
            while (x <= centerX + radius) {
                val phase = (x - centerX) / radius * PI.toFloat() * 2f
                path.lineTo(x, centerY + sin(phase) * radius * 0.46f)
                x += 2f
            }
            drawPath(path = path, color = color, style = stroke)
        }

        else -> {
            for (step in 1..3) {
                drawCircle(
                    color = color,
                    radius = radius * step / 3f,
                    center = Offset(centerX, centerY),
                    style = stroke
                )
            }
        }
    }
}
