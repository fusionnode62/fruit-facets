package com.negfeto4.wopgoq.presentation.settings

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.di.ServiceLocator
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.RoyalGold
import com.negfeto4.wopgoq.core.theme.SurfaceRaised
import com.negfeto4.wopgoq.core.theme.TextMuted
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.BrassPanel
import com.negfeto4.wopgoq.core.ui.FacetBackground
import com.negfeto4.wopgoq.core.ui.ScreenHeader
import com.negfeto4.wopgoq.core.ui.SecondaryButton

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FacetBackground(
            overlay = listOf(
                LacquerBlack.copy(alpha = 0.93f),
                LacquerBlack.copy(alpha = 0.85f),
                LacquerBlack.copy(alpha = 0.96f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                trailing = {
                    SecondaryButton(
                        text = stringResource(R.string.menu),
                        onClick = onMenu,
                        iconPainter = painterResource(R.drawable.icon_home),
                        iconDescription = stringResource(R.string.cd_home)
                    )
                }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingRow(
                    title = stringResource(R.string.setting_facet_tags),
                    body = stringResource(R.string.setting_facet_tags_body),
                    checked = state.facetTags,
                    onToggle = viewModel::toggleFacetTags
                )
                SettingRow(
                    title = stringResource(R.string.setting_left_hand),
                    body = stringResource(R.string.setting_left_hand_body),
                    checked = state.leftHandBar,
                    onToggle = viewModel::toggleLeftHandBar
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    body: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val stateLabel = if (checked) {
        stringResource(R.string.cd_setting_on)
    } else {
        stringResource(R.string.cd_setting_off)
    }
    BrassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PaleGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        if (checked) R.string.setting_on else R.string.setting_off
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (checked) RoyalGold else TextMuted
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                modifier = Modifier.semantics { stateDescription = stateLabel },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = LacquerBlack,
                    checkedTrackColor = RoyalGold,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = SurfaceRaised
                )
            )
        }
    }
}
