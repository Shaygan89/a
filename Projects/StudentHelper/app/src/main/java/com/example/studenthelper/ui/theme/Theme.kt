package com.example.studenthelper.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF765B40),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF1DFCC),
    onPrimaryContainer = Color(0xFF28190B),
    secondary = Color(0xFF6B5D4F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE0D2),
    onSecondaryContainer = Color(0xFF251A10),
    tertiary = Color(0xFF745B52),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF2DED7),
    onTertiaryContainer = Color(0xFF2B1712),
    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF201A15),
    surface = Color(0xFFFAF7F2),
    onSurface = Color(0xFF201A15),
    surfaceVariant = Color(0xFFECE5DD),
    surfaceContainerLow = Color(0xFFF4F1EC),
    onSurfaceVariant = Color(0xFF4D453D),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD9B995),
    onPrimary = Color(0xFF402D18),
    primaryContainer = Color(0xFF5B432C),
    onPrimaryContainer = Color(0xFFF1DFCC),
    secondary = Color(0xFFD6C3AE),
    secondaryContainer = Color(0xFF504336),
    onSecondaryContainer = Color(0xFFEDE0D2),
    tertiary = Color(0xFFDABDB2),
    tertiaryContainer = Color(0xFF563F37),
    onTertiaryContainer = Color(0xFFF2DED7),
    background = Color(0xFF191410),
    onBackground = Color(0xFFEAE1D8),
    surface = Color(0xFF191410),
    onSurface = Color(0xFFEAE1D8),
    surfaceVariant = Color(0xFF494139),
    surfaceContainerLow = Color(0xFF25211D),
    onSurfaceVariant = Color(0xFFD0C4B8),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun StudentHelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val colors = if (darkTheme) DarkColors else LightColors

    if (!view.isInEditMode) {
        // System-bar styling is static for the current theme. DisposableEffect
        // avoids repeating Window/insets-controller calls on ordinary recompositions.
        DisposableEffect(view, darkTheme, colors.background) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colors.background.toArgb()
                window.navigationBarColor = colors.background.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
            onDispose { }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
