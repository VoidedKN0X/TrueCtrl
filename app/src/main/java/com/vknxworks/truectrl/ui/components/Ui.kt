package com.vknxworks.truectrl.ui.components
import androidx.compose.foundation.verticalScroll
import com.vknxworks.truectrl.ui.theme.glass

import com.vknxworks.truectrl.ui.theme.pulseBackground
import com.vknxworks.truectrl.ui.theme.PulseColors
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.ui.nav.LocalNavigator
import com.vknxworks.truectrl.ui.nav.YouRoute
import com.vknxworks.truectrl.ui.theme.CtrlColors
import com.vknxworks.truectrl.ui.theme.CtrlShapes
import com.vknxworks.truectrl.ui.theme.Gutter

// ---------- Top bars ----------

/** Square 44dp icon button with the Ctrl border, used for back, close and screen actions. */
@Composable
fun CtrlIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = CtrlColors.Text,
) {
    Box(
        modifier
            .size(44.dp)
            .clip(CtrlShapes.Control)
            .background(CtrlColors.Surface)
            .border(1.dp, CtrlColors.ControlBorder, CtrlShapes.Control)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = if (enabled) tint else CtrlColors.Inactive)
    }
}

/**
 * Top bar for pushed screens: the square back button and the title in the system font.
 * No colour fill; it sits on the page background. Actions keep their own icon buttons.
 */
@Composable
fun ScreenTopBar(
    title: String,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val nav = LocalNavigator.current
    Row(
        Modifier
            .fillMaxWidth()
            .pulseBackground()
            .statusBarsPadding()
            .padding(start = Gutter, end = 12.dp, top = 12.dp, bottom = 10.dp)
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            CtrlIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick = nav::back)
            Spacer(Modifier.width(14.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = CtrlColors.Text,
            maxLines = textLines(1),
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { actions() }
    }
}

/** The main tabs' top bar: the app's name on the left, the profile picture on the right. */
@Composable
fun CtrlTopBar(
    modifier: Modifier = Modifier,
    showProfile: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        CtrlWordmark(Modifier.weight(1f))
        CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { trailing() }
        if (showProfile) ProfileButton()
    }
}

/**
 * The main tabs' header: the app's name and the profile picture, then the tab's name as a
 * big headline below.
 */
@Composable
fun TabTitle(
    title: String,
    modifier: Modifier = Modifier,
    showProfile: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 12.dp, bottom = 10.dp)) {
        CtrlTopBar(showProfile = showProfile, trailing = trailing)
        Spacer(Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = CtrlColors.Text, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The profile picture: a 44dp rounded square with the server's initial and a small accent badge
 * while connected. Tapping it opens the You page with the server, Settings and About (there is no settings tab).
 */
@Composable
fun ProfileButton() {
    val nav = LocalNavigator.current
    val sessions = LocalContext.current.container.sessions
    val active by sessions.active.collectAsStateWithLifecycle()
    val access by sessions.access.collectAsStateWithLifecycle()
    val initial = active?.server?.initial
    val label = stringResource(R.string.you_title)
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CtrlShapes.Control)
                .background(CtrlColors.Surface)
                .border(1.dp, CtrlColors.ControlBorder, CtrlShapes.Control)
                .clickable(role = Role.Button) { nav.navigate(YouRoute) }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            if (initial.isNullOrBlank()) {
                Icon(Icons.Outlined.Person, null, Modifier.size(20.dp), tint = CtrlColors.Text)
            } else {
                Text(initial.take(1).uppercase(), style = MaterialTheme.typography.titleSmall, color = CtrlColors.Text)
            }
        }
        if (access.connected) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(CtrlColors.Background)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(CtrlColors.Accent),
            )
        }
    }
}

/** How many lines a name or detail in a list may take: two more with large text, where each line holds only a few words. */
@Composable
internal fun textLines(normal: Int): Int = if (androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.3f) normal + 2 else normal

