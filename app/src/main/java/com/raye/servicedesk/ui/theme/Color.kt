package com.raye.servicedesk.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.raye.servicedesk.domain.model.ThemePreset

@Immutable
data class SemanticColors(
    val needsMe: Color,
    val onNeedsMe: Color,
    val needsMeContainer: Color,
    val onNeedsMeContainer: Color,
    val waiting: Color,
    val onWaiting: Color,
    val waitingContainer: Color,
    val onWaitingContainer: Color,
    val workshop: Color,
    val onWorkshop: Color,
    val workshopContainer: Color,
    val onWorkshopContainer: Color,
    val done: Color,
    val onDone: Color,
    val doneContainer: Color,
    val onDoneContainer: Color,
    val plateStripBlue: Color = Color(0xFF1D4ED8),
    val lateAlert: Color
)

val LightSemanticColors = SemanticColors(
    needsMe = Color(0xFFD90429),
    onNeedsMe = Color(0xFFFFFFFF),
    needsMeContainer = Color(0xFFFFDAD9),
    onNeedsMeContainer = Color(0xFF410006),
    waiting = Color(0xFFC26D00),
    onWaiting = Color(0xFFFFFFFF),
    waitingContainer = Color(0xFFFFE5B8),
    onWaitingContainer = Color(0xFF3A1F00),
    workshop = Color(0xFF4B5563),
    onWorkshop = Color(0xFFFFFFFF),
    workshopContainer = Color(0xFFE5E7EB),
    onWorkshopContainer = Color(0xFF1F2937),
    done = Color(0xFF15803D),
    onDone = Color(0xFFFFFFFF),
    doneContainer = Color(0xFFC8F7D6),
    onDoneContainer = Color(0xFF052E16),
    lateAlert = Color(0xFFDC2626)
)

val DarkSemanticColors = SemanticColors(
    needsMe = Color(0xFFFF5A6E),
    onNeedsMe = Color(0xFF3E000A),
    needsMeContainer = Color(0xFF6B0015),
    onNeedsMeContainer = Color(0xFFFFD9DC),
    waiting = Color(0xFFFFB74D),
    onWaiting = Color(0xFF3D2200),
    waitingContainer = Color(0xFF5C3400),
    onWaitingContainer = Color(0xFFFFE1B3),
    workshop = Color(0xFFA8B3C2),
    onWorkshop = Color(0xFF1E242B),
    workshopContainer = Color(0xFF2D343E),
    onWorkshopContainer = Color(0xFFE2E8F0),
    done = Color(0xFF4ADE80),
    onDone = Color(0xFF052E16),
    doneContainer = Color(0xFF114B29),
    onDoneContainer = Color(0xFFBDF8D0),
    lateAlert = Color(0xFFFF6B6B)
)

// 1. Signal Motorsport (Default — faithful evolution of the HTML job-control board)
private val SignalLight = lightColorScheme(
    primary = Color(0xFFD90429),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410006),
    secondary = Color(0xFF2B2D42),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0E2F2),
    onSecondaryContainer = Color(0xFF161829),
    tertiary = Color(0xFFC26D00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE5B8),
    onTertiaryContainer = Color(0xFF3A1F00),
    background = Color(0xFFF7F5F4),
    onBackground = Color(0xFF141213),
    surface = Color(0xFFF7F5F4),
    onSurface = Color(0xFF141213),
    surfaceVariant = Color(0xFFECE6E5),
    onSurfaceVariant = Color(0xFF52494A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F1F0),
    surfaceContainer = Color(0xFFEEEAE9),
    surfaceContainerHigh = Color(0xFFE8E3E2),
    surfaceContainerHighest = Color(0xFFE1DBDA),
    outline = Color(0xFF837879),
    outlineVariant = Color(0xFFD6CCCB)
)

private val SignalDark = darkColorScheme(
    primary = Color(0xFFFF5967),
    onPrimary = Color(0xFF410007),
    primaryContainer = Color(0xFF8C0019),
    onPrimaryContainer = Color(0xFFFFDADB),
    secondary = Color(0xFFC0C4DC),
    onSecondary = Color(0xFF282B40),
    secondaryContainer = Color(0xFF3B3F56),
    onSecondaryContainer = Color(0xFFE0E2F5),
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color(0xFF3F2200),
    tertiaryContainer = Color(0xFF623800),
    onTertiaryContainer = Color(0xFFFFE2B8),
    background = Color(0xFF0F0E0F),
    onBackground = Color(0xFFF2ECEC),
    surface = Color(0xFF0F0E0F),
    onSurface = Color(0xFFF2ECEC),
    surfaceVariant = Color(0xFF2B2627),
    onSurfaceVariant = Color(0xFFC9BCBD),
    surfaceContainerLowest = Color(0xFF0A090A),
    surfaceContainerLow = Color(0xFF171516),
    surfaceContainer = Color(0xFF1D1B1C),
    surfaceContainerHigh = Color(0xFF262324),
    surfaceContainerHighest = Color(0xFF302C2E),
    outline = Color(0xFF938788),
    outlineVariant = Color(0xFF433B3C)
)

