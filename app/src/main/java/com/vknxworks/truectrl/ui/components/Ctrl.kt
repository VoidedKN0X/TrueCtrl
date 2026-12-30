package com.vknxworks.truectrl.ui.components
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.unit.sp
import com.vknxworks.truectrl.ui.theme.IslandShapes
import com.vknxworks.truectrl.ui.theme.islandToggle
import com.vknxworks.truectrl.ui.theme.islandTrack
import com.vknxworks.truectrl.ui.theme.islandInset
import com.vknxworks.truectrl.ui.theme.glass

import com.vknxworks.truectrl.ui.theme.PulseColors
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.vknxworks.truectrl.ui.theme.CtrlColors
import com.vknxworks.truectrl.ui.theme.CtrlShapes
import com.vknxworks.truectrl.ui.theme.CtrlType
import com.vknxworks.truectrl.ui.theme.Gutter

// The Ctrl / Signal building blocks shared by every screen.

/** The app's name at the top of the main tabs, written as in every Ctrl app ("TrueCtrl"). */
@Composable
fun CtrlWordmark(modifier: Modifier = Modifier) {
    Text(
        androidx.compose.ui.res.stringResource(com.vknxworks.truectrl.R.string.app_name), modifier = modifier,
        style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
    )
}

/** A section label: JetBrains Mono 11sp, upper case, wide tracking, muted. */
@Composable
fun CtrlLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted) {
    Text(text, style = CtrlType.Label, color = color, modifier = modifier, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
}

/** A section heading row: title on the left, an optional mono readout on the right. */
@Composable
fun CtrlSectionHeader(title: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = CtrlColors.Text, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing.uppercase(), style = CtrlType.Mono.copy(fontSize = CtrlType.Label.fontSize), color = CtrlColors.Muted)
    }
}

/** Status dot: an 8dp square with 2dp corners. */
@Composable
fun StatusSquare(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(CtrlShapes.Dot).background(color))
}

/** Secondary card: surface fill, 1dp border, 22dp corners. */
@Composable
fun CtrlCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(vertical = 16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = IslandShapes.Island,
        color = Color.Transparent,
        border = null,
        modifier = modifier.glass()
            .clip(CtrlShapes.Card)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(Modifier.padding(contentPadding).islandInset(contentPadding), content = content)
    }
}

/** The hero card: accent fill with dark content, for the one most important number on a screen. */
@Composable
fun CtrlHeroCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = CtrlShapes.Card,
        color = Color.Transparent,
        contentColor = CtrlColors.Text,
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

/** A metric card: mono label, a value with a muted unit, and an optional bar. */
@Composable
fun CtrlMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    fraction: Double? = null,
    barColor: Color = CtrlColors.Text,
    onClick: (() -> Unit)? = null,
) {
    CtrlCard(modifier, onClick = onClick) {
        CtrlLabel(label)
        Spacer(Modifier.height(10.dp))
        // The number on its own line, made smaller rather than cut when the card is narrow or the text large; the
        // total under it. Side by side they were cut ("43.0 GiB / 64…") on a phone of ordinary width.
        var shrink by androidx.compose.runtime.remember(value) { androidx.compose.runtime.mutableFloatStateOf(1f) }
        Text(
            value, style = CtrlType.Metric, fontSize = CtrlType.Metric.fontSize * shrink, color = CtrlColors.Text, maxLines = 1, softWrap = false,
            overflow = TextOverflow.Clip, onTextLayout = { if (it.hasVisualOverflow && shrink > 0.45f) shrink *= 0.88f },
        )
        if (!unit.isNullOrBlank()) {
            Text(unit, style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (fraction != null) {
            Spacer(Modifier.height(10.dp))
            UsageBar(fraction, barColor, height = 6.dp)
        }
    }
}

/**
 * A plain list row: 52dp minimum, a 1dp top divider (except the first), leading mono meta,
 * a 16sp title, and a trailing mono status with a square dot.
 */
@Composable
fun CtrlListRow(
    title: String,
    modifier: Modifier = Modifier,
    leading: String? = null,
    subtitle: String? = null,
    status: String? = null,
    statusColor: Color = CtrlColors.AccentText,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
    below: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .then(if (divider) Modifier.topDivider() else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 52.dp)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) {
                Text(leading, style = CtrlType.Mono, color = CtrlColors.Muted, modifier = Modifier.width(44.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = CtrlType.Mono.fontSize * 0.6f, maxFontSize = CtrlType.Mono.fontSize, stepSize = 1.sp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, color = CtrlColors.Text, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = CtrlType.Mono, color = CtrlColors.Muted, maxLines = textLines(2), overflow = TextOverflow.Ellipsis)
                }
            }
            if (status != null) {
                Spacer(Modifier.width(12.dp))
                Text(status.uppercase(), style = CtrlType.Status, color = statusColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(10.dp))
                StatusSquare(statusColor)
            }
        }
        if (below != null) {
            Spacer(Modifier.height(8.dp))
            below()
        }
    }
}

