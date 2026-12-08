package com.nusadataindonesia.ucp2_pam.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.nusadataindonesia.ucp2_pam.R

/** Tema terang Stitch; dynamic color sengaja tidak dipakai agar palet konsisten. */
@Composable
fun ternakColorScheme(): ColorScheme = lightColorScheme(
    primary = colorResource(R.color.ternak_primary),
    onPrimary = colorResource(R.color.ternak_on_primary),
    primaryContainer = colorResource(R.color.ternak_primary_container),
    onPrimaryContainer = colorResource(R.color.ternak_on_primary_container),
    secondaryContainer = colorResource(R.color.ternak_secondary_container),
    onSecondaryContainer = colorResource(R.color.ternak_on_secondary_container),
    background = colorResource(R.color.ternak_background),
    onBackground = colorResource(R.color.ternak_on_background),
    surface = colorResource(R.color.ternak_surface),
    onSurface = colorResource(R.color.ternak_on_surface),
    surfaceVariant = colorResource(R.color.ternak_surface_variant),
    onSurfaceVariant = colorResource(R.color.ternak_on_surface_variant),
    outline = colorResource(R.color.ternak_outline),
    outlineVariant = colorResource(R.color.ternak_outline_variant),
    error = colorResource(R.color.ternak_error),
    onError = colorResource(R.color.ternak_on_error),
    errorContainer = colorResource(R.color.ternak_error_container),
    onErrorContainer = colorResource(R.color.ternak_on_error_container),
    inverseSurface = colorResource(R.color.ternak_inverse_surface),
    inverseOnSurface = colorResource(R.color.ternak_inverse_on_surface),
    scrim = colorResource(R.color.ternak_scrim),
)
