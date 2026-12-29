package com.iptv.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Shapes
import androidx.compose.material.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iptv.ui.theme.IPTVColors

@Composable
fun IPTVTheme(content: @Composable () -> Unit) {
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

    val typography = Typography(
        h1 = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color(IPTVColors.OnBackground)),
        h2 = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(IPTVColors.OnBackground)),
        h3 = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(IPTVColors.OnBackground)),
        h4 = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(IPTVColors.OnBackground)),
        subtitle1 = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color(IPTVColors.OnBackground)),
        body1 = TextStyle(fontSize = 16.sp, color = Color(IPTVColors.OnBackground)),
        body2 = TextStyle(fontSize = 14.sp, color = Color(IPTVColors.TextSecondary)),
        caption = TextStyle(fontSize = 12.sp, color = Color(IPTVColors.TextSecondary)),
        button = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(IPTVColors.OnPrimary)),
        overline = TextStyle(fontSize = 10.sp, color = Color(IPTVColors.TextSecondary)),
    )

    val shapes = Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
    )

    MaterialTheme(
        content = content,
        colors = colorScheme,
        typography = typography,
        shapes = shapes
    )
}