/** A 1dp list divider along the top edge. */
@Composable
fun Modifier.topDivider(): Modifier = topDivider(CtrlColors.Divider)

/** A 1dp divider of [color] along the top edge. */
fun Modifier.topDivider(color: Color): Modifier = drawWithContent {
    drawContent()
    drawLine(color, Offset(0f, 0.5f), Offset(size.width, 0.5f), strokeWidth = 1.dp.toPx())
}

/**
 * A 1dp divider along the top edge of a row in a grouped card, left out for the first row of the
 * card (the one placed at the top of its parent).
 */
@Composable
fun Modifier.groupDivider(color: Color = CtrlColors.CardBorder): Modifier {
    var first by remember { mutableStateOf(true) }
    return this
        .onPlaced { first = it.positionInParent().y < 1f }
        .drawWithContent {
            drawContent()
            if (!first) drawLine(color, Offset(0f, 0.5f), Offset(size.width, 0.5f), strokeWidth = 1.dp.toPx())
        }
}

/**
 * The Ctrl switch: a 52x32dp rounded rectangle with a 24dp knob. On: accent track, dark knob.
 * Off: dark track, grey knob. Announced as a switch to TalkBack.
 */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val track by animateColorAsState(if (checked) CtrlColors.Accent else CtrlColors.SwitchOff, label = "switch-track")
    val knob by animateColorAsState(if (checked) Color.White else CtrlColors.SwitchKnobOff, label = "switch-knob")
    val x by animateDpAsState(if (checked) 20.dp else 0.dp, animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium), label = "switch-x")
    val base = modifier
        .size(width = 52.dp, height = 32.dp)
        .clip(RoundedCornerShape10)
        .islandTrack(checked, track, if (enabled) 1f else 0.4f)
    val interactive = if (onCheckedChange != null) {
        base.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = islandToggle(onCheckedChange))
    } else {
        base
    }
    Box(interactive.padding(4.dp)) {
        Box(
            Modifier
                .offset(x = x)
                .size(24.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(percent = 50))
                .background(if (enabled) knob else knob.copy(alpha = 0.5f)),
        )
    }
}

private val RoundedCornerShape10 = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)

/** Primary button: accent fill, dark text, 18dp corners, 56dp tall. */
@Composable
fun CtrlButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
            containerColor = PulseColors.Strong,
            contentColor = PulseColors.OnStrong,
            disabledContainerColor = CtrlColors.Raised,
            disabledContentColor = CtrlColors.Inactive,
        ),
        contentPadding = contentPadding,
        content = content,
    )
}

/** Secondary button: surface fill with a 1dp border, 16dp corners. */
@Composable
fun CtrlOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = CtrlShapes.Field,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CtrlColors.Surface,
            contentColor = CtrlColors.Text,
            disabledContainerColor = CtrlColors.Surface,
            disabledContentColor = CtrlColors.Inactive,
        ),
        border = BorderStroke(1.dp, CtrlColors.ControlBorder),
        contentPadding = contentPadding,
        content = content,
    )
}

/** Text field: surface fill, 1dp border, 16dp corners; accent border and cursor when focused. */
@Composable
fun CtrlTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        shape = CtrlShapes.Field,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CtrlColors.Surface,
            unfocusedContainerColor = CtrlColors.Surface,
            disabledContainerColor = CtrlColors.Surface,
            errorContainerColor = CtrlColors.Surface,
            focusedBorderColor = CtrlColors.AccentText,
            unfocusedBorderColor = CtrlColors.ControlBorder,
            disabledBorderColor = CtrlColors.CardBorder,
            cursorColor = CtrlColors.AccentText,
            focusedLabelColor = CtrlColors.AccentText,
            unfocusedLabelColor = CtrlColors.Muted,
        ),
    )
}

