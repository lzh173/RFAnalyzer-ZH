package com.mantz_it.rfanalyzer.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.compose.collectAsLazyPagingItems
import com.mantz_it.rfanalyzer.database.*
import com.mantz_it.rfanalyzer.ui.composable.BandFilterRow
import com.mantz_it.rfanalyzer.ui.composable.StationCard
import com.mantz_it.rfanalyzer.ui.composable.BandCard
import com.mantz_it.rfanalyzer.ui.composable.BookmarkListCard
import com.mantz_it.rfanalyzer.ui.composable.CopyOrMoveSheet
import com.mantz_it.rfanalyzer.ui.composable.DEFAULT_MIN_BOX_HEIGHT
import com.mantz_it.rfanalyzer.ui.composable.OnlineSourceCard
import com.mantz_it.rfanalyzer.ui.composable.EditBandBookmarkSheet
import com.mantz_it.rfanalyzer.ui.composable.EditBookmarkListSheet
import com.mantz_it.rfanalyzer.ui.composable.EditStationBookmarkSheet
import com.mantz_it.rfanalyzer.ui.composable.ExportSheet
import com.mantz_it.rfanalyzer.ui.composable.IconFrequencyBand
import com.mantz_it.rfanalyzer.ui.composable.IconFrequencyBandOpen
import com.mantz_it.rfanalyzer.ui.composable.LazyColumnWithScrollAwayHeaderElement
import com.mantz_it.rfanalyzer.ui.composable.LocalShowHelp
import com.mantz_it.rfanalyzer.ui.composable.OutlinedEnumDropDown
import com.mantz_it.rfanalyzer.ui.composable.OutlinedListDropDown
import com.mantz_it.rfanalyzer.ui.composable.SettingsActionRow
import com.mantz_it.rfanalyzer.ui.composable.SettingsInfoRow
import com.mantz_it.rfanalyzer.ui.composable.SettingsSection
import com.mantz_it.rfanalyzer.ui.composable.SettingsSwitchRow
import com.mantz_it.rfanalyzer.ui.composable.StationsFilterRow
import com.mantz_it.rfanalyzer.ui.composable.rememberCreateFilePicker
import com.mantz_it.rfanalyzer.ui.composable.rememberOpenFilePicker
import com.mantz_it.rfanalyzer.ui.composable.rememberScrollAwayHeaderState

/**
 * <h1>RF Analyzer - BookmarkManagerScreen</h1>
 *
 * Module:      BookmarkManagerScreen.kt
 * Description: Screen for displaying Bookmarks. Also called the 'Bookmark Manager' inside the App
 *
 * @author Dennis Mantz
 *
 * Copyright (C) 2026 Dennis Mantz
 * License: http://www.gnu.org/licenses/gpl.html GPL version 2 or higher
 */

