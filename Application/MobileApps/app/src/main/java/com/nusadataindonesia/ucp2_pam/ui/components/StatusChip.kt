package com.nusadataindonesia.ucp2_pam.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.ui.theme.AppRadius
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun statusLabel(status: StatusTernak): String = stringResource(
    when (status) {
        StatusTernak.TERSEDIA -> R.string.status_tersedia
        StatusTernak.TERJUAL -> R.string.status_terjual
    },
)

@Composable
fun StatusChip(status: StatusTernak, modifier: Modifier = Modifier) {
    val container = when (status) {
        StatusTernak.TERSEDIA -> MaterialTheme.colorScheme.primaryContainer
        StatusTernak.TERJUAL -> MaterialTheme.colorScheme.secondaryContainer
    }
    val content = when (status) {
        StatusTernak.TERSEDIA -> MaterialTheme.colorScheme.onPrimaryContainer
        StatusTernak.TERJUAL -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(AppRadius.full),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = statusLabel(status),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = AppSpacing.grid3, vertical = 2.dp),
            maxLines = 1,
            softWrap = false,
        )
    }
}