/** Dialog: surface fill, 26dp corners and a 1dp border. Same slots as Material's AlertDialog. */
@Composable
fun CtrlDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
) {
    // A dialog is its own window, drawn above the lock screen: hidden while the app is locked, and
    // shown again (still open) after unlocking.
    if (LocalUnderLock.current) return
    // In a low window (a phone on its side) or with large text, icon, title and text scroll together: the title alone left no room for the text, or the text's end was out of reach.
    val low = text != null && with(LocalDensity.current) { fontScale >= 1.3f || LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    // Wider on a low screen: more of the text is in sight, and a button's words stay together.
    val room = if (!low) properties else DialogProperties(
        dismissOnBackPress = properties.dismissOnBackPress,
        dismissOnClickOutside = properties.dismissOnClickOutside,
        securePolicy = properties.securePolicy,
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = properties.decorFitsSystemWindows,
    )
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
                dismissButton?.invoke()
                confirmButton()
            }
        },
        modifier = (if (low) modifier.padding(horizontal = 16.dp) else modifier).border(1.dp, CtrlColors.CardBorder, CtrlShapes.Dialog),
        icon = icon.takeUnless { low },
        title = title.takeUnless { low },
        text = if (low) ({ AllScrolls(icon, title, text) }) else text,
        shape = CtrlShapes.Dialog,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
        properties = room,
    )
}

@Composable
private fun AllScrolls(icon: (@Composable () -> Unit)?, title: (@Composable () -> Unit)?, text: (@Composable () -> Unit)?) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = if (icon != null) Alignment.CenterHorizontally else Alignment.Start) {
        icon?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.AccentText, it) }
        title?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { ProvideTextStyle(MaterialTheme.typography.headlineSmall, it) } }
        // The text can hold a part that scrolls by itself. That needs a limit, and this one is never reached.
        Box(Modifier.heightIn(max = 4000.dp)) { text?.invoke() }
    }
}

/** Progress bar: 6dp tall, 3dp corners, light fill on a dark track. Null [progress] is indeterminate. */
@Composable
fun CtrlProgressBar(progress: (() -> Float)?, modifier: Modifier = Modifier, color: Color = CtrlColors.Text) {
    val m = modifier.fillMaxWidth().height(6.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(3.dp))
    if (progress != null) {
        LinearProgressIndicator(
            progress = progress,
            modifier = m,
            color = color,
            trackColor = CtrlColors.Track,
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    } else {
        LinearProgressIndicator(
            modifier = m,
            color = color,
            trackColor = CtrlColors.Track,
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
        )
    }
}

/** Segmented control shape: 14dp corners on the outer ends. */
@Composable
fun ctrlSegmentShape(index: Int, count: Int) =
    SegmentedButtonDefaults.itemShape(index = index, count = count, baseShape = CtrlShapes.Control)

/**
 * The name on a segmented button: always one line. At large text or with a long word it gets smaller first
 * ("Datasets" stays whole instead of wrapping to "Dataset / s" and making its button taller than its neighbours).
 */
@Composable
fun SegmentLabel(text: String) {
    var shrink by androidx.compose.runtime.remember(text) { androidx.compose.runtime.mutableFloatStateOf(1f) }
    val style = androidx.compose.material3.LocalTextStyle.current
    Text(
        text, fontSize = style.fontSize * shrink, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
        onTextLayout = { if (it.hasVisualOverflow && shrink > 0.6f) shrink *= 0.9f },
    )
}

/** Segmented control colours: accent for the selected part, surface for the rest. */
@Composable
fun ctrlSegmentColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = CtrlColors.Accent,
    activeContentColor = CtrlColors.OnAccent,
    activeBorderColor = CtrlColors.ControlBorder,
    inactiveContainerColor = CtrlColors.Surface,
    inactiveContentColor = CtrlColors.Muted,
    inactiveBorderColor = CtrlColors.ControlBorder,
)

/** Page padding for cards placed directly in a list. */
val CardMargin = PaddingValues(horizontal = Gutter, vertical = 6.dp)
