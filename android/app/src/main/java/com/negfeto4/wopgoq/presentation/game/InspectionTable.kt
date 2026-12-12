package com.negfeto4.wopgoq.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.theme.LampAzure
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.SurfaceBrass
import com.negfeto4.wopgoq.core.theme.TableWood
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.domain.model.LampMode

@Composable
fun InspectionTable(
    state: GameUiState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val piece = state.selectedPiece
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProjectionPanel(
                label = stringResource(R.string.lamp_a),
                accent = RoyalGold,
                targetOutline = piece?.targetA ?: 0,
                liveOutline = piece?.liveA ?: 0,
                shuttered = state.lampMode == LampMode.B_ONLY,
                dimmed = !state.lampView.showsA(),
                showTags = state.facetTags,
                modifier = Modifier.weight(1f)
            )
            ProjectionPanel(
                label = stringResource(R.string.lamp_b),
                accent = LampAzure,
                targetOutline = piece?.targetB ?: 0,
                liveOutline = piece?.liveB ?: 0,
                shuttered = state.lampMode == LampMode.A_ONLY,
                dimmed = !state.lampView.showsB(),
                showTags = state.facetTags,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val frame = 12.dp
            val gap = 12.dp
            val columns = state.pieces.size.coerceAtLeast(1)
            val available = (maxWidth - 32.dp).coerceAtMost(380.dp)
            val ceiling = when (columns) {
                1 -> 212.dp
                2 -> 148.dp
                else -> 112.dp
            }
            val raw = (available - frame * 2 - gap * (columns - 1)) / columns
            val disc = if (raw < ceiling) raw else ceiling
            val plateWidth = disc * columns + gap * (columns - 1) + frame * 2
            val plateHeight = disc + frame * 2

            Surface(
                modifier = Modifier
                    .width(plateWidth)
                    .height(plateHeight),
                shape = RoundedCornerShape(14.dp),
                color = TableWood.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, RoyalGold.copy(alpha = 0.3f)),
                shadowElevation = 10.dp
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    TableWood,
                                    SurfaceBrass
                                )
                            )
                        )
                        .padding(frame),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        state.pieces.forEach { current ->
                            TurntableDisc(
                                piece = current,
                                selected = current.id == state.selected,
                                size = disc,
                                onClick = { onSelect(current.id) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.control_hint),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )
    }
}