// 2. Honda Cobalt
private val CobaltLight = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBE6FF),
    onPrimaryContainer = Color(0xFF00174B),
    secondary = Color(0xFF334155),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF4F7FB),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE4EBF4),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF3F9),
    surfaceContainer = Color(0xFFE7EDF6),
    surfaceContainerHigh = Color(0xFFDFE7F2),
    surfaceContainerHighest = Color(0xFFD6E0EE),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFFCBD5E1)
)

private val CobaltDark = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF002770),
    primaryContainer = Color(0xFF163A9C),
    onPrimaryContainer = Color(0xFFDAE5FF),
    secondary = Color(0xFFCBD5E1),
    onSecondary = Color(0xFF1E293B),
    secondaryContainer = Color(0xFF334155),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF003733),
    tertiaryContainer = Color(0xFF0B4F4A),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0C111B),
    onBackground = Color(0xFFE6ECF5),
    surface = Color(0xFF0C111B),
    onSurface = Color(0xFFE6ECF5),
    surfaceVariant = Color(0xFF1F2A3C),
    onSurfaceVariant = Color(0xFFAAB8CC),
    surfaceContainerLowest = Color(0xFF080C14),
    surfaceContainerLow = Color(0xFF121926),
    surfaceContainer = Color(0xFF172030),
    surfaceContainerHigh = Color(0xFF1F2A3D),
    surfaceContainerHighest = Color(0xFF28354C),
    outline = Color(0xFF7B8CA3),
    outlineVariant = Color(0xFF334155)
)

// 3. Pitlane Amber
private val AmberLight = lightColorScheme(
    primary = Color(0xFFB45309),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE7C2),
    onPrimaryContainer = Color(0xFF3A1800),
    secondary = Color(0xFF44403C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECE5DC),
    onSecondaryContainer = Color(0xFF1C1917),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFFBF8F2),
    onBackground = Color(0xFF1C1712),
    surface = Color(0xFFFBF8F2),
    onSurface = Color(0xFF1C1712),
    surfaceVariant = Color(0xFFF0E9DD),
    onSurfaceVariant = Color(0xFF5C5144),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2EA),
    surfaceContainer = Color(0xFFF0EBE1),
    surfaceContainerHigh = Color(0xFFE9E2D7),
    surfaceContainerHighest = Color(0xFFE2DACC),
    outline = Color(0xFF837768),
    outlineVariant = Color(0xFFD5CBBB)
)

private val AmberDark = darkColorScheme(
    primary = Color(0xFFFFB74D),
    onPrimary = Color(0xFF421C00),
    primaryContainer = Color(0xFF7A3800),
    onPrimaryContainer = Color(0xFFFFE3B8),
    secondary = Color(0xFFD6CEC4),
    onSecondary = Color(0xFF2B2621),
    secondaryContainer = Color(0xFF403932),
    onSecondaryContainer = Color(0xFFEDE6DE),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF003733),
    tertiaryContainer = Color(0xFF0B4F4A),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF12100C),
    onBackground = Color(0xFFF2ECE2),
    surface = Color(0xFF12100C),
    onSurface = Color(0xFFF2ECE2),
    surfaceVariant = Color(0xFF2E2820),
    onSurfaceVariant = Color(0xFFCBBFAD),
    surfaceContainerLowest = Color(0xFF0C0A08),
    surfaceContainerLow = Color(0xFF1A1611),
    surfaceContainer = Color(0xFF211C16),
    surfaceContainerHigh = Color(0xFF2B251D),
    surfaceContainerHighest = Color(0xFF362E25),
    outline = Color(0xFF968A7B),
    outlineVariant = Color(0xFF473E34)
)

// 4. Garage Emerald
private val EmeraldLight = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8F5EE),
    onPrimaryContainer = Color(0xFF002D2A),
    secondary = Color(0xFF334E4B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDECE9),
    onSecondaryContainer = Color(0xFF0D2321),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE5B8),
    onTertiaryContainer = Color(0xFF3A1F00),
    background = Color(0xFFF3F8F7),
    onBackground = Color(0xFF0E1B19),
    surface = Color(0xFFF3F8F7),
    onSurface = Color(0xFF0E1B19),
    surfaceVariant = Color(0xFFE0ECEA),
    onSurfaceVariant = Color(0xFF3F5552),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDF4F2),
    surfaceContainer = Color(0xFFE6EFED),
    surfaceContainerHigh = Color(0xFFDEE9E6),
    surfaceContainerHighest = Color(0xFFD5E2DF),
    outline = Color(0xFF647D79),
    outlineVariant = Color(0xFFC3D3D0)
)

