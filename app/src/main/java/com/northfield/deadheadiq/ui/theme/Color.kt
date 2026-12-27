package com.northfield.deadheadiq.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand & Tachometer Gauge Tokens
val SafetyAmberGauge = Color(0xFFD95D00)
val CabDaylightSlate = Color(0xFFF4F6F8)
val NightHighwayAsphalt = Color(0xFF0F1419)

// Light Theme Tokens (>= 4.5:1 WCAG AA verified)
val LightPrimary = Color(0xFFB34700)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFFDCC4)
val LightOnPrimaryContainer = Color(0xFF3B1400)

val LightSecondary = Color(0xFF1C6E8C)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFCBEAF7)
val LightOnSecondaryContainer = Color(0xFF072B3A)

val LightTertiary = Color(0xFF1B7A43)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFC8F3D7)
val LightOnTertiaryContainer = Color(0xFF052E16)

val LightError = Color(0xFFB91C1C)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF450A0A)

val LightSurface = CabDaylightSlate
val LightSurfaceLow = Color(0xFFFFFFFF)
val LightSurfaceContainer = Color(0xFFEAEFF3)
val LightSurfaceHigh = Color(0xFFDFE6EC)
val LightOnSurface = Color(0xFF0F1419)
val LightOnSurfaceVariant = Color(0xFF3D4956)
val LightOutline = Color(0xFF6B7987)

// Dark Theme Tokens (>= 4.5:1 WCAG AA verified)
val DarkPrimary = Color(0xFFFF8E3C)
val DarkOnPrimary = Color(0xFF240D00)
val DarkPrimaryContainer = Color(0xFF5C2600)
val DarkOnPrimaryContainer = Color(0xFFFFDCC4)

val DarkSecondary = Color(0xFF5AC2E8)
val DarkOnSecondary = Color(0xFF002433)
val DarkSecondaryContainer = Color(0xFF0D4357)
val DarkOnSecondaryContainer = Color(0xFFCBEAF7)

val DarkTertiary = Color(0xFF4ADE80)
val DarkOnTertiary = Color(0xFF052E16)
val DarkTertiaryContainer = Color(0xFF0E4429)
val DarkOnTertiaryContainer = Color(0xFFC8F3D7)

val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF3B0909)
val DarkErrorContainer = Color(0xFF5E1414)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

val DarkSurface = NightHighwayAsphalt
val DarkSurfaceLow = Color(0xFF161D24)
val DarkSurfaceContainer = Color(0xFF1C252E)
val DarkSurfaceHigh = Color(0xFF24303C)
val DarkOnSurface = Color(0xFFF1F5F8)
val DarkOnSurfaceVariant = Color(0xFFB3C0CC)
val DarkOutline = Color(0xFF7D8B99)

val DeadheadLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    outline = LightOutline,
)

val DeadheadDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
)