data class BookmarkManagerScreenActions(
    val tuneTo: ((Station) -> Boolean),
    val moveViewportToBand: ((Band) -> Boolean),
    val openLocation: ((Station) -> Unit),
    val openCallsign: ((callsign: String) -> Unit),
    val startStationProviderDownload: ((OnlineStationProvider) -> Unit),
    val cancelStationProviderDownload: ((OnlineStationProvider) -> Unit),
    val showBookmarkManagerTutorial: (() -> Unit),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkManagerScreen(
    viewModel: BookmarkManagerViewModel,
    bookmarkManagerScreenActions: BookmarkManagerScreenActions,
    onPopBackStack: () -> Unit,
) {
    val page by viewModel.page.collectAsState()
    val tempBackstackNavigationEnabled = viewModel.tempBackNavigationEnabled

    val displayStationsInFft by viewModel.displayStationsInFft.collectAsState()
    val displayBandsInFft by viewModel.displayBandsInFft.collectAsState()
    val useCustomFftStationFilter by viewModel.useCustomFftStationFilter.collectAsState()
    val useCustomFftBandFilter by viewModel.useCustomFftBandFilter.collectAsState()
    val legacyDbAvailable by viewModel.legacyDbAvailable.collectAsState()
    val displayedImportLegacyDialog by viewModel.displayedLegacyImportDialog.collectAsState()
    val displayDefaultBandImportDialog by viewModel.displayDefaultBandImportDialog.collectAsState()

    val stationFilterForList by viewModel.stationFilterForList.collectAsState()
    val stationFilterForFft by viewModel.stationFilterForFft.collectAsState()
    val filteredStationsInFftCount by viewModel.filteredStationsInFftCount.collectAsState()
    val bandFilterForList by viewModel.bandFilterForList.collectAsState()
    val bandFilterForFft by viewModel.bandFilterForFft.collectAsState()
    val filteredBandsInFftCount by viewModel.filteredBandsInFftCount.collectAsState()
    val bookmarkListFilterSearchString by viewModel.bookmarkListFilterSearchString.collectAsState()
    val selectMode = viewModel.selectMode
    val selectedStations = viewModel.selectedStations
    val allVisibleStationsSelected by viewModel.allVisibleStationsSelected.collectAsState()
    val selectedBands = viewModel.selectedBands
    val allVisibleBandsSelected by viewModel.allVisibleBandsSelected.collectAsState()
    val expandedStation = viewModel.expandedStation
    val expandedBand = viewModel.expandedBand
    val expandedBookmarkList = viewModel.expandedBookmarkList
    val expandedOnlineStationProvider = viewModel.expandedOnlineStationProvider
    val itemsToCopyOrMove = viewModel.itemsToCopyOrMove
    val itemsToExport = viewModel.itemsToExport

    var filterRowExpanded by remember { mutableStateOf(false) }
    var restoreWarningDialogShown by remember { mutableStateOf(false) }

    val allBookmarkLists by viewModel.allBookmarkLists.collectAsState(initial = emptyList())
    val stationsWithBookmarkListPagingItems = viewModel.filteredStationsPaging.collectAsLazyPagingItems()
    val bandsWithBookmarkList by viewModel.filteredBands.collectAsState(initial = emptyList())
    val bookmarkListScreenItems by viewModel.bookmarkListScreenItems.collectAsState(initial = emptyList())

    val parsedImportResult by viewModel.parsedImportResult.collectAsState()

    val editedStation by viewModel.editedStation.collectAsState()
    val editedBand by viewModel.editedBand.collectAsState()
    val editedBookmarkList by viewModel.editedBookmarkList.collectAsState()
    val editedStationHasChanges by viewModel.editedStationHasChanges.collectAsState()
    val editedBandHasChanges by viewModel.editedBandHasChanges.collectAsState()

    val bookmarkListScrollState = rememberScrollAwayHeaderState()
    val stationsScrollState = rememberScrollAwayHeaderState()
    val bandsScrollState = rememberScrollAwayHeaderState()

    BackHandler(enabled = tempBackstackNavigationEnabled) {
        viewModel.setPage(StationsPage.BOOKMARKLISTS) // also disables the temp backstack behavior
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { snackbarEvent ->
            val result = snackbarHostState.showSnackbar(
                message = snackbarEvent.message,
                actionLabel = snackbarEvent.buttonText,
                duration = SnackbarDuration.Short
            )
            snackbarEvent.callback?.let { it(result) }
        }
    }

    // When the station filter changes, scroll to the top (otherwise bad performance for large result sets. e.g. eibi)
    LaunchedEffect(stationFilterForList) {
        stationsScrollState.listState.scrollToItem(0, 0)
    }

    val exportBackupFileChooser = rememberCreateFilePicker(
        suggestedFileName = "RFAnalyzer_Stations_Backup.json",
        mimeType = "application/json",
        onAbort = { },
        onFileCreated = { uri -> viewModel.exportBackup(uri) }
    )
    val importBackupFileChooser = rememberOpenFilePicker(
        mimeTypes = arrayOf("application/json"),
        onAbort = { },
        onFileChosen = { uri, _ -> viewModel.importBackup(uri) }
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(page.displayName) },
                navigationIcon = {
                    IconButton(onClick = onPopBackStack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if(page in setOf(StationsPage.BOOKMARKLISTS, StationsPage.SETTINGS)) {
                        val showHelp = LocalShowHelp.current
                        val helpLink = when(page) {
                            StationsPage.BOOKMARKLISTS -> "bookmarks.html#bookmark-manager"
                            StationsPage.SETTINGS -> "bookmarks.html#settings"
                            else -> ""
                        }
                        IconButton(onClick = { showHelp(helpLink) }) { Icon(Icons.Default.Help, contentDescription = "帮助") }
                    }
                    if(page in setOf(StationsPage.STATIONS, StationsPage.BANDS)) {
                        if (selectMode) {
                            IconButton(onClick = viewModel::deleteSelected) { Icon(Icons.Default.Delete, contentDescription = "删除") }
                            IconButton(onClick = {
                                when (page) {
                                    StationsPage.STATIONS -> {
                                        viewModel.setItemsToExportFromSelection(BookmarkListType.STATION)
                                    }
                                    StationsPage.BANDS -> {
                                        viewModel.setItemsToExportFromSelection(BookmarkListType.BAND)
                                    }
                                    else -> {}
                                }
                            }) { Icon(Icons.Default.Upload, contentDescription = "导出") }
                            IconButton(onClick = {
                                when (page) {
                                    StationsPage.STATIONS -> {
                                        viewModel.setItemsToCopyOrMoveFromSelection(BookmarkListType.STATION)
                                    }
                                    StationsPage.BANDS -> {
                                        viewModel.setItemsToCopyOrMoveFromSelection(BookmarkListType.BAND)
                                    }
                                    else -> {}
                                }
                            }) { Icon(Icons.Default.FileCopy, contentDescription = "复制/移动") }
                            if (page == StationsPage.STATIONS) {
                                if (allVisibleStationsSelected)
                                    IconButton(onClick = viewModel::clearSelectionStation) { Icon(imageVector = Icons.Default.Deselect, contentDescription = "取消全选") }
                                else
                                    IconButton(onClick = viewModel::selectAllVisibleStations) { Icon(imageVector = Icons.Default.SelectAll, contentDescription = "全选") }
                            } else {
                                if (allVisibleBandsSelected)
                                    IconButton(onClick = viewModel::clearSelectionBand) { Icon(imageVector = Icons.Default.Deselect, contentDescription = "取消全选") }
                                else
                                    IconButton(onClick = viewModel::selectAllVisibleBands) { Icon(imageVector = Icons.Default.SelectAll, contentDescription = "全选") }
                            }
                        }
                        IconButton(onClick = { viewModel.toggleSelectMode() }) {
                            Icon(Icons.Default.Checklist,
                                contentDescription = "选择模式",
                                modifier = if(selectMode) Modifier.background(MaterialTheme.colorScheme.primary) else Modifier,
                                tint = if(selectMode) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current)
                        }
                    }
                }
            )
        },
        bottomBar = { if (!isLandscape) {
            NavigationBar {
                StationsPage.entries.forEach {
                    NavigationBarItem(
                        selected = it == page,
                        onClick = { viewModel.setPage(it) },
                        icon = { Icon(it.imageVector, it.displayName, modifier = Modifier.size(28.dp)) },
                        label = { Text(it.displayName, style = MaterialTheme.typography.labelLarge) }
                    )
                }
            }
        } },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Row {
                // Navigation Rail in landscape:
                if (isLandscape) {
                    NavigationRail {
                        StationsPage.entries.forEach {
                            NavigationRailItem(
                                selected = it == page,
                                onClick = { viewModel.setPage(it) },
                                icon = { Icon(it.imageVector, it.displayName, modifier = Modifier.size(28.dp)) },
                                label = { Text(it.displayName, style = MaterialTheme.typography.labelLarge) }
                            )
                        }
                    }
                }
                // Content area
                when (page) {
                    StationsPage.BOOKMARKLISTS -> {
                        LazyColumnWithScrollAwayHeaderElement(
                            state = bookmarkListScrollState,
                            lazyColumnContentPaddingValues = PaddingValues(bottom = 96.dp),
                            headerElement = {
                                OutlinedTextField(
                                    value = bookmarkListFilterSearchString,
                                    onValueChange = { viewModel.setBookmarkListFilterSearchString(it) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (bookmarkListFilterSearchString.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.setBookmarkListFilterSearchString("") }) {
                                                Icon(Icons.Default.Clear, contentDescription = "清除")
                                            }
                                        }
                                    },
                                    placeholder = { Text("搜索名称和备注...") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        ) {
                            items(
                                items = bookmarkListScreenItems,
                                key = {
                                    when (it) {
                                        is BookmarkListListItem.Header -> it.title
                                        is BookmarkListListItem.OnlineSource -> it.providerWithSettings.provider.name
                                        is BookmarkListListItem.BookmarkListItem -> it.bookmarkList.id
                                    }
                                }
                            ) { item ->
                                when (item) {
                                    is BookmarkListListItem.Header -> {
                                        Row(verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                                .clickable { item.toggle() }
                                                .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 8.dp)
                                        ) {
                                            Icon(item.icon, contentDescription = item.title)
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.align(Alignment.CenterVertically).padding(start = 8.dp).weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = null,
                                                modifier = Modifier.rotate(if (item.expanded) 180f else 0f)
                                            )
                                        }
                                    }
                                    is BookmarkListListItem.OnlineSource -> {
                                        val downloadState by viewModel.onlineStationProviderDownloadStates.getValue(item.providerWithSettings.provider).stateFlow.collectAsState()
                                        OnlineSourceCard(
                                            providerWithSettings = item.providerWithSettings,
                                            downloadState = downloadState,
                                            expanded = expandedOnlineStationProvider == item.providerWithSettings.provider.dbId,
                                            onExpand = { viewModel.expandOnlineStationProvider(item.providerWithSettings.provider) },
                                            onActionDisplay = {
                                                viewModel.setPageAndEnableTempBackNavigation(StationsPage.STATIONS)
                                                viewModel.setStationFilterForList(
                                                    viewModel.stationFilterForList.value.copy(
                                                        bookmarkLists = emptySet(),
                                                        sources = setOf(item.providerWithSettings.provider.type)
                                                    )
                                                )
                                            },
                                            onActionSetEnable = { viewModel.setOnlineStationProviderAutoUpdateEnable(item.providerWithSettings.provider, it) },
                                            onAutoUpdateIntervalChanged = { viewModel.setOnlineStationProviderAutoUpdateInterval(item.providerWithSettings.provider, it) },
                                            onActionStartDownload = { bookmarkManagerScreenActions.startStationProviderDownload(item.providerWithSettings.provider) },
                                            onActionCancelDownload = { bookmarkManagerScreenActions.cancelStationProviderDownload(item.providerWithSettings.provider) },
                                            onActionClear = { viewModel.clearOnlineCache(item.providerWithSettings.provider) },
                                            helpLink = when(item.providerWithSettings.provider) {
                                                OnlineStationProvider.EIBI -> "bookmarks.html#eibi-database"
                                                OnlineStationProvider.POTA -> "bookmarks.html#pota-spots"
                                                OnlineStationProvider.SOTA -> "bookmarks.html#sota-spots"
                                            }
                                        )
                                    }
                                    is BookmarkListListItem.BookmarkListItem -> {
                                        BookmarkListCard(
                                            bookmarkList = item.bookmarkList,
                                            expanded = item.bookmarkList.id == expandedBookmarkList,
                                            onExpand = { viewModel.expandBookmarkList(item.bookmarkList) },
                                            onGotoBookmarkList = {
                                                if (item.bookmarkList.type == BookmarkListType.STATION) {
                                                    viewModel.setPageAndEnableTempBackNavigation(StationsPage.STATIONS)
                                                    viewModel.setStationFilterForList(
                                                        viewModel.stationFilterForList.value.copy(
                                                            bookmarkLists = setOf(item.bookmarkList.id),
                                                            sources = setOf(SourceProvider.BOOKMARK)
                                                        )
                                                    )
                                                } else {
                                                    viewModel.setPageAndEnableTempBackNavigation(StationsPage.BANDS)
                                                    viewModel.setBandFilterForList(
                                                        viewModel.bandFilterForList.value.copy(
                                                            bookmarkLists = setOf(item.bookmarkList.id)
                                                        )
                                                    )
                                                }
                                            },
                                            onEdit = {
                                                viewModel.setEditedBookmarkList(item.bookmarkList)
                                            },
                                            onDelete = { viewModel.requestDeleteBookmarkList(item.bookmarkList) },
                                            onCopyOrMove = { viewModel.setItemsToCopyOrMoveFromBookmarkList(item.bookmarkList) },
                                            onExport = { viewModel.setItemsToExportFromBookmarkList(item.bookmarkList) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    StationsPage.STATIONS -> {
                        LazyColumnWithScrollAwayHeaderElement(
                            state = stationsScrollState,
                            lazyColumnContentPaddingValues = PaddingValues(bottom = 96.dp),
                            headerElement = {
                                StationsFilterRow(
                                    filter = stationFilterForList,
                                    allBookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.STATION },
                                    expanded = filterRowExpanded,
                                    onExpandChange = { filterRowExpanded = !filterRowExpanded },
                                    onFilterChanged = { viewModel.setStationFilterForList(it) },
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        ) {
                            items(
                                stationsWithBookmarkListPagingItems.itemCount,
                                key = { index -> stationsWithBookmarkListPagingItems[index]?.station?.id ?: index }
                            ) { index ->
                                val item = stationsWithBookmarkListPagingItems[index]
                                if(item != null) {
                                    val (station, bookmarkList) = item
                                    StationCard(
                                        station = station,
                                        bookmarkList = bookmarkList,
                                        expanded = expandedStation == station.id,
                                        selected = selectedStations.contains(station.id),
                                        onExpand = { viewModel.expandStation(station) },
                                        selectMode = selectMode,
                                        onSelectToggle = { viewModel.selectToggleStation(station) },
                                        onTuneTo = {
                                            if (bookmarkManagerScreenActions.tuneTo(station))
                                                onPopBackStack()
                                        },
                                        onToggleFavorite = { viewModel.updateStation(station.copy(favorite = !station.favorite)) },
                                        onDelete = { viewModel.deleteStation(station) },
                                        onEdit = {
                                            viewModel.setEditedStationHasChanges(false)
                                            viewModel.setEditedStation(station)
                                        },
                                        onCopyOrMove = {
                                            viewModel.setItemsToCopyOrMove(listOf(StationWithBookmarkList(station, bookmarkList)), BookmarkListType.STATION)
                                        },
                                        openLocation = bookmarkManagerScreenActions.openLocation,
                                        openCallsign = bookmarkManagerScreenActions.openCallsign,
                                        onExport = {
                                            viewModel.setItemsToExport(listOf(StationWithBookmarkList(station, bookmarkList)), BookmarkListType.STATION)
                                        },
                                    )
                                }
                            }
                        }
                    }
                    StationsPage.BANDS -> {
                        LazyColumnWithScrollAwayHeaderElement(
                            state = bandsScrollState,
                            lazyColumnContentPaddingValues = PaddingValues(bottom = 96.dp),
                            headerElement = {
                                BandFilterRow(
                                    filter = bandFilterForList,
                                    allBookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.BAND },
                                    expanded = filterRowExpanded,
                                    onExpandChange = {filterRowExpanded = !filterRowExpanded},
                                    onFilterChanged = { viewModel.setBandFilterForList(it) },
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        ) {
                            items(bandsWithBookmarkList, key = { it.band.id }) { (band, bookmarkList) ->
                                BandCard(
                                    band = band,
                                    bookmarkList = bookmarkList,
                                    expanded = expandedBand == band.id,
                                    selected = selectedBands.contains(band.id),
                                    onExpand = { viewModel.expandBand(band) },
                                    selectMode = selectMode,
                                    onSelectToggle = { viewModel.selectToggleBand(band) },
                                    onTuneTo = {
                                        if (bookmarkManagerScreenActions.moveViewportToBand(band))
                                            onPopBackStack()
                                    },
                                    onToggleFavorite = { viewModel.updateBand(band.copy(favorite = !band.favorite)) },
                                    onDelete = { viewModel.deleteBand(band) },
                                    onEdit = {
                                        viewModel.setEditedBandHasChanges(false)
                                        viewModel.setEditedBand(band)
                                    },
                                    onCopyOrMove = { viewModel.setItemsToCopyOrMove(listOf(BandWithBookmarkList(band, bookmarkList)), BookmarkListType.BAND) },
                                    onExport = {
                                        viewModel.setItemsToExport(listOf(BandWithBookmarkList(band, bookmarkList)), BookmarkListType.BAND)
                                    },
                                )
                            }
                        }
                    }
                    StationsPage.SETTINGS -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp)
                        ) {

                            // --- Section: Display Settings -------------------------------------------------
                            item {
                                SettingsSection(title = "显示电台")
                            }
                            item {
                                SettingsSwitchRow(
                                    title = "在FFT中显示电台",
                                    description = "在FFT频谱视图中显示电台标签",
                                    isChecked = displayStationsInFft,
                                    onCheckedChange = viewModel::setDisplayStationsInFft
                                )
                            }
                            if (displayStationsInFft) {
                                item {
                                    SettingsSwitchRow(
                                        title = "FFT自定义筛选",
                                        description = "启用后可指定FFT频谱视图中电台标签的自定义筛选器（独立于书签管理器列表中的筛选器）",
                                        isChecked = useCustomFftStationFilter,
                                        onCheckedChange = viewModel::setUseCustomFftStationFilter
                                    )
                                }
                                item {
                                    AnimatedVisibility(
                                        visible = useCustomFftStationFilter,
                                        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                                        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 40.dp, end = 16.dp, top = 6.dp, bottom = 12.dp),
                                        ) {
                                            Text("配置仅用于FFT显示的筛选器（FFT频谱视图中的标签仅在匹配此筛选器时显示）：",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                            StationsFilterRow(
                                                filter = stationFilterForFft,
                                                allBookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.STATION },
                                                expanded = true,
                                                onExpandChange = { },
                                                onFilterChanged = { viewModel.setStationFilterForFft(it) },
                                                alwaysExpanded = true,
                                            )
                                            Text("筛选匹配 $filteredStationsInFftCount 个电台书签。")
                                        }
                                    }
                                }
                            }

                            item {
                                SettingsSection(title = "显示波段")
                            }
                            item {
                                SettingsSwitchRow(
                                    title = "在FFT中显示波段",
                                    description = "在FFT频谱视图中显示波段标签",
                                    isChecked = displayBandsInFft,
                                    onCheckedChange = viewModel::setDisplayBandsInFft
                                )
                            }
                            if (displayBandsInFft) {
                                item {
                                    SettingsSwitchRow(
                                        title = "FFT自定义筛选",
                                        description = "启用后可指定FFT频谱视图中波段标签的自定义筛选器（独立于书签管理器列表中的筛选器）",
                                        isChecked = useCustomFftBandFilter,
                                        onCheckedChange = viewModel::setSynchronizeBandFilters
                                    )
                                }
                                item {
                                    AnimatedVisibility(
                                        visible = useCustomFftBandFilter,
                                        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                                        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 40.dp, end = 16.dp, top = 6.dp, bottom = 12.dp),
                                        ) {
                                            Text("配置仅用于FFT显示的筛选器（FFT频谱视图中的标签仅在匹配此筛选器时显示）：",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                            BandFilterRow(
                                                filter = bandFilterForFft,
                                                allBookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.BAND },
                                                expanded = true,
                                                onExpandChange = { },
                                                onFilterChanged = { viewModel.setBandFilterForFft(it) },
                                                alwaysExpanded = true,
                                            )
                                            Text("筛选匹配 $filteredBandsInFftCount 个波段书签。")
                                        }
                                    }
                                }
                            }

                            // --- Section: Backup / Restore -------------------------------------------------
                            item {
                                SettingsSection(title = "备份与还原")
                            }

                            item {
                                SettingsActionRow(
                                    title = "导出数据库备份",
                                    description = "备份整个RF Analyzer数据库",
                                    icon = Icons.Default.Upload,
                                    onClick = exportBackupFileChooser
                                )
                            }

                            item {
                                SettingsActionRow(
                                    title = "从备份还原",
                                    description = "导入之前导出的JSON备份",
                                    icon = Icons.Default.Download,
                                    onClick = { restoreWarningDialogShown = true }
                                )
                            }

                            // --- Section: Import / Export -------------------------------------------------
                            item {
                                SettingsSection(title = "导入与导出")
                            }

                            item {
                                val importStationsFileChooser = rememberOpenFilePicker(
                                    mimeTypes = arrayOf(
                                        "application/json", "text/xml",
                                        "text/csv", "application/octet-stream", "*/*"
                                    ),
                                    onAbort = { },
                                    onFileChosen = { uri, _ -> viewModel.startImport(uri) }
                                )
                                SettingsActionRow(
                                    title = "导入电台/波段",
                                    icon = Icons.Default.FileOpen,
                                    onClick = importStationsFileChooser
                                )
                            }

                            item {
                                SettingsActionRow(
                                    title = "导入默认波段计划",
                                    icon = IconFrequencyBandOpen,
                                    onClick = viewModel::showDefaultBandImportDialog
                                )
                            }

                            if(legacyDbAvailable) {
                                item {
                                    SettingsActionRow(
                                        title = "导入旧版(RF Analyzer 1.13)",
                                        icon = Icons.Default.History,
                                        onClick = viewModel::startImportLegacy
                                    )
                                }
                            }

                            item {
                                SettingsInfoRow(
                                    text = buildAnnotatedString {
                                        append("可以从各自的列表中通过导出按钮导出电台、波段和整个列表 ")
                                        appendInlineContent("exportIcon", "[导出]")
                                        append("。")
                                    },
                                    inlineContent = mapOf(
                                        "exportIcon" to InlineTextContent(
                                            Placeholder(
                                                width = 16.sp,
                                                height = 16.sp,
                                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Upload,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    )
                                )
                            }

                            // --- Section: Tutorial -------------------------------------------------
                            item {
                                SettingsSection(title = "教程")
                            }

                            item {
                                SettingsActionRow(
                                    title = "显示书签管理器教程",
                                    icon = Icons.Default.Info,
                                    onClick = bookmarkManagerScreenActions.showBookmarkManagerTutorial
                                )
                            }
                        }
                    }
                }
            }

            // Floating elements (FAB, sheets, dialogs, etc)
            if (page in setOf(StationsPage.STATIONS, StationsPage.BANDS, StationsPage.BOOKMARKLISTS) &&
                editedStation == null && editedBand == null && editedBookmarkList == null
            ) {
                FloatingActionButton(
                    onClick = {
                        when(page) {
                            StationsPage.STATIONS -> {
                                val newBookmarkList =
                                    if (stationFilterForList.bookmarkLists.size == 1 && stationFilterForList.sources.size == 1) // only exactly one bookmarkList in the filter
                                        stationFilterForList.bookmarkLists.firstOrNull()
                                    else allBookmarkLists.firstOrNull { it.type == BookmarkListType.STATION }?.id
                                viewModel.setEditedStationHasChanges(false)
                                viewModel.setEditedStationToNewWithDefaults(newBookmarkList)
                            }
                            StationsPage.BANDS -> {
                                val newBookmarkList =
                                    if (bandFilterForList.bookmarkLists.size == 1) // only exactly one bookmarkList in the filter
                                        bandFilterForList.bookmarkLists.firstOrNull()
                                    else allBookmarkLists.firstOrNull { it.type == BookmarkListType.BAND }?.id
                                viewModel.setEditedBandHasChanges(false)
                                viewModel.setEditedBandToNewWithDefaults(newBookmarkList)
                            }
                            StationsPage.BOOKMARKLISTS -> {
                                viewModel.setEditedBookmarkList(BookmarkList())
                            }
                            else -> Unit
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                ) { Icon(Icons.Default.Add, contentDescription = "添加") }
            }

            // Restore Warning Dialog
            if (restoreWarningDialogShown) {
                AlertDialog(
                    onDismissRequest = { restoreWarningDialogShown = false },
                    title = { Text("数据丢失警告") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "您即将从备份文件还原书签数据库。此操作将不可恢复地删除当前数据库。\n\n强烈建议先创建备份：",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable(onClick = exportBackupFileChooser),
                                shape = MaterialTheme.shapes.large,
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "创建备份",
                                        modifier = Modifier.size(32.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text(text = "创建备份", style = MaterialTheme.typography.titleMedium)
                                        Text(text = "创建当前书签数据库的备份。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "仅在您准备好删除当前数据库后继续：",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable(onClick = { restoreWarningDialogShown=false; importBackupFileChooser() }),
                                shape = MaterialTheme.shapes.large,
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Upload,
                                        contentDescription = "还原数据库",
                                        modifier = Modifier.size(32.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text(text = "还原数据库", style = MaterialTheme.typography.titleMedium)
                                        Text(text = "从之前的备份文件还原书签数据库。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { restoreWarningDialogShown = false }) { Text("取消") }
                    }
                )
            }

            // Display the Import Confirmation Sheet when a result is ready
            if (parsedImportResult != null) {
                ImportConfirmationSheet(
                    parsedImport = parsedImportResult!!,
                    allBookmarkLists = allBookmarkLists,
                    onConfirm = { option, targetStationBookmarkList, targetBandBookmarkList, prefix ->
                        viewModel.confirmImport(option, targetStationBookmarkList, targetBandBookmarkList, prefix)
                    },
                    onDismiss = { viewModel.dismissImport() },
                    onReparse = { format -> viewModel.reparseWithFormat(format) },
                )
            }

            // Display edit sheets
            val tmpEditedStation = editedStation
            if (tmpEditedStation != null) {
                EditStationBookmarkSheet(
                    station = tmpEditedStation,
                    bookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.STATION },
                    isUnsafed = editedStationHasChanges,
                    onSave = { station -> viewModel.insertStation(station) },
                    onSaveTmp = { viewModel.setEditedStation(it); viewModel.setEditedStationHasChanges(true)},
                    onDismiss = { viewModel.setEditedStation(null); viewModel.setEditedStationHasChanges(false) },
                    onCreateNewBookmarkList = { viewModel.setEditedBookmarkList(BookmarkList(type = BookmarkListType.STATION)) }
                )
            }
            val tmpEditedBand = editedBand
            if (tmpEditedBand != null) {
                EditBandBookmarkSheet(
                    band = tmpEditedBand,
                    bookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.BAND },
                    isUnsafed = editedBandHasChanges,
                    onSave = { band -> viewModel.insertBand(band) },
                    onSaveTmp = { viewModel.setEditedBand(it); viewModel.setEditedBandHasChanges(true) },
                    onDismiss = { viewModel.setEditedBand(null); viewModel.setEditedBandHasChanges(false) },
                    onCreateNewBookmarkList = { viewModel.setEditedBookmarkList(BookmarkList(type = BookmarkListType.BAND, name = "")) }
                )
            }
            val tmpEditedBookmarkList = editedBookmarkList
            if (tmpEditedBookmarkList != null) {
                EditBookmarkListSheet(
                    bookmarkList = tmpEditedBookmarkList,
                    onSave = { bookmarkList -> viewModel.insertBookmarkList(bookmarkList) },
                    onDismiss = { viewModel.setEditedBookmarkList(null) }
                )
            }

            itemsToCopyOrMove?.let { (items, type) ->
                CopyOrMoveSheet(
                    itemsWithBookmarkList = items,
                    itemType = type,
                    bookmarkLists = allBookmarkLists.filter { it.type == type },
                    onCopy = { targetBookmarkList -> viewModel.confirmItemsToCopyOrMove(targetBookmarkList, true) },
                    onMove = { targetBookmarkList -> viewModel.confirmItemsToCopyOrMove(targetBookmarkList, false) },
                    onDismiss = { viewModel.setItemsToCopyOrMove(null, null) }
                )
            }

            itemsToExport?.let { (items, type) ->
                ExportSheet(
                    itemsWithBookmarkList = items,
                    itemType = type,
                    onExport = { uri -> viewModel.confirmItemsToExport(uri) },
                    onDismiss = { viewModel.setItemsToExport(null, null) },
                )
            }

            // Delete Confirmation Dialog
            viewModel.pendingDelete?.let { request ->
                val message = when (request) {
                    is DeleteRequest.DeleteStations ->
                        "删除 ${request.stationIds.size} 个电台？"
                    is DeleteRequest.DeleteBands ->
                        "删除 ${request.bandIds.size} 个波段？"
                    is DeleteRequest.DeleteBookmarkList ->
                        "删除列表“${request.bookmarkList.name}”（包含 ${request.count} 个${request.bookmarkList.type.displayName}）？"
                }
                AlertDialog(
                    onDismissRequest = viewModel::cancelDelete,
                    title = { Text("确认删除") },
                    text = { Text(message) },
                    confirmButton = {
                        TextButton(onClick = viewModel::confirmDelete) { Text("删除") }
                    },
                    dismissButton = {
                        TextButton(onClick = viewModel::cancelDelete) { Text("取消") }
                    }
                )
            }

            // Import Legacy DB Dialog (if it has not been shown)
            if (!displayedImportLegacyDialog && legacyDbAvailable) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissImportLegacyDialog() },
                    title = { Text("导入旧书签？") },
                    text = { Text("发现旧版RF Analyzer 1.13应用的书签数据库。导入到RF Analyzer 2？\n\n提示：导入选项也可在'设置'中找到。") },
                    confirmButton = {
                        TextButton(onClick = { viewModel.startImportLegacy() }) {
                            Text("导入")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissImportLegacyDialog() }) {
                            Text("跳过")
                        }
                    }
                )
            } else if (displayDefaultBandImportDialog) {
                ImportBandPlansDialog(
                    onStartImport = { importAmateur, importOther, region ->
                        viewModel.importBandPlans(importOther, importAmateur, region)
                    },
                    onDismiss = { viewModel.dismissDefaultBandImportDialog() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportConfirmationSheet(
    parsedImport: ParsedImport,
    allBookmarkLists: List<BookmarkList>,
    onConfirm: (option: ImportOption, targetStationBookmarkList: BookmarkList?, targetBandBookmarkList: BookmarkList?, prefix: String) -> Unit,
    onDismiss: () -> Unit,
    onReparse: (ImportFormat) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("导入预览", style = MaterialTheme.typography.titleLarge)

            // Status and Format Selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("检测到格式：", modifier = Modifier.weight(1f))
                var formatDropdownExpanded by remember { mutableStateOf(false) }
                Box {
                    TextButton(onClick = { formatDropdownExpanded = true }) {
                        Text(parsedImport.detectedFormat.name)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = formatDropdownExpanded,
                        onDismissRequest = { formatDropdownExpanded = false }
                    ) {
                        ImportFormat.entries.filter { it != ImportFormat.UNKNOWN }.forEach { format ->
                            DropdownMenuItem(
                                text = { Text(format.name) },
                                onClick = {
                                    onReparse(format)
                                    formatDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Display parsing result
            if (parsedImport.status == ParseStatus.SUCCESS) {
                Text("找到 ${parsedImport.bookmarkLists.size} 个列表（包含 ${parsedImport.stations.size} 个电台和 ${parsedImport.bands.size} 个波段）：")
                if (parsedImport.bookmarkLists.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        parsedImport.bookmarkLists.take(10).forEach { bookmarkList ->
                            SuggestionChip(onClick = {}, label = { Text(bookmarkList.name) })
                        }
                        if (parsedImport.bookmarkLists.size > 10) SuggestionChip(onClick = {}, label = { Text("...") } )
                    }
                }
            } else {
                Text(
                    "错误：${parsedImport.errorMessage}",
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (parsedImport.status == ParseStatus.SUCCESS) {
                // Import Options
                var selectedOption by remember { mutableStateOf(ImportOption.IMPORT_AS_IS) }
                var targetStationBookmarkList by remember { mutableStateOf<BookmarkList?>(allBookmarkLists.firstOrNull { it.type == BookmarkListType.STATION }) }
                var targetBandBookmarkList by remember { mutableStateOf<BookmarkList?>(allBookmarkLists.firstOrNull { it.type == BookmarkListType.BAND }) }
                var prefix by remember { mutableStateOf("") }

                Text("导入选项", style = MaterialTheme.typography.titleMedium)
                OutlinedEnumDropDown(
                    label = "导入模式",
                    enumClass = ImportOption::class,
                    getDisplayName = { it.label },
                    selectedEnum = selectedOption,
                    onSelectionChanged = { selectedOption = it },
                    modifier = Modifier.fillMaxWidth().height(DEFAULT_MIN_BOX_HEIGHT),
                    background = MaterialTheme.colorScheme.surfaceContainerLow,
                    helpSubPath = "bookmarks.html#import-mode"
                )
                Text(
                    text = selectedOption.description,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 16.dp)
                )

                if (selectedOption == ImportOption.IMPORT_WITH_PREFIX) {
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = { prefix = it },
                        label = { Text("列表名称前缀") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        singleLine = true,
                    )
                }

                if (selectedOption == ImportOption.IMPORT_INTO_SINGLE) {

                    if (parsedImport.stations.isNotEmpty()) {
                        val stationBookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.STATION }
                        OutlinedListDropDown(
                            label = "电台的目标列表",
                            items = stationBookmarkLists,
                            getDisplayName = { it?.name ?: "<none>" },
                            selectedItem = targetStationBookmarkList,
                            onSelectionChanged = { targetStationBookmarkList = it },
                            modifier = Modifier.fillMaxWidth().height(DEFAULT_MIN_BOX_HEIGHT).padding(top = 8.dp),
                            background = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    }

                    if (parsedImport.bands.isNotEmpty()) {
                        val bandBookmarkLists = allBookmarkLists.filter { it.type == BookmarkListType.BAND }
                        OutlinedListDropDown(
                            label = "波段的目标列表",
                            items = bandBookmarkLists,
                            getDisplayName = { it?.name ?: "<none>" },
                            selectedItem = targetBandBookmarkList,
                            onSelectionChanged = { targetBandBookmarkList = it },
                            modifier = Modifier.fillMaxWidth().height(DEFAULT_MIN_BOX_HEIGHT).padding(top = 8.dp),
                            background = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    }
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { onConfirm(selectedOption, targetStationBookmarkList, targetBandBookmarkList, prefix) }) {
                        Text("导入")
                    }
                }
            }
        }
    }
}

@Composable
fun ImportBandPlansDialog(
    onStartImport: (
        importAmateur: Boolean,
        importOther: Boolean,
        region: Int
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var importAmateur by remember { mutableStateOf(true) }
    var importOther by remember { mutableStateOf(true) }
    var selectedRegion by remember { mutableStateOf(1) }

    val regions = listOf(
        Pair("区域1", "非洲、欧洲、中东和北亚"),
        Pair("区域2", "美洲"),
        Pair("区域3", "亚洲及太平洋")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "导入波段计划",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Text(
                    text = "选择要导入到书签数据库的波段计划：",
                    style = MaterialTheme.typography.bodyMedium
                )

                // --- Amateur Radio checkbox ---
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = importAmateur,
                        onCheckedChange = { importAmateur = it }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "业余无线电波段计划",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // --- Region selection (only if Amateur is enabled) ---
                if (importAmateur) {
                    Column(
                        modifier = Modifier.padding(start = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        regions.forEachIndexed { index, region ->
                            Row(verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedRegion = index + 1 }
                            ) {
                                RadioButton(
                                    selected = selectedRegion == index + 1,
                                    onClick = { selectedRegion = index + 1 }
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(text = region.first, style = MaterialTheme.typography.bodyMedium)
                                    Text(text = region.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                Divider()

                // --- ISM / Maritime / Air checkbox ---
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = importOther,
                        onCheckedChange = { importOther = it }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ISM、海事和航空波段计划",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = importAmateur || importOther,
                onClick = {
                    onStartImport(importAmateur, importOther, selectedRegion)
                }
            ) {
                Text("开始导入")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}
