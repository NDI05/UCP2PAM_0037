package com.nusadataindonesia.ucp2_pam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nusadataindonesia.ucp2_pam.R
import com.nusadataindonesia.ucp2_pam.ui.theme.AppRadius
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSizes
import com.nusadataindonesia.ucp2_pam.ui.theme.AppSpacing

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    iconRes: Int = R.drawable.ic_error,
    emphasized: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadius.medium),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.grid3),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(AppSizes.icon),
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.width(AppSpacing.grid3))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (emphasized) FontWeight.Medium else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}
