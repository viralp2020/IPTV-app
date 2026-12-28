package com.iptv.ui.theme

import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.iptv.ui.theme.IPTVColors

@Composable
fun IPTVTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = Colors(
        primary = Color(IPTVColors.Primary),
        primaryVariant = Color(IPTVColors.PrimaryVariant),
        secondary = Color(IPTVColors.Accent),
        secondaryVariant = Color(IPTVColors.Accent),
        background = Color(IPTVColors.Background),
        surface = Color(IPTVColors.Surface),
        onPrimary = Color(IPTVColors.OnPrimary),
        onSecondary = Color(IPTVColors.OnPrimary),
        onBackground = Color(IPTVColors.OnBackground),
        onSurface = Color(IPTVColors.OnSurface),
        error = Color(IPTVColors.PrimaryVariant),
        onError = Color(IPTVColors.OnPrimary),
        isLight = false,
    )
    MaterialTheme(
        content = content,
        colors = colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes
    )
}
