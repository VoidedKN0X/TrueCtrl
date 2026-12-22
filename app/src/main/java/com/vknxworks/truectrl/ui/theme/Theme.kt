package com.vknxworks.truectrl.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.truectrl.R

/**
 * One Ctrl / Signal palette. There are two, [CtrlColors.Dark] and [CtrlColors.Light]; the app
 * follows the phone's dark / light setting and composables read the current one through [CtrlColors].
 */
@Immutable
data class CtrlPalette(
    val isDark: Boolean,
    /** Accent as a fill: hero cards, main buttons, the selected tab, switch tracks, PIN cells. */
    val Accent: Color,
    /** Content on an accent fill. */
    val OnAccent: Color,
    /** Accent for text and icons on the page or a card (darker in light mode, so it stays readable). */
    val AccentText: Color,
    val Background: Color,
    val Surface: Color,
    val Raised: Color,
    val CardBorder: Color,
    val ControlBorder: Color,
    val Divider: Color,
    val Text: Color,
    val Muted: Color,
    val Inactive: Color,
    val Track: Color,
    val SwitchOff: Color,
    val SwitchKnobOff: Color,
    val PinEmpty: Color,
    val Error: Color,
    val OnError: Color,
    val ErrorContainer: Color,
    val OnErrorContainer: Color,
    val Warn: Color,
    /** The floating bottom bar's fill (used at about 92 % opacity). */
    val Bar: Color,
    val Scrim: Color,
) {
    val CardStroke: BorderStroke get() = BorderStroke(1.dp, CardBorder)
    val ControlStroke: BorderStroke get() = BorderStroke(1.dp, ControlBorder)
}

/** The current palette. Provided by [TrueCtrlTheme]. */
val LocalCtrlColors = staticCompositionLocalOf { CtrlColors.Dark }

/**
 * Ctrl / Signal colours. `CtrlColors.Surface` etc. read the palette of the current theme; the
 * accent is defined once, in [ACCENT], and shared by both palettes.
 */
object CtrlColors {
    /** The one accent colour. Change it here to recolour the whole app. */
    val ACCENT get() = PulseAccent.fill(Color(0xFFF472B6))
    private val INK = Color(0xFF000000)

    /** The app's own colour: the seed of every tone when wallpaper colours are off or unavailable. */
    private val TonalSeed = Color(0xFFF472B6)

    /** Ctrl Tonal: the palettes below with their tones from the wallpaper (or [TonalSeed]). */
    val Dark: CtrlPalette get() = BaseDark.withTonal(PulseAccent.tonal(TonalSeed, true))

    val Light: CtrlPalette get() = BaseLight.withTonal(PulseAccent.tonal(TonalSeed, false))

    private val BaseDark get() = CtrlPalette(
        isDark = true,
        Accent = ACCENT,
        OnAccent = INK,
        AccentText = ACCENT,
        Background = Color(0xFF000000),
        Surface = Color(0xFF111215),
        Raised = Color(0xFF1A1B1F),
        CardBorder = Color(0xFF111215),
        ControlBorder = Color(0xFF1F2025),
        Divider = Color(0xFF1C1D22),
        Text = Color(0xFFF4F5F7),
        Muted = Color(0xFF8E929B),
        Inactive = Color(0xFF7A7E87),
        Track = Color(0xFF1F2025),
        SwitchOff = Color(0xFF26272D),
        SwitchKnobOff = Color(0xFF7A7E87),
        PinEmpty = Color(0xFF2E2F35),
        Error = Color(0xFFFB7185),
        OnError = INK,
        ErrorContainer = Color(0xFF2A1517),
        OnErrorContainer = Color(0xFFFFD6D6),
        Warn = Color(0xFFF2C94C),
        Bar = Color(0xFF111215),
        Scrim = Color(0x99000000),
    )

    private val BaseLight get() = CtrlPalette(
        isDark = false,
        Accent = ACCENT,
        OnAccent = INK,
        AccentText = PulseAccent.ink(Color(0xFFBE185D)),
        Background = Color(0xFFF3F4F7),
        Surface = Color(0xFFFFFFFF),
        Raised = Color(0xFFE9EBEF),
        CardBorder = Color(0xFFFFFFFF),
        ControlBorder = Color(0xFFD9DCE2),
        Divider = Color(0xFFECEEF1),
        Text = Color(0xFF111216),
        Muted = Color(0xFF5E626C),
        Inactive = Color(0xFF747882),
        Track = Color(0xFFE3E6EA),
        SwitchOff = Color(0xFFDADDE3),
        SwitchKnobOff = Color(0xFF747882),
        PinEmpty = Color(0xFFCDD1D8),
        Error = Color(0xFFD12B4A),
        OnError = Color(0xFFFFFFFF),
        ErrorContainer = Color(0xFFFBE9E9),
        OnErrorContainer = Color(0xFF5C1111),
        Warn = Color(0xFFA86A00),
        Bar = Color(0xFFFFFFFF),
        Scrim = Color(0x66000000),
    )

