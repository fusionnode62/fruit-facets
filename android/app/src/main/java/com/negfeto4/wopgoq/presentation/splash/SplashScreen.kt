package com.negfeto4.wopgoq.presentation.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.negfeto4.wopgoq.core.theme.SurfaceRaised
import com.negfeto4.wopgoq.core.theme.TableWood
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.FacetBackground

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val viewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val finished by viewModel.finished.collectAsStateWithLifecycle()
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }
    LaunchedEffect(Unit) {
        revealed = true
    }

    val transition = rememberInfiniteTransition(label = "lamps")
    val sweep by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep"
    )
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = listOf(
                LacquerBlack.copy(alpha = 0.95f),
                TableWood.copy(alpha = 0.92f),
                LacquerBlack.copy(alpha = 0.97f)
            )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val warm = Path().apply {
                moveTo(size.width * 0.04f, 0f)
                lineTo(size.width * 0.3f, 0f)
                lineTo(size.width * 0.62f, size.height * 0.52f)
                lineTo(size.width * 0.24f, size.height * 0.56f)
                close()
            }
            val cold = Path().apply {
                moveTo(size.width * 0.96f, 0f)
                lineTo(size.width * 0.7f, 0f)
                lineTo(size.width * 0.38f, size.height * 0.52f)
                lineTo(size.width * 0.76f, size.height * 0.56f)
                close()
            }
            rotate(degrees = sweep, pivot = Offset(size.width * 0.16f, 0f)) {
                drawPath(
                    path = warm,
                    brush = Brush.verticalGradient(
                        listOf(RoyalGold.copy(alpha = 0.2f), RoyalGold.copy(alpha = 0f))
                    )
                )
            }
            rotate(degrees = -sweep, pivot = Offset(size.width * 0.84f, 0f)) {
                drawPath(
                    path = cold,
                    brush = Brush.verticalGradient(
                        listOf(LampAzure.copy(alpha = 0.17f), LampAzure.copy(alpha = 0f))
                    )
                )
            }
            repeat(12) { index ->
                val fx = ((index * 37) % 100) / 100f
                val fy = ((index * 59) % 100) / 100f
                val pulse = (shimmer + index / 12f) % 1f
                drawCircle(
                    color = PaleGold.copy(alpha = 0.04f + 0.09f * pulse),
                    radius = size.minDimension * (0.004f + 0.003f * pulse),
                    center = Offset(size.width * fx, size.height * (0.12f + 0.6f * fy))
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.3f))

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(animationSpec = tween(420)) + scaleIn(
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 320f),
                    initialScale = 0.84f
                )
            ) {
                Box(
                    modifier = Modifier.size(188.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = SurfaceRaised.copy(alpha = 0.55f),
                            radius = radius * 0.94f,
                            center = center
                        )
                        drawCircle(
                            color = RoyalGold,
                            radius = radius * 0.94f,
                            center = center,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = PaleGold.copy(alpha = 0.22f),
                            radius = radius * 0.78f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(126.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.displaySmall,
                color = PaleGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(30.dp))
            LinearProgressIndicator(
                modifier = Modifier.width(160.dp),
                color = RoyalGold,
                trackColor = SurfaceRaised
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loader_caption),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.weight(0.42f))
        }
    }
}
