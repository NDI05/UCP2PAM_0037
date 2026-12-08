package com.nusadataindonesia.ucp2_pam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.domain.TernakFormatters
import com.nusadataindonesia.ucp2_pam.ui.theme.AppRadius
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogCard(
    hewan: Hewan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fontScale = LocalDensity.current.fontScale
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadius.medium),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = stringResource(R.string.catalog_open_detail, hewan.nama),
                    onClick = onClick,
                )
                .semantics(mergeDescendants = true) { }
                .padding(AppSpacing.grid4),
            verticalAlignment = Alignment.Top,
        ) {
            val iconBackground = if (hewan.status == StatusTernak.TERSEDIA) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
            val iconTint = if (hewan.status == StatusTernak.TERSEDIA) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
            Surface(
                shape = RoundedCornerShape(AppRadius.small),
                color = iconBackground,
                contentColor = iconTint,
            ) {
                Box(
                    modifier = Modifier.size(AppSizes.cardIcon),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pets),
                        contentDescription = null,
                        modifier = Modifier.size(AppSizes.icon),
                        tint = iconTint,
                    )
                }
            }
            Spacer(Modifier.width(AppSpacing.grid3))
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val stacked = maxWidth < 220.dp || fontScale > 1.15f || hewan.nama.length > 16
                if (stacked) {
                    Column {
                        NameAndType(hewan)
                        Spacer(Modifier.height(AppSpacing.grid2))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.grid2),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.grid1),
                        ) {
                            PriceText(hewan)
                            StatusChip(hewan.status)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            NameAndType(hewan)
                        }
                        Spacer(Modifier.width(AppSpacing.grid3))
                        Column(horizontalAlignment = Alignment.End) {
                            PriceText(hewan)
                            Spacer(Modifier.height(AppSpacing.grid1))
                            StatusChip(hewan.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NameAndType(hewan: Hewan) {
    Column {
        Text(
            text = hewan.nama,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = hewan.jenis,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PriceText(hewan: Hewan) {
    Text(
        text = TernakFormatters.formatRupiah(
            hewan.harga,
            stringResource(R.string.currency_prefix),
        ),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
