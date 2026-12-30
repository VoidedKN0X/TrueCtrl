package com.vknxworks.truectrl.ui.storage

import com.vknxworks.truectrl.ui.components.textLines
import androidx.compose.ui.graphics.Color
import com.vknxworks.truectrl.ui.theme.CtrlShapes
import com.vknxworks.truectrl.ui.theme.CtrlColors
import com.vknxworks.truectrl.ui.components.ctrlSegmentColors
import com.vknxworks.truectrl.ui.components.ctrlSegmentShape
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.data.storage.DiskInfo
import com.vknxworks.truectrl.data.storage.PoolDetail
import com.vknxworks.truectrl.ui.components.CardSlice
import com.vknxworks.truectrl.ui.components.ConnectionBanner
import com.vknxworks.truectrl.ui.components.EmptyState
import com.vknxworks.truectrl.ui.components.LocalBottomClearance
import com.vknxworks.truectrl.ui.components.PollWhileVisible
import com.vknxworks.truectrl.ui.components.StaleBanner
import com.vknxworks.truectrl.ui.components.TabTitle
import com.vknxworks.truectrl.ui.components.UsageBar
import com.vknxworks.truectrl.ui.components.formatBytes
import com.vknxworks.truectrl.ui.components.percent
import com.vknxworks.truectrl.ui.components.usageColor
import com.vknxworks.truectrl.ui.nav.DatasetRoute
import com.vknxworks.truectrl.ui.nav.DiskRoute
import com.vknxworks.truectrl.ui.nav.LocalNavigator
import com.vknxworks.truectrl.ui.nav.PoolRoute
import com.vknxworks.truectrl.ui.theme.Gutter
import kotlinx.coroutines.launch

private const val POLL_MS = 30_000L

