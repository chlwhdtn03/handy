package io.github.chlwhdtn03.handy

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private const val MacUiDensityScale = 0.9f
private const val MacUiFontScale = 0.9f
private val LightHandyColors = lightColorScheme(
    primary = Color(0xFF101010),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF2A2A2A),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFDFDFD),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF3F3F3),
    onSurfaceVariant = Color(0xFF666666),
    outline = Color(0xFFD9D9D9),
    error = Color(0xFFB23A48),
    errorContainer = Color(0xFFF6E5E8),
    onErrorContainer = Color(0xFF5D1520),
)

private val DarkHandyColors = darkColorScheme(
    primary = Color(0xFFF3F3F3),
    onPrimary = Color(0xFF101010),
    secondary = Color(0xFFD4D4D4),
    onSecondary = Color(0xFF101010),
    background = Color(0xFF0E0E0E),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF151515),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFFAAAAAA),
    outline = Color(0xFF3B3B3B),
    error = Color(0xFFFF9AA5),
    errorContainer = Color(0xFF4D1F27),
    onErrorContainer = Color(0xFFFFD9DE),
)

internal val AppShape = RoundedCornerShape(12.dp)
internal val CardShape = RoundedCornerShape(10.dp)
internal val ItemShape = RoundedCornerShape(8.dp)
internal val PillShape = RoundedCornerShape(999.dp)

@Composable
internal fun HandyTheme(content: @Composable () -> Unit) {
    val isMacOS = remember { getPlatform().name.startsWith("macOS") }
    val systemDensity = LocalDensity.current
    val appDensity = remember(systemDensity, isMacOS) {
        if (isMacOS) {
            Density(
                density = systemDensity.density * MacUiDensityScale,
                fontScale = systemDensity.fontScale * MacUiFontScale,
            )
        } else {
            systemDensity
        }
    }
    val colorScheme = if (isSystemInDarkTheme()) {
        DarkHandyColors
    } else {
        LightHandyColors
    }

    CompositionLocalProvider(LocalDensity provides appDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}

@Composable
internal fun PageBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
        ) {
            content()
        }
    }
}