private val EmeraldDark = darkColorScheme(
    primary = Color(0xFF5AD8CC),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF0B524C),
    onPrimaryContainer = Color(0xFFC6F6F0),
    secondary = Color(0xFFB5CFCC),
    onSecondary = Color(0xFF1F3532),
    secondaryContainer = Color(0xFF314946),
    onSecondaryContainer = Color(0xFFD7ECE9),
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color(0xFF3D2200),
    tertiaryContainer = Color(0xFF5F3600),
    onTertiaryContainer = Color(0xFFFFE1B3),
    background = Color(0xFF0B1312),
    onBackground = Color(0xFFE2EFED),
    surface = Color(0xFF0B1312),
    onSurface = Color(0xFFE2EFED),
    surfaceVariant = Color(0xFF1F2F2D),
    onSurfaceVariant = Color(0xFFA9C0BC),
    surfaceContainerLowest = Color(0xFF070D0C),
    surfaceContainerLow = Color(0xFF111B19),
    surfaceContainer = Color(0xFF162220),
    surfaceContainerHigh = Color(0xFF1E2D2B),
    surfaceContainerHighest = Color(0xFF283937),
    outline = Color(0xFF7B938F),
    outlineVariant = Color(0xFF314340)
)

// 5. Carbon Violet (Bodyshop Plum)
private val VioletLight = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEBDDFF),
    onPrimaryContainer = Color(0xFF23005C),
    secondary = Color(0xFF473F57),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECE6F5),
    onSecondaryContainer = Color(0xFF1C1628),
    tertiary = Color(0xFFBE123C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9DF),
    onTertiaryContainer = Color(0xFF400010),
    background = Color(0xFFF8F6FC),
    onBackground = Color(0xFF17131E),
    surface = Color(0xFFF8F6FC),
    onSurface = Color(0xFF17131E),
    surfaceVariant = Color(0xFFECE6F5),
    onSurfaceVariant = Color(0xFF4E465C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3EFF9),
    surfaceContainer = Color(0xFFEDE8F5),
    surfaceContainerHigh = Color(0xFFE6E0F0),
    surfaceContainerHighest = Color(0xFFDFD7EA),
    outline = Color(0xFF7B728A),
    outlineVariant = Color(0xFFCFC6DC)
)

private val VioletDark = darkColorScheme(
    primary = Color(0xFFC9B0FF),
    onPrimary = Color(0xFF37008F),
    primaryContainer = Color(0xFF5218B0),
    onPrimaryContainer = Color(0xFFEBDFFF),
    secondary = Color(0xFFCBC1DE),
    onSecondary = Color(0xFF2E263D),
    secondaryContainer = Color(0xFF413753),
    onSecondaryContainer = Color(0xFFECE6F7),
    tertiary = Color(0xFFFF8AA1),
    onTertiary = Color(0xFF4A0016),
    tertiaryContainer = Color(0xFF7B0C2B),
    onTertiaryContainer = Color(0xFFFFD9DF),
    background = Color(0xFF110E17),
    onBackground = Color(0xFFECE6F5),
    surface = Color(0xFF110E17),
    onSurface = Color(0xFFECE6F5),
    surfaceVariant = Color(0xFF2B2436),
    onSurfaceVariant = Color(0xFFC4B9D4),
    surfaceContainerLowest = Color(0xFF0C0910),
    surfaceContainerLow = Color(0xFF181421),
    surfaceContainer = Color(0xFF1F1A2A),
    surfaceContainerHigh = Color(0xFF282235),
    surfaceContainerHighest = Color(0xFF322B42),
    outline = Color(0xFF8E83A1),
    outlineVariant = Color(0xFF403650)
)

fun presetColorScheme(preset: ThemePreset, darkTheme: Boolean): ColorScheme = when (preset) {
    ThemePreset.SIGNAL_MOTORSPORT -> if (darkTheme) SignalDark else SignalLight
    ThemePreset.WORKSHOP_COBALT -> if (darkTheme) CobaltDark else CobaltLight
    ThemePreset.PITLANE_AMBER -> if (darkTheme) AmberDark else AmberLight
    ThemePreset.GARAGE_FOREST -> if (darkTheme) EmeraldDark else EmeraldLight
    ThemePreset.CARBON_VIOLET -> if (darkTheme) VioletDark else VioletLight
    ThemePreset.DYNAMIC -> if (darkTheme) SignalDark else SignalLight
}

fun presetPreviewSwatch(preset: ThemePreset): Color = when (preset) {
    ThemePreset.SIGNAL_MOTORSPORT -> Color(0xFFD90429)
    ThemePreset.WORKSHOP_COBALT -> Color(0xFF1D4ED8)
    ThemePreset.PITLANE_AMBER -> Color(0xFFB45309)
    ThemePreset.GARAGE_FOREST -> Color(0xFF0F766E)
    ThemePreset.CARBON_VIOLET -> Color(0xFF6D28D9)
    ThemePreset.DYNAMIC -> Color(0xFF475569)
}

fun presetPreviewSecondary(preset: ThemePreset): Color = when (preset) {
    ThemePreset.SIGNAL_MOTORSPORT -> Color(0xFFFFDAD9)
    ThemePreset.WORKSHOP_COBALT -> Color(0xFFDBE6FF)
    ThemePreset.PITLANE_AMBER -> Color(0xFFFFE7C2)
    ThemePreset.GARAGE_FOREST -> Color(0xFFC8F5EE)
    ThemePreset.CARBON_VIOLET -> Color(0xFFEBDDFF)
    ThemePreset.DYNAMIC -> Color(0xFFE2E8F0)
}