/** Pools, datasets and disks. */
@Composable
fun StorageScreen() {
    val c = LocalContext.current.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val state by c.storage.state.collectAsStateWithLifecycle()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val server = active?.server
    var section by rememberSaveable { mutableStateOf(0) }
    var refreshing by remember { mutableStateOf(false) }

    val datasets by c.datasets.state.collectAsStateWithLifecycle()

    PollWhileVisible(listOf(server?.id, access.generation, section == 1), POLL_MS) {
        if (section == 1) {
            c.datasets.refresh()
            c.datasets.state.value.error == null
        } else {
            c.storage.refresh()
            c.storage.state.value.error == null
        }
    }
    val lifecycle = LocalLifecycleOwner.current
    LaunchedEffect(server?.id, access.generation, lifecycle) {
        lifecycle.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { c.storage.followScans() }
    }

    val snapshot = state.snapshot
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        TabTitle(stringResource(R.string.tab_storage))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Gutter)) {
            listOf(R.string.storage_pools, R.string.storage_datasets, R.string.storage_disks).forEachIndexed { i, label ->
                SegmentedButton(selected = section == i, onClick = { section = i }, shape = ctrlSegmentShape(i, 3), colors = ctrlSegmentColors()) {
                    com.vknxworks.truectrl.ui.components.SegmentLabel(stringResource(label))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        val err = if (section == 1) datasets.error else state.error
        val updatedAt = if (section == 1) datasets.updatedAt else state.updatedAt
        if (!access.connected && access.error != null) {
            ConnectionBanner()
        } else if (err != null && updatedAt > 0) {
            StaleBanner(updatedAt, err, server?.host.orEmpty()) {
                scope.launch { if (section == 1) c.datasets.refresh() else c.storage.refresh() }
            }
        }
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = {
                refreshing = true
                scope.launch {
                    if (!access.connected) c.sessions.reconnect()
                    if (section == 1) c.datasets.refresh() else c.storage.refresh()
                    refreshing = false
                }
            },
            modifier = Modifier.weight(1f),
        ) {
            val bottom = PaddingValues(bottom = LocalBottomClearance.current + 16.dp)
            // Grouped once per loaded list, not on every redraw of the list.
            val datasetList = datasets.datasets
            val byPool = remember(datasetList) { datasetList.groupBy { it.pool } }
            val uniqueDatasets = remember(datasetList) { datasetList.mapTo(HashSet()) { it.id }.size == datasetList.size }
            val diskList = snapshot.disks
            val uniqueDisks = remember(diskList) { diskList.mapTo(HashSet()) { it.name }.size == diskList.size }
            when {
                section == 1 && datasets.updatedAt == 0L -> EmptyState(
                    Icons.Outlined.Folder,
                    stringResource(if (access.loading || datasets.loading) R.string.overview_loading else R.string.overview_not_loaded),
                    stringResource(R.string.storage_loading_body, server?.name.orEmpty()),
                    Modifier.fillMaxSize().padding(bottom = LocalBottomClearance.current),
                )
                section == 1 && datasets.datasets.isEmpty() -> EmptyState(
                    Icons.Outlined.Folder,
                    stringResource(R.string.datasets_none),
                    stringResource(R.string.datasets_none_body),
                    Modifier.fillMaxSize().padding(bottom = LocalBottomClearance.current),
                )
                section == 1 -> LazyColumn(Modifier.fillMaxSize(), state = com.vknxworks.truectrl.ui.nav.rememberTabTopList(com.vknxworks.truectrl.ui.nav.StorageRoute), contentPadding = bottom) {
                    byPool.forEach { (pool, list) ->
                        itemsIndexed(
                            list,
                            // The dataset's path is its name on the server; the position is used if one is ever repeated.
                            key = { i, d -> if (uniqueDatasets) "ds-" + d.id else "ds-pool-$pool-$i" },
                            contentType = { _, _ -> "dataset" },
                        ) { i, d ->
                            val first = i == 0
                            val last = i == list.lastIndex
                            CardSlice(
                                first,
                                last,
                                Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = if (first) 8.dp else 0.dp, bottom = if (last) 8.dp else 0.dp),
                            ) {
                                Column(Modifier.padding(top = if (first) 4.dp else 0.dp, bottom = if (last) 4.dp else 0.dp)) {
                                    DatasetTreeRow(d, level = d.depth) { nav.navigate(DatasetRoute(d.id)) }
                                }
                            }
                        }
                    }
                }
                state.updatedAt == 0L -> EmptyState(
                    Icons.Outlined.Storage,
                    stringResource(if (access.loading || state.loading) R.string.overview_loading else R.string.overview_not_loaded),
                    stringResource(R.string.storage_loading_body, server?.name.orEmpty()),
                    Modifier.fillMaxSize().padding(bottom = LocalBottomClearance.current),
                )
                section == 0 && snapshot.pools.isEmpty() -> EmptyState(
                    Icons.Outlined.Storage,
                    stringResource(R.string.pools_none),
                    stringResource(R.string.pools_none_body),
                    Modifier.fillMaxSize().padding(bottom = LocalBottomClearance.current),
                )
                section == 0 -> LazyColumn(Modifier.fillMaxSize(), state = com.vknxworks.truectrl.ui.nav.rememberTabTopList(com.vknxworks.truectrl.ui.nav.StorageRoute), contentPadding = bottom) {
                    items(snapshot.pools, key = { "pool-" + it.info.id }) { pool ->
                        PoolCard(pool, settings.poolWarnPercent) { nav.navigate(PoolRoute(pool.info.id)) }
                    }
                }
                snapshot.disks.isEmpty() -> EmptyState(
                    Icons.Outlined.Album,
                    stringResource(R.string.disks_none),
                    stringResource(R.string.disks_none_body),
                    Modifier.fillMaxSize().padding(bottom = LocalBottomClearance.current),
                )
                else -> LazyColumn(Modifier.fillMaxSize(), state = com.vknxworks.truectrl.ui.nav.rememberTabTopList(com.vknxworks.truectrl.ui.nav.StorageRoute), contentPadding = bottom) {
                    val disks = snapshot.disks
                    itemsIndexed(
                        disks,
                        // The device name (sda, nvme0n1) identifies a disk; the position is used if one is ever repeated.
                        key = { i, d -> if (uniqueDisks) "disk-" + d.name else "disk-at-$i" },
                        contentType = { _, _ -> "disk" },
                    ) { i, d ->
                        val first = i == 0
                        val last = i == disks.lastIndex
                        CardSlice(
                            first,
                            last,
                            Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = if (first) 8.dp else 0.dp, bottom = if (last) 8.dp else 0.dp),
                        ) {
                            Column(Modifier.padding(top = if (first) 4.dp else 0.dp, bottom = if (last) 4.dp else 0.dp)) {
                                if (i > 0) HorizontalDivider(Modifier.padding(start = 16.dp), color = CtrlColors.CardBorder)
                                DiskRow(d, snapshot.temps[d.name]) { nav.navigate(DiskRoute(d.name)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PoolCard(pool: PoolDetail, warn: Int, onClick: () -> Unit) {
    val info = pool.info
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        shape = CtrlShapes.Card,
        color = Color.Transparent,
        border = null,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp).clip(CtrlShapes.Card).clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Dot(if (info.isOnline && !info.healthy) zfsColor("DEGRADED") else zfsColor(info.status), 12.dp)
                Spacer(Modifier.width(10.dp))
                Text(info.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
                Text(
                    if (info.isOnline && info.healthy) stringResource(R.string.pool_healthy) else info.status,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            UsageBar(info.usedFraction, usageColor(info.usedFraction, warn, accent), height = 6.dp)
            Text(
                stringResource(R.string.pool_usage, formatBytes(info.allocated), formatBytes(info.size), formatBytes(info.free)) +
                    (info.usedFraction?.let { "  ·  " + stringResource(R.string.percent, percent(it)) } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val data = pool.topology["data"].orEmpty()
            val layout = data.groupBy { it.type }.entries.joinToString(", ") { (type, v) -> if (v.size > 1) "${v.size} × $type" else type }
            val disks = pool.allDisks.size
            Text(
                listOfNotNull(
                    layout.takeIf { it.isNotBlank() },
                    if (disks > 0) pluralStringResource(R.plurals.disk_count, disks, disks) else null,
                    info.scan?.takeIf { it.isRunning }?.let {
                        stringResource(if (it.isScrub) R.string.pool_scrubbing else R.string.pool_resilvering, it.percentage.toInt())
                    },
                ).joinToString("  ·  "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DiskRow(d: DiskInfo, temp: Double?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                listOf(d.name, d.model).filter { it.isNotBlank() }.joinToString("  ·  "),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = textLines(1),
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(diskKind(d).takeIf { it.isNotBlank() }, d.pool?.let { stringResource(R.string.disk_in_pool, it) } ?: stringResource(R.string.disk_unused))
                    .joinToString("  ·  "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (temp != null) {
            Spacer(Modifier.width(8.dp))
            Text(formatTemp(temp), style = MaterialTheme.typography.labelLarge, color = tempColor(temp, MaterialTheme.colorScheme.onSurface))
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
