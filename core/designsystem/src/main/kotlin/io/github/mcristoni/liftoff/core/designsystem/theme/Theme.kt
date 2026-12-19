package io.github.mcristoni.liftoff.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.time.Clock

private val DarkColors = darkColorScheme(
    primary = Nebula,
    onPrimary = DeepSpace,
    secondary = Burn,
    onSecondary = DeepSpace,
    background = DeepSpace,
    onBackground = Starlight,
    surface = DeepSpace,
    onSurface = Starlight,
    surfaceContainer = Orbit,
    surfaceContainerHigh = OrbitHigh,
    surfaceVariant = OrbitHigh,
    onSurfaceVariant = Dust,
    error = Alert,
)

private val LightColors = lightColorScheme(
    primary = NebulaDark,
    onPrimary = Paper,
    secondary = BurnDark,
    onSecondary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = Slate,
    error = AlertDark,
)

/**
 * Source of "now" for relative dates. Screens read it instead of calling the
 * system clock so that previews and screenshot tests are deterministic.
 */
val LocalClock = staticCompositionLocalOf<Clock> { Clock.systemDefaultZone() }

@Composable
fun LiftoffTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = LiftoffTypography,
        content = content,
    )
}
