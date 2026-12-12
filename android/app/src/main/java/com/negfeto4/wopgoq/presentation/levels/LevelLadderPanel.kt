package com.negfeto4.wopgoq.presentation.levels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.BrassPanel
import com.negfeto4.wopgoq.core.ui.FacetBackground
import com.negfeto4.wopgoq.core.ui.ScreenHeader
import com.negfeto4.wopgoq.core.ui.SecondaryButton
import com.negfeto4.wopgoq.core.ui.formatScore
import com.negfeto4.wopgoq.core.ui.spriteResFor
import com.negfeto4.wopgoq.domain.model.Grade
import com.negfeto4.wopgoq.presentation.app.boardNameLabel
import com.negfeto4.wopgoq.presentation.app.gradeColor
import com.negfeto4.wopgoq.presentation.app.gradeLabel
import com.negfeto4.wopgoq.presentation.app.lampModeLabel

@Composable
fun LevelLadderPanel(
    onBoard: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: LevelLadderViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = listOf(
                LacquerBlack.copy(alpha = 0.9f),
                LacquerBlack.copy(alpha = 0.82f),
                LacquerBlack.copy(alpha = 0.95f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.levels_title),
                trailing = {
                    SecondaryButton(
                        text = stringResource(R.string.menu),
                        onClick = onMenu,
                        iconPainter = painterResource(R.drawable.icon_home),
                        iconDescription = stringResource(R.string.cd_home)
                    )
                }
            )

            if (!state.sealedAny) {
                Text(
                    text = stringResource(R.string.levels_empty),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.rows, key = { row -> row.index }) { row ->
                    LevelRowCard(row = row, onBoard = onBoard)
                }
            }
        }
    }
}

@Composable
private fun LevelRowCard(row: LevelRow, onBoard: (Int) -> Unit) {
    BrassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = row.unlocked) { onBoard(row.index) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = gradeColor(row.grade).copy(alpha = if (row.unlocked) 0.6f else 0.2f),
                        radius = size.minDimension / 2f * 0.96f,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = 2f)
                    )
                }
                Image(
                    painter = painterResource(spriteResFor(row.spriteIndex)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.board_chip, row.index, boardNameLabel(row.name)),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (row.unlocked) PaleGold else TextMuted,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lampModeLabel(row.lampMode) +
                        " - " +
                        stringResource(R.string.pieces_format, row.pieces) +
                        " - " +
                        stringResource(
                            if (row.coupled) R.string.coupling_meshed else R.string.coupling_free
                        ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.size(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (row.unlocked) {
                        gradeLabel(row.grade)
                    } else {
                        stringResource(R.string.locked)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (row.unlocked) gradeColor(row.grade) else TextMuted
                )
                if (row.bestScore > 0 && row.grade != Grade.NONE) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatScore(row.bestScore),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
