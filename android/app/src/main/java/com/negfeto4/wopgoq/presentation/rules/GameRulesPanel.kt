package com.negfeto4.wopgoq.presentation.rules

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.LampAzure
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.BrassPanel
import com.negfeto4.wopgoq.core.ui.FacetBackground
import com.negfeto4.wopgoq.core.ui.ScreenHeader
import com.negfeto4.wopgoq.core.ui.SecondaryButton
import com.negfeto4.wopgoq.presentation.game.drawVeinOutline

@Composable
fun GameRulesPanel(onMenu: () -> Unit) {
    val steps = listOf(
        RuleStep(
            stringResource(R.string.rules_step_1_title),
            stringResource(R.string.rules_step_1_body),
            3,
            RoyalGold
        ),
        RuleStep(
            stringResource(R.string.rules_step_2_title),
            stringResource(R.string.rules_step_2_body),
            0,
            RoyalGold
        ),
        RuleStep(
            stringResource(R.string.rules_step_3_title),
            stringResource(R.string.rules_step_3_body),
            1,
            LampAzure
        ),
        RuleStep(
            stringResource(R.string.rules_step_4_title),
            stringResource(R.string.rules_step_4_body),
            2,
            PaleGold
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = listOf(
                LacquerBlack.copy(alpha = 0.92f),
                LacquerBlack.copy(alpha = 0.84f),
                LacquerBlack.copy(alpha = 0.96f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.rules_title),
                trailing = {
                    SecondaryButton(
                        text = stringResource(R.string.menu),
                        onClick = onMenu,
                        iconPainter = painterResource(R.drawable.icon_home),
                        iconDescription = stringResource(R.string.cd_home)
                    )
                }
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(steps) { index, step ->
                    RuleStepCard(index = index + 1, step = step)
                }
            }
        }
    }
}

private data class RuleStep(
    val title: String,
    val body: String,
    val outline: Int,
    val accent: Color
)

@Composable
private fun RuleStepCard(index: Int, step: RuleStep) {
    BrassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                LacquerBlack.copy(alpha = 0.4f),
                                LacquerBlack.copy(alpha = 0.78f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(58.dp)) {
                    drawVeinOutline(
                        kind = step.outline,
                        color = step.accent,
                        strokeWidth = 2.4f,
                        dashed = false
                    )
                }
            }
            Spacer(modifier = Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = index.toString() + " - " + step.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = step.accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = step.body,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
