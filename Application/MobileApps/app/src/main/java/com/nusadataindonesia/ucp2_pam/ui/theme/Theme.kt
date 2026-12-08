package com.nusadataindonesia.ucp2_pam.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TernakShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun Ucp2PAMTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ternakColorScheme(),
        typography = TernakTypography,
        shapes = TernakShapes,
        content = content,
    )
}