// ---------- Grouped lists (settings, account, detail pages) ----------

/** A rounded block of related rows, with an optional heading above it. */
@Composable
fun Group(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        if (title != null) CtrlLabel(title, Modifier.padding(start = 16.dp, bottom = 8.dp))
        Surface(
            shape = CtrlShapes.Card,
            color = Color.Transparent,
            border = null,
            modifier = Modifier.fillMaxWidth().glass(),
        ) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}

/** The corner radius of [CtrlShapes.Card], for cards that are drawn one row at a time. */
private val SliceCorner = 22.dp
private val SliceTopShape = RoundedCornerShape(topStart = SliceCorner, topEnd = SliceCorner)
private val SliceBottomShape = RoundedCornerShape(bottomStart = SliceCorner, bottomEnd = SliceCorner)

/**
 * One row's piece of a card, for lazy lists: every row is its own list item, so only the rows on
 * screen are composed, and together the pieces look like one card. The [first] piece has the
 * rounded top and the [last] the rounded bottom; the outline is the card's own, a rounded rectangle
 * drawn past the piece's edges where the card goes on. With [divider], every piece but the first
 * gets the line [groupDivider] draws on top of a row (a row inside a piece is always at the top of
 * its parent, so it doesn't draw its own).
 */
@Composable
fun CardSlice(
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    divider: Boolean = false,
    content: @Composable () -> Unit,
) {
    val outline = CtrlColors.CardBorder
    val shape = when {
        first && last -> CtrlShapes.Card
        first -> SliceTopShape
        last -> SliceBottomShape
        else -> RectangleShape
    }
    Surface(
        shape = shape,
        color = CtrlColors.Surface,
        modifier = modifier.drawWithContent {
            drawContent()
            val stroke = 1.dp.toPx()
            if (divider && !first) drawLine(outline, Offset(0f, 0.5f), Offset(size.width, 0.5f), strokeWidth = stroke)
            val radius = SliceCorner.toPx()
            val beyond = radius + stroke
            val top = if (first) stroke / 2 else -beyond
            val bottom = if (last) size.height - stroke / 2 else size.height + beyond
            clipRect {
                drawRoundRect(
                    color = outline,
                    topLeft = Offset(stroke / 2, top),
                    size = Size(size.width - stroke, bottom - top),
                    cornerRadius = CornerRadius(radius - stroke / 2),
                    style = Stroke(stroke),
                )
            }
        },
    ) {
        content()
    }
}

/**
 * One row of a [Group] for lazy lists (see [CardSlice]): the [first] row carries the section
 * [title] and the top padding, the [last] row the [footer] and the bottom padding.
 */
@Composable
fun GroupSlice(
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    divider: Boolean = true,
    content: @Composable () -> Unit,
) {
    Column(
        modifier.fillMaxWidth().padding(
            start = Gutter,
            end = Gutter,
            top = if (first) 8.dp else 0.dp,
            bottom = if (last) 8.dp else 0.dp,
        ),
    ) {
        if (first && title != null) CtrlLabel(title, Modifier.padding(start = 4.dp, bottom = 8.dp))
        CardSlice(first, last, Modifier.fillMaxWidth(), divider = divider) {
            Column(Modifier.fillMaxWidth()) { content() }
        }
        if (last && footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}

@Composable
fun GroupRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = CtrlColors.Text,
    titleColor: Color = CtrlColors.Text,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    /** [trailing] is a button with a word: with large text it stands under the text, which would get no room beside it. */
    wordButton: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val below = wordButton && LocalDensity.current.fontScale >= 1.3f
    Row(
        Modifier
            .fillMaxWidth()
            .groupDivider()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 62.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(PulseColors.Tile), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(18.dp), tint = if (iconTint == CtrlColors.Muted) CtrlColors.Text else iconTint)
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = titleColor, maxLines = 6, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CtrlColors.Muted,
                    // Also names and texts from the server, so not without a limit.
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (below) trailing?.invoke()
        }
        if (trailing != null && !below) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (showChevron) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(20.dp), tint = CtrlColors.Muted)
        }
    }
}