    private val current: CtrlPalette @Composable @ReadOnlyComposable get() = LocalCtrlColors.current

    val isDark: Boolean @Composable @ReadOnlyComposable get() = current.isDark
    val Accent: Color @Composable @ReadOnlyComposable get() = current.Accent
    val OnAccent: Color @Composable @ReadOnlyComposable get() = current.OnAccent
    val AccentText: Color @Composable @ReadOnlyComposable get() = current.AccentText
    val Background: Color @Composable @ReadOnlyComposable get() = current.Background
    val Surface: Color @Composable @ReadOnlyComposable get() = current.Surface
    val Raised: Color @Composable @ReadOnlyComposable get() = current.Raised
    val CardBorder: Color @Composable @ReadOnlyComposable get() = current.CardBorder
    val ControlBorder: Color @Composable @ReadOnlyComposable get() = current.ControlBorder
    val Divider: Color @Composable @ReadOnlyComposable get() = current.Divider
    val Text: Color @Composable @ReadOnlyComposable get() = current.Text
    val Muted: Color @Composable @ReadOnlyComposable get() = current.Muted
    val Inactive: Color @Composable @ReadOnlyComposable get() = current.Inactive
    val Track: Color @Composable @ReadOnlyComposable get() = current.Track
    val SwitchOff: Color @Composable @ReadOnlyComposable get() = current.SwitchOff
    val SwitchKnobOff: Color @Composable @ReadOnlyComposable get() = current.SwitchKnobOff
    val PinEmpty: Color @Composable @ReadOnlyComposable get() = current.PinEmpty
    val Error: Color @Composable @ReadOnlyComposable get() = current.Error
    val Warn: Color @Composable @ReadOnlyComposable get() = current.Warn
    val Bar: Color @Composable @ReadOnlyComposable get() = current.Bar
    val Scrim: Color @Composable @ReadOnlyComposable get() = current.Scrim
    val CardStroke: BorderStroke @Composable @ReadOnlyComposable get() = current.CardStroke
    val ControlStroke: BorderStroke @Composable @ReadOnlyComposable get() = current.ControlStroke
}

/** Corner radii of the Ctrl look. */
object CtrlShapes {
    val Card = RoundedCornerShape(22.dp)
    val Hero = RoundedCornerShape(30.dp)
    val Dialog = RoundedCornerShape(30.dp)
    val Sheet = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val Control = RoundedCornerShape(14.dp)
    val Button = RoundedCornerShape(percent = 50)
    val Field = RoundedCornerShape(16.dp)
    val Badge = RoundedCornerShape(10.dp)
    val Dot = RoundedCornerShape(percent = 50)
}

private fun scheme(c: CtrlPalette): ColorScheme {
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        // Material's own text buttons, checkboxes, spinners and selection handles use primary, so it is
        // the readable accent shade. Ctrl fills (hero cards, main buttons, switches) use CtrlColors.Accent.
        primary = c.AccentText,
        onPrimary = if (c.isDark) c.OnAccent else Color.White,
        primaryContainer = c.Accent,
        onPrimaryContainer = c.OnAccent,
        inversePrimary = c.AccentText,
        secondary = c.Text,
        onSecondary = c.Background,
        secondaryContainer = c.Accent,
        onSecondaryContainer = c.OnAccent,
        // Accent for text and icons (links, text buttons): readable on light backgrounds too.
        tertiary = c.AccentText,
        onTertiary = c.Background,
        tertiaryContainer = c.Raised,
        onTertiaryContainer = c.Text,
        background = c.Background,
        onBackground = c.Text,
        surface = c.Surface,
        onSurface = c.Text,
        surfaceVariant = c.Raised,
        onSurfaceVariant = c.Muted,
        surfaceTint = Color.Transparent,
        inverseSurface = c.Text,
        inverseOnSurface = c.Background,
        surfaceBright = c.Raised,
        surfaceDim = c.Background,
        surfaceContainerLowest = c.Background,
        surfaceContainerLow = c.Surface,
        surfaceContainer = c.Surface,
        surfaceContainerHigh = c.Raised,
        surfaceContainerHighest = c.Track,
        outline = c.ControlBorder,
        outlineVariant = c.Divider,
        error = c.Error,
        onError = c.OnError,
        errorContainer = c.ErrorContainer,
        onErrorContainer = c.OnErrorContainer,
        scrim = Color.Black,
    )
}

private val DarkScheme get() = scheme(CtrlColors.Dark)
private val LightScheme get() = scheme(CtrlColors.Light)

// the system font for all UI text.
val SystemSans: FontFamily = FontFamily.Default

