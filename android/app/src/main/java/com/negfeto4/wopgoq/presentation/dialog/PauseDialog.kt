package com.negfeto4.wopgoq.presentation.dialog

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.negfeto4.wopgoq.R
import com.negfeto4.wopgoq.core.theme.PaleGold
import com.negfeto4.wopgoq.core.theme.SurfaceBrass
import com.negfeto4.wopgoq.core.theme.TextSecondary
import com.negfeto4.wopgoq.core.ui.PrimaryButton
import com.negfeto4.wopgoq.core.ui.SecondaryButton

@Composable
fun PauseDialog(
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        containerColor = SurfaceBrass,
        tonalElevation = 8.dp,
        title = {
            Text(
                text = stringResource(R.string.hold_title),
                style = MaterialTheme.typography.headlineMedium,
                color = PaleGold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.hold_body),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        },
        confirmButton = {
            PrimaryButton(
                text = stringResource(R.string.resume),
                onClick = onResume,
                height = 52.dp
            )
        },
        dismissButton = {
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                iconPainter = painterResource(R.drawable.icon_home),
                iconDescription = stringResource(R.string.cd_home)
            )
        }
    )
}