@Composable
fun GroupSwitch(title: String, subtitle: String? = null, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    // The row is the toggle (one TalkBack stop announced as a switch); the switch only draws it.
    Row(
        Modifier
            .fillMaxWidth()
            .groupDivider()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 62.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(PulseColors.Tile), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(18.dp), tint = CtrlColors.Text)
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = CtrlColors.Text, maxLines = textLines(4), overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                // A switch's explanation is read before turning it on or off: never cut short (large text, long translations).
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted)
            }
        }
        Spacer(Modifier.width(12.dp))
        CtrlSwitch(checked, onCheckedChange = null)
    }
}

/** A row showing the current value; tapping opens a sheet to pick another. */
@Composable
fun <T> GroupChoice(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    icon: ImageVector? = null,
    onPick: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    GroupRow(title, current, icon, showChevron = true, onClick = { open = true })
    if (open) {
        ChoiceSheet(title, options, selected, onDismiss = { open = false }) { onPick(it); open = false }
    }
}

@Composable
fun <T> ChoiceSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onDismiss: () -> Unit,
    onPick: (T) -> Unit,
) {
    CtrlSheet(onDismissRequest = onDismiss) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(options, key = { it.second }) { (value, label) ->
                val isSel = value == selected
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(value) }.heightIn(min = 52.dp).padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSel) CtrlColors.AccentText else CtrlColors.Text,
                        modifier = Modifier.weight(1f),
                    )
                    if (isSel) Icon(Icons.Outlined.Check, stringResource(R.string.selected), Modifier.size(20.dp), tint = CtrlColors.AccentText)
                }
            }
        }
    }
}

// ---------- Buttons ----------

/** The one main action on a screen: accent fill, dark text, 56dp tall. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    CtrlButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.titleMedium, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Bottom sheet: surface fill and 26dp top corners, no outline (the scrim separates it). A border
 * modifier on ModalBottomSheet is applied before its offset and draws in the wrong place.
 */
@Composable
fun CtrlSheet(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    // Its own window, drawn above the lock screen: hidden while the app is locked.
    if (LocalUnderLock.current) return
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = CtrlShapes.Sheet,
        containerColor = CtrlColors.Surface,
        contentColor = CtrlColors.Text,
        tonalElevation = 0.dp,
        scrimColor = CtrlColors.Scrim,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CtrlColors.ControlBorder),
            )
        },
        content = { SheetBars(); content() },
    )
}

/** A sheet is a window of its own, and Material sets the colour of its status bar letters only once: they follow a change between light and dark here. */
@Composable
internal fun SheetBars() {
    val view = androidx.compose.ui.platform.LocalView.current
    val dark = com.vknxworks.truectrl.ui.theme.LocalCtrlColors.current.isDark
    androidx.compose.runtime.SideEffect {
        (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
            androidx.core.view.WindowCompat.getInsetsController(w, view).run { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
        }
    }
}

// ---------- Empty states ----------

/** Centred icon, title and explanation for a screen with nothing to show yet. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    // Scrolls when large text or a short window doesn't fit it all; inside a parent that already scrolls (unbounded
    // height) it has no scrolling of its own: nested scrolling crashes.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxSize()) {
    val minHeight = maxHeight
    val scroll = if (constraints.hasBoundedHeight) {
        Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).heightIn(min = minHeight)
    } else {
        Modifier
    }
    Column(
        Modifier.fillMaxWidth().then(scroll).padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(CtrlColors.Surface).border(1.dp, CtrlColors.CardBorder, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(30.dp), tint = CtrlColors.AccentText) }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = CtrlColors.Muted,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            action()
        }
    }
    }
}