// JetBrains Mono for numbers, data readouts, section labels and the wordmark.
/** The phone's own monospace font: only for code-like text (addresses, rules, IDs). No fonts are bundled. */
val JetBrainsMono: FontFamily = FontFamily.Monospace

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = SystemSans,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.em,
)

private val AppTypography = Typography(
    displayLarge = style(56, 56, FontWeight.Bold, -0.04),
    displayMedium = style(44, 46, FontWeight.Bold, -0.035),
    displaySmall = style(36, 40, FontWeight.Bold, -0.035),
    headlineLarge = style(40, 44, FontWeight.Bold, -0.035),
    headlineMedium = style(28, 34, FontWeight.Bold, -0.02),
    headlineSmall = style(24, 30, FontWeight.Bold, -0.02),
    titleLarge = style(18, 24, FontWeight.SemiBold),
    titleMedium = style(16, 22, FontWeight.SemiBold),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 21, FontWeight.Normal),
    bodySmall = style(12, 17, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 14, FontWeight.Medium),
)

/** Text styles outside the Material scale. */
object CtrlType {
    /** Section headers: JetBrains Mono 11sp, upper case (call `.uppercase()`), wide tracking, muted. */
    val Label = TextStyle(fontFamily = SystemSans, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.em)
    /** Mono readouts in rows and meta lines. */
    val Mono = TextStyle(fontFamily = SystemSans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal)
    /** Trailing status words in lists (RUN, ONLINE). */
    val Status = TextStyle(fontFamily = SystemSans, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.em)
    /** The NAME/CTRL wordmark. */
    val Wordmark = TextStyle(fontFamily = SystemSans, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.em)
    /** Big numeric readouts on hero cards. */
    val BigNumber = TextStyle(fontFamily = SystemSans, fontSize = 64.sp, lineHeight = 60.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.05).em)
    /** Values on metric cards. */
    val Metric = TextStyle(fontFamily = SystemSans, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.03).em)
    /** Lock screen keys. */
    val Key = TextStyle(fontFamily = SystemSans, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium)
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

/** Horizontal page margin used everywhere. */
val Gutter = 20.dp

/**
 * The Ctrl / Signal theme. Follows the phone's dark / light setting; there is no in-app theme
 * choice and no wallpaper colours (the old settings are kept in storage but not used).
 */
@Composable
fun TrueCtrlTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val pulseContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember(pulseContext.resources.configuration) { PulseAccent.load(pulseContext); 0 }
    val palette = if (dark) CtrlColors.Dark else CtrlColors.Light
    CompositionLocalProvider(LocalCtrlColors provides palette) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, typography = AppTypography, shapes = AppShapes) {
            CompositionLocalProvider(LocalContentColor provides palette.Text, content = { NoKeyboardLearning(content) })
        }
    }
}

/** Forces the dark palette for content that stays dark in both modes (the shell, a terminal). */
@Composable
fun AlwaysDark(content: @Composable () -> Unit) {
    if (LocalCtrlColors.current.isDark) content() else TrueCtrlTheme(dark = true, content = content)
}

/**
 * Health colours for usage bars, status dots and the attention list. Fine is the accent (as text
 * colour, so it reads on both backgrounds), stopped or unknown is grey, so a warning or an error
 * always stands out.
 */
object Health {
    val ok: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.AccentText
    val warn: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.Warn
    val critical: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.Error
    val idle: Color @Composable @ReadOnlyComposable get() = LocalCtrlColors.current.Inactive
}

/** Ctrl Tonal: a palette with its backgrounds, text, accent text and controls taken from [t]. */
private fun CtrlPalette.withTonal(t: Tonal) = copy(
    Accent = t.primary,
    OnAccent = t.onPrimary,
    AccentText = t.primary,
    Background = t.background,
    Surface = t.surface,
    Raised = t.raised,
    Divider = t.raised,
    Text = t.text,
    Muted = t.muted,
    Track = t.raised,
    PinEmpty = t.highest,
    Bar = t.highest,
)

/**
 * Asks the keyboard not to learn from anything typed in the app (EditorInfo's "no personalised learning" flag on
 * every text field): what you type here don't come back later as suggestions in
 * other apps and aren't synced by the keyboard's maker. Words the keyboard already knows are still suggested.
 * It is a request: a keyboard can ignore it.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun NoKeyboardLearning(content: @Composable () -> Unit) {
    androidx.compose.ui.platform.InterceptPlatformTextInput(
        interceptor = { request, next ->
            next.startInputMethod(
                androidx.compose.ui.platform.PlatformTextInputMethodRequest { info ->
                    request.createInputConnection(info).also {
                        info.imeOptions = info.imeOptions or android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                    }
                },
            )
        },
        content = content,
    )
}
