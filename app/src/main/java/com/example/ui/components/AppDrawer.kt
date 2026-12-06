package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.AllAppsSortOrder
import com.example.data.model.AllAppsViewMode
import com.example.data.model.AppCategory
import com.example.data.model.AppFolder
import com.example.data.model.AppItem
import com.example.data.model.LauncherPage
import com.example.data.model.LauncherSettings
import com.example.data.model.WidgetProviderItem
import com.example.data.repository.LauncherIdentityPolicy
import com.example.ui.theme.LumiaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID
import kotlin.math.hypot
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Keep the app/folder gesture alive until a physical UP. Compose's stock
 * detectDragGesturesAfterLongPress can call onDragStart on a stationary hold
 * without calling onDragEnd when that same finger lifts. The drawer needs that
 * release to open its context menu, and must not treat a cancellation as UP.
 */
private suspend fun PointerInputScope.detectDrawerDragAfterLongPress(
    onStart: (Offset) -> Unit,
    onMove: (Offset) -> Unit,
    onRelease: () -> Unit,
    onCancel: () -> Unit
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val pointerId = down.id
        val slop = viewConfiguration.touchSlop
        var lastPosition = down.position
        val aborted = withTimeoutOrNull<Boolean>(viewConfiguration.longPressTimeoutMillis.toLong()) {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == pointerId }
                    ?: return@withTimeoutOrNull true
                if (!change.pressed || event.changes.count { it.pressed } > 1 ||
                    (change.position - down.position).getDistance() > slop
                ) return@withTimeoutOrNull true
                lastPosition = change.position
            }
            @Suppress("UNREACHABLE_CODE")
            false
        }
        if (aborted == true) return@awaitEachGesture

        onStart(lastPosition)
        var released = false
        try {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                if (event.changes.count { it.pressed } > 1) break
                if (!change.pressed) {
                    if (event.type == PointerEventType.Release) {
                        onMove(change.position)
                        change.consume()
                        onRelease()
                        released = true
                    }
                    break
                }
                if (change.position != lastPosition) {
                    lastPosition = change.position
                    change.consume()
                    onMove(change.position)
                }
            }
        } finally {
            if (!released) onCancel()
        }
    }
}

private sealed class GridDrawerEntry {
    abstract val key: String

    data class FolderEntry(
        val folder: AppFolder,
        val apps: List<AppItem>
    ) : GridDrawerEntry() {
        override val key: String = "folder:${folder.id}"
    }

    data class AppEntry(
        val app: AppItem
    ) : GridDrawerEntry() {
        override val key: String = app.drawerKey
    }
}

private enum class GridDropIntent {
    NONE,
    GROUP_INTO_FOLDER,
    CREATE_APP_PAIR_FOLDER,
    REJECT_APP_PAIR_FOLDER,
    REORDER_SLOT
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppDrawer(
    apps: List<AppItem>,
    homePages: List<LauncherPage>,
    settings: LauncherSettings,
    isEditMode: Boolean = false,
    onLaunchApp: (AppItem) -> Unit,
    onPinAppToPage: (AppItem, String) -> Unit,
    installedWidgets: List<WidgetProviderItem> = emptyList(),
    onPinWidgetToPage: (WidgetProviderItem, String) -> Unit = { _, _ -> },
    onMutateSettings: ((LauncherSettings) -> LauncherSettings) -> LauncherSettings,
    onEnterEditMode: () -> Unit = {},
    onOpenDrawerSettings: () -> Unit = onEnterEditMode,
    isDrawerVisible: Boolean = true,
    onDrawerPageEdgesChanged: (Boolean, Boolean) -> Unit = { _, _ -> },
    // The parent pager keeps this session alive when a Lazy source is disposed.
    onAppDragStart: (AppItem, Offset) -> Unit = { _, _ -> },
    onAppDragEnd: (AppItem) -> Boolean = { false },
    onAppDragAbort: (AppItem) -> Unit = {},
    onAppDragRecognizerCancel: (AppItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val accent = LumiaPalette.resolveEffectiveAccent(settings)

    var isAndroidSearchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedAppForMenu by remember { mutableStateOf<AppItem?>(null) }
    var menuAnchor by remember { mutableStateOf(Offset.Zero) }
    var legacyFolderChoicePackage by remember { mutableStateOf<String?>(null) }
    var activeFolderDialog by remember { mutableStateOf<AppFolder?>(null) }

    val searchFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()

    // Bounds tracking for Grid View drag-and-drop grouping & reordering (plain maps so scrolling never triggers snapshot state writes)
    var rootBoxPosition by remember { mutableStateOf(Offset.Zero) }
    var rootWidthPx by remember { mutableStateOf(0f) }
    var visibleDrawerPage by remember { mutableStateOf(0) }
    var dragSourcePage by remember { mutableStateOf(0) }
    var visiblePageKeys by remember { mutableStateOf<Set<String>?>(null) }
    var drawerPageChanging by remember { mutableStateOf(false) }
    var innerPagingActive by remember { mutableStateOf(false) }
    val latestPageEdges by rememberUpdatedState(onDrawerPageEdgesChanged)
    DisposableEffect(Unit) { onDispose { latestPageEdges(false, false) } }
    val gridItemBounds = remember(isAndroidSearchMode) { mutableMapOf<String, Rect>() }

    var draggingEntry by remember { mutableStateOf<GridDrawerEntry?>(null) }
    var dragFingerRootPos by remember { mutableStateOf(Offset.Zero) }
    var dragTotalDistancePx by remember { mutableStateOf(0f) }
    var hoveredTargetKey by remember { mutableStateOf<String?>(null) }
    var activeDropIntent by remember { mutableStateOf(GridDropIntent.NONE) }
    var hoveredCenterKey by remember { mutableStateOf<String?>(null) }
    var centerHoverSinceMs by remember { mutableStateOf(0L) }

    BackHandler(enabled = isAndroidSearchMode || draggingEntry != null || activeFolderDialog != null) {
        when {
            draggingEntry != null -> {
                (draggingEntry as? GridDrawerEntry.AppEntry)?.let { onAppDragAbort(it.app) }
                draggingEntry = null
                hoveredCenterKey = null
                centerHoverSinceMs = 0L
                hoveredTargetKey = null
                activeDropIntent = GridDropIntent.NONE
            }
            activeFolderDialog != null -> activeFolderDialog = null
            isAndroidSearchMode -> {
                isAndroidSearchMode = false
                searchQuery = ""
                keyboardController?.hide()
            }
        }
    }

    LaunchedEffect(isAndroidSearchMode) {
        if (isAndroidSearchMode) {
            try {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
        }
    }

    // The primary search is independent of optional Samsung-only capabilities.
    fun openLocalSearch() {
        searchQuery = ""
        isAndroidSearchMode = true
    }

    fun openNativeFinder(notifyOnFailure: Boolean = true) {
        keyboardController?.hide()
        if (launchSamsungFinder(context, if (isAndroidSearchMode) searchQuery else "")) return

        // Local search is always available even when Samsung rejects the launch.
        if (notifyOnFailure) {
            Toast.makeText(context, "Không mở được Finder Samsung. Dùng tìm kiếm nội bộ.", Toast.LENGTH_SHORT).show()
        }
        if (!isAndroidSearchMode) {
            openLocalSearch()
        } else {
            runCatching { searchFocusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    // Enrich apps with reactive effective category (accounting for customAppCategories overrides)
    val categorizedApps = remember(apps, settings.customAppCategories) {
        apps.map { app ->
            val effectiveCat = app.effectiveCategory(settings.customAppCategories)
            val isCustom = settings.customAppCategories.containsKey(app.packageName)
            if (effectiveCat != app.category || isCustom != app.isCustomCategory) {
                app.copy(category = effectiveCat, isCustomCategory = isCustom)
            } else {
                app
            }
        }
    }

    // A legacy folder slot has no exact identity; prompt if more than one target exists.
    fun launchDrawerApp(app: AppItem) {
        if (app.launcherComponent != null && app.launcherUserSerial != null) {
            onLaunchApp(app)
        } else {
            val choices = categorizedApps.filter { it.packageName == app.packageName }
            when (choices.size) {
                1 -> onLaunchApp(choices.single())
                0 -> onLaunchApp(app)
                else -> legacyFolderChoicePackage = app.packageName
            }
        }
    }

    // Manual folders are the only grouping surface. The master list always includes
    // every installed app, including apps that also appear in a folder.
    val processedApps = remember(
        categorizedApps,
        searchQuery,
        settings.allAppsSortOrder
    ) {
        val filtered = categorizedApps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.label.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true) ||
                app.category.label.contains(searchQuery, ignoreCase = true)

            matchesQuery
        }

        when (settings.allAppsSortOrder) {
            AllAppsSortOrder.CUSTOM, AllAppsSortOrder.NAME_ASC -> filtered.sortedBy { it.label.lowercase(Locale.getDefault()) }
            AllAppsSortOrder.NAME_DESC -> filtered.sortedByDescending { it.label.lowercase(Locale.getDefault()) }
            AllAppsSortOrder.USER_FIRST -> filtered.sortedWith(
                compareBy<AppItem> { it.isSystemApp }.thenBy { it.label.lowercase(Locale.getDefault()) }
            )
        }
    }

    // Build unified Grid entries (Folders + ungrouped Apps, ordered by appDrawerCustomOrder when present)
    val gridEntries = remember(
        processedApps,
        categorizedApps,
        settings.appDrawerFolders,
        settings.appDrawerCustomOrder,
        settings.allAppsSortOrder,
        searchQuery,
        isAndroidSearchMode
    ) {
        if (isAndroidSearchMode) {
            // During active text search, show matching apps directly for fast launching
            processedApps.map { GridDrawerEntry.AppEntry(it) }
        } else {
            val visibleFolders = settings.appDrawerFolders.mapNotNull { folder ->
                val memberApps = folder.appPackages.mapNotNull { pkg ->
                    LauncherIdentityPolicy.legacyFolderSlot(pkg, categorizedApps)
                }
                if (memberApps.isNotEmpty()) {
                    GridDrawerEntry.FolderEntry(folder = folder, apps = memberApps)
                } else {
                    null
                }
            }
            val groupedPkgs = visibleFolders.flatMap { entry -> entry.apps.map { it.packageName } }.toSet()
            val multiTargetPkgs = categorizedApps.groupBy { it.packageName }.filterValues { it.size > 1 }.keys
            // Keep every exact activity/profile discoverable despite a legacy package folder.
            val ungroupedApps = processedApps
                .filter { it.packageName !in groupedPkgs || it.packageName in multiTargetPkgs }
                .map { GridDrawerEntry.AppEntry(it) }

            val combined = visibleFolders + ungroupedApps
            val labelOf: (GridDrawerEntry) -> String = {
                when (it) {
                    is GridDrawerEntry.AppEntry -> it.app.label
                    is GridDrawerEntry.FolderEntry -> it.folder.title
                }.lowercase(Locale.getDefault())
            }
            if (settings.allAppsSortOrder != AllAppsSortOrder.CUSTOM) {
                when (settings.allAppsSortOrder) {
                    AllAppsSortOrder.NAME_ASC -> combined.sortedBy(labelOf)
                    AllAppsSortOrder.NAME_DESC -> combined.sortedByDescending(labelOf)
                    AllAppsSortOrder.USER_FIRST -> combined
                    AllAppsSortOrder.CUSTOM -> combined
                }
            } else if (settings.appDrawerCustomOrder.isEmpty()) {
                combined
            } else {
                val orderMap = settings.appDrawerCustomOrder.withIndex().associate { it.value to it.index }
                combined.sortedWith(
                    compareBy<GridDrawerEntry> { entry ->
                        val legacyAnchor = (entry as? GridDrawerEntry.AppEntry)?.app?.packageName
                            ?.let { "app:$it" }
                        orderMap[entry.key] ?: legacyAnchor?.let { orderMap[it] } ?: Int.MAX_VALUE
                    }.thenBy { it.key }
                )
            }
        }
    }

    // Legacy folders store package-only membership; do not collapse distinct profiles.
    // Count ALL installed app targets, including other categories and user profiles.
    val packageCounts = remember(apps) {
        DrawerFolderMergePolicy.countAllInstalledPackages(apps.map { it.packageName })
    }

    fun createManualFolder(app: AppItem) {
        // Existing folder JSON is package-only. Never silently group multiple targets.
        if (categorizedApps.count { it.packageName == app.packageName } != 1) {
            Toast.makeText(context, "Không thể nhóm ứng dụng trùng hồ sơ", Toast.LENGTH_SHORT).show()
            return
        }
        val folder = AppFolder(
            id = "folder_${UUID.randomUUID()}",
            title = "Thư mục mới",
            appPackages = listOf(app.packageName),
            category = AppCategory.ALL,
            orderIndex = settings.appDrawerFolders.size
        )
        onMutateSettings { latest ->
            val remaining = latest.appDrawerFolders.mapNotNull { old ->
                val packages = old.appPackages.filterNot { it == app.packageName }
                if (packages.isEmpty()) null else old.copy(appPackages = packages)
            }
            latest.copy(
                appDrawerFolders = remaining + folder.copy(orderIndex = latest.appDrawerFolders.size),
                appDrawerCustomOrder = latest.appDrawerCustomOrder + "folder:${folder.id}"
            )
        }
        activeFolderDialog = folder
    }

    fun createAppPairFolder(sourceApp: AppItem, targetApp: AppItem) {
        val decision = DrawerFolderMergePolicy.decide(
            sourceApp.packageName, targetApp.packageName, packageCounts,
            inCenter = true, dwellMs = DrawerFolderMergePolicy.DWELL_MS, isRootGrid = true
        )
        if (decision != DrawerAppMergeDecision.CREATE_FOLDER) {
            Toast.makeText(context, "Không thể nhóm ứng dụng trùng hồ sơ", Toast.LENGTH_SHORT).show()
            return
        }
        val folderId = "folder_${UUID.randomUUID()}"
        val updated = onMutateSettings { latest ->
            createDrawerPairFolder(latest, sourceApp.packageName, targetApp.packageName,
                sourceApp.drawerKey, targetApp.drawerKey, folderId)
        }
        activeFolderDialog = updated.appDrawerFolders.firstOrNull { it.id == folderId }
    }

    fun addAppToExistingFolder(sourceApp: AppItem, targetFolderId: String) {
        if (categorizedApps.count { it.packageName == sourceApp.packageName } != 1) {
            Toast.makeText(context, "Không thể nhóm ứng dụng trùng hồ sơ", Toast.LENGTH_SHORT).show()
            return
        }
        onMutateSettings { latest ->
            if (latest.appDrawerFolders.none { it.id == targetFolderId }) latest else {
                val updatedFolders = latest.appDrawerFolders.mapNotNull { f ->
                    when {
                        f.id == targetFolderId -> f.copy(appPackages = (f.appPackages + sourceApp.packageName).distinct())
                        sourceApp.packageName in f.appPackages -> {
                            val rem = f.appPackages.filterNot { it == sourceApp.packageName }
                            if (rem.isEmpty()) null else f.copy(appPackages = rem)
                        }
                        else -> f
                    }
                }
                latest.copy(appDrawerFolders = updatedFolders)
            }
        }
    }

    fun removeAppFromFolder(app: AppItem, sourceFolderId: String, returnToGrid: Boolean = false) {
        if (categorizedApps.count { it.packageName == app.packageName } != 1) {
            Toast.makeText(context, "Không thể thay đổi ứng dụng trùng hồ sơ", Toast.LENGTH_SHORT).show()
            return
        }
        val updatedSettings = onMutateSettings { latest ->
            removeDrawerFolderMember(latest, sourceFolderId, app.packageName, app.drawerKey,
                gridEntries.map { it.key }, returnToGrid)
        }
        if (updatedSettings.appDrawerFolders.none { it.id == sourceFolderId } ||
            (returnToGrid && updatedSettings.appDrawerFolders.none {
                it.id == sourceFolderId && app.packageName in it.appPackages
            })) activeFolderDialog = null
    }

    fun reorderFolderMember(folderId: String, source: AppItem, target: AppItem) {
        if (source.packageName == target.packageName ||
            categorizedApps.count { it.packageName == source.packageName } != 1 ||
            categorizedApps.count { it.packageName == target.packageName } != 1) return
        onMutateSettings { latest ->
            latest.copy(appDrawerFolders = latest.appDrawerFolders.map { folder ->
                if (folder.id != folderId) folder else {
                    val order = folder.appPackages.toMutableList()
                    val from = order.indexOf(source.packageName)
                    val to = order.indexOf(target.packageName)
                    if (from < 0 || to < 0) folder else {
                        order.add(to, order.removeAt(from))
                        folder.copy(appPackages = order)
                    }
                }
            })
        }
    }

    fun reorderGridEntries(fromKey: String, toKey: String) {
        if (fromKey == toKey) return
        if (settings.allAppsSortOrder != AllAppsSortOrder.CUSTOM) {
            Toast.makeText(context, "Chọn thứ tự tùy chỉnh để di chuyển ứng dụng.", Toast.LENGTH_SHORT).show()
            return
        }
        onMutateSettings { latest ->
            if (latest.allAppsSortOrder != AllAppsSortOrder.CUSTOM) return@onMutateSettings latest
            val currentKeys = (latest.appDrawerCustomOrder + gridEntries.map { it.key }).distinct().toMutableList()
            val fromIdx = currentKeys.indexOf(fromKey)
            val toIdx = currentKeys.indexOf(toKey)
            if (fromIdx == -1 || toIdx == -1) latest else {
                val item = currentKeys.removeAt(fromIdx)
                currentKeys.add(toIdx, item)
                latest.copy(appDrawerCustomOrder = currentKeys)
            }
        }
    }

    fun updateDragHoverTarget(fingerRootPos: Offset, dragged: GridDrawerEntry) {
        // Never resolve a target on a hidden page or while a new viewport is being measured.
        if (isAndroidSearchMode || drawerPageChanging || !isDrawerVisible) {
            hoveredCenterKey = null
            centerHoverSinceMs = 0L
            hoveredTargetKey = null
            activeDropIntent = GridDropIntent.NONE
            return
        }
        val hitEntry = gridItemBounds.entries.firstOrNull { (key, rect) ->
            key != dragged.key && (visiblePageKeys?.contains(key) != false) &&
                rect.width > 0f && rect.height > 0f && rect.contains(fingerRootPos) &&
                gridEntries.any { it.key == key }
        }
        hoveredTargetKey = hitEntry?.key
        val targetApp = gridEntries.firstOrNull { it.key == hitEntry?.key } as? GridDrawerEntry.AppEntry
        val rootGrid = !isAndroidSearchMode
        val inCenter = hitEntry?.value?.let { DrawerFolderMergePolicy.inMergeCenter(it, fingerRootPos) } == true
        val centerCandidate = if (rootGrid && dragged is GridDrawerEntry.AppEntry &&
            targetApp != null && inCenter) hitEntry?.key else null
        if (centerCandidate != hoveredCenterKey) {
            hoveredCenterKey = centerCandidate
            centerHoverSinceMs = if (centerCandidate != null) SystemClock.uptimeMillis() else 0L
        }
        val dwellMs = if (centerCandidate != null) {
            (SystemClock.uptimeMillis() - centerHoverSinceMs).coerceAtLeast(0L)
        } else 0L
        activeDropIntent = when {
            hitEntry == null -> GridDropIntent.NONE
            dragged is GridDrawerEntry.AppEntry && hitEntry.key.startsWith("folder:") ->
                GridDropIntent.GROUP_INTO_FOLDER
            dragged is GridDrawerEntry.AppEntry && targetApp != null -> when (
                DrawerFolderMergePolicy.decide(dragged.app.packageName, targetApp.app.packageName,
                    packageCounts, inCenter, dwellMs, rootGrid)
            ) {
                DrawerAppMergeDecision.CREATE_FOLDER -> GridDropIntent.CREATE_APP_PAIR_FOLDER
                DrawerAppMergeDecision.REJECT_AMBIGUOUS -> GridDropIntent.REJECT_APP_PAIR_FOLDER
                DrawerAppMergeDecision.REORDER -> GridDropIntent.REORDER_SLOT
            }
            else -> GridDropIntent.REORDER_SLOT
        }
    }

    // After a stationary hold, show the grouping preview before the finger lifts.
    LaunchedEffect(hoveredCenterKey, centerHoverSinceMs, draggingEntry?.key) {
        val candidate = hoveredCenterKey
        val dragged = draggingEntry
        if (candidate != null && dragged is GridDrawerEntry.AppEntry) {
            delay(DrawerFolderMergePolicy.DWELL_MS)
            if (hoveredCenterKey == candidate && draggingEntry?.key == dragged.key) {
                updateDragHoverTarget(dragFingerRootPos, dragged)
            }
        }
    }

    fun commitGridDrop(dragged: GridDrawerEntry) {
        if (isAndroidSearchMode || drawerPageChanging || !isDrawerVisible) return
        val app = (dragged as? GridDrawerEntry.AppEntry)?.app
        when (activeDropIntent) {
            GridDropIntent.GROUP_INTO_FOLDER -> if (app != null) {
                val folderId = hoveredTargetKey?.takeIf { it.startsWith("folder:") }?.removePrefix("folder:")
                if (folderId != null) addAppToExistingFolder(app, folderId)
            }
            GridDropIntent.CREATE_APP_PAIR_FOLDER -> if (app != null) {
                val target = gridEntries.firstOrNull { it.key == hoveredTargetKey }
                    as? GridDrawerEntry.AppEntry
                if (target != null) createAppPairFolder(app, target.app)
            }
            GridDropIntent.REJECT_APP_PAIR_FOLDER -> {
                Toast.makeText(context, "Không thể nhóm ứng dụng trùng hồ sơ", Toast.LENGTH_SHORT).show()
            }
            GridDropIntent.REORDER_SLOT -> hoveredTargetKey?.let { target ->
                reorderGridEntries(dragged.key, target)
            }
            GridDropIntent.NONE -> Unit
        }
    }

    LaunchedEffect(innerPagingActive, isAndroidSearchMode, isDrawerVisible) {
        if (!innerPagingActive || isAndroidSearchMode || !isDrawerVisible) {
            visiblePageKeys = null
            visibleDrawerPage = 0
            latestPageEdges(false, false)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            // White Metro list text must remain legible over bright system wallpapers.
            // Apply a page-only scrim without changing Home wallpaper.
            .background(Color.Black.copy(alpha = 0.40f))
            .onGloballyPositioned { coords ->
                rootBoxPosition = coords.positionInRoot()
                rootWidthPx = coords.size.width.toFloat()
            }
    ) {
        // Background sibling receives only empty-space gestures; a parent
        // detector can preempt List/Grid app long-press recognizers.
        Box(Modifier.fillMaxSize().pointerInput(isEditMode) {
                detectTapGestures(
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEnterEditMode()
                    }
                )
            })
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Grid is the single All Apps surface, including legacy saved List preferences.
            val activeCat = AppCategory.ALL
            val inSearch = isAndroidSearchMode
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (processedApps.isEmpty() && gridEntries.isEmpty()) {
                    EmptyCategoryPlaceholder(
                        category = activeCat,
                        folderTitle = null,
                        searchQuery = searchQuery,
                        isAndroidSearchMode = inSearch,
                        accentColor = accent.color,
                        onResetFilter = { searchQuery = "" }
                    )
                } else {
                    // Clean Grid View with Long-Press Drag & Drop Grouping + Empty Space Long-Press for Settings Mode
                    val cols = settings.allAppsGridColumns.coerceIn(3, 6)
                    val renderGrid: @Composable (List<GridDrawerEntry>, Boolean) -> Unit = { pageEntries, paged ->
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        // Compact screens keep a vertical escape hatch, including large text.
                        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("app_drawer_grid")
                    ) {
                        items(pageEntries, key = { it.key }) { entry ->
                            val coordsRef = remember(entry.key) { arrayOfNulls<LayoutCoordinates>(1) }
                            DisposableEffect(entry.key, gridItemBounds) {
                                onDispose { gridItemBounds.remove(entry.key) }
                            }
                            val isBeingDragged = draggingEntry?.key == entry.key
                            val isHoverTarget = hoveredTargetKey == entry.key
                            val isFolderMergeTarget = isHoverTarget && (activeDropIntent == GridDropIntent.GROUP_INTO_FOLDER ||
                                activeDropIntent == GridDropIntent.CREATE_APP_PAIR_FOLDER)
                            val isReorderTarget = isHoverTarget && activeDropIntent == GridDropIntent.REORDER_SLOT

                            val targetScale = if (draggingEntry == null) {
                                1f
                            } else {
                                val animatedScale by animateFloatAsState(
                                    targetValue = when {
                                        isBeingDragged -> 0.9f
                                        isFolderMergeTarget -> 1.10f
                                        isReorderTarget -> 0.95f
                                        else -> 1f
                                    },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "gridEntryHoverScale"
                                )
                                animatedScale
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("drawer_app_grid_${entry.key}")
                                    .onGloballyPositioned { coords ->
                                        coordsRef[0] = coords
                                        gridItemBounds[entry.key] = coords.boundsInRoot()
                                    }
                                    .scale(targetScale)
                                    .pointerInput(entry.key, gridEntries.size, isAndroidSearchMode,
                                        settings.appDrawerFolders) {
                                        detectDrawerDragAfterLongPress(
                                            onStart = { startOffset ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                val cellBounds = gridItemBounds[entry.key]
                                                draggingEntry = entry
                                                dragSourcePage = visibleDrawerPage
                                                hoveredCenterKey = null
                                                centerHoverSinceMs = 0L
                                                dragTotalDistancePx = 0f
                                                dragFingerRootPos = coordsRef[0]?.takeIf { it.isAttached }
                                                    ?.localToRoot(startOffset) ?: if (cellBounds != null) {
                                                        cellBounds.topLeft + startOffset
                                                    } else rootBoxPosition + startOffset
                                                if (entry is GridDrawerEntry.AppEntry) {
                                                    onAppDragStart(entry.app, dragFingerRootPos)
                                                }
                                                hoveredTargetKey = null
                                                activeDropIntent = GridDropIntent.NONE
                                            },
                                            onMove = { local ->
                                                if (draggingEntry?.key == entry.key) {
                                                    val root = coordsRef[0]?.takeIf { it.isAttached }?.localToRoot(local)
                                                    if (root != null && root.x.isFinite() && root.y.isFinite()) {
                                                        val delta = root - dragFingerRootPos
                                                        dragTotalDistancePx += hypot(delta.x, delta.y)
                                                        dragFingerRootPos = root
                                                        updateDragHoverTarget(root, entry)
                                                    }
                                                }
                                            },
                                            onRelease = {
                                                val handledByHome = (entry as? GridDrawerEntry.AppEntry)
                                                    ?.let { onAppDragEnd(it.app) } == true
                                                val movedDistanceDp = with(density) { dragTotalDistancePx.toDp() }
                                                if (!handledByHome && draggingEntry?.key == entry.key) {
                                                    updateDragHoverTarget(dragFingerRootPos, entry)
                                                    if (movedDistanceDp < 14.dp && isDrawerVisible) {
                                                        // Short hold without dragging opens quick actions for the app or folder
                                                        when (entry) {
                                                            is GridDrawerEntry.AppEntry -> {
                                                                val bounds = gridItemBounds[entry.key]
                                                                menuAnchor = (bounds?.center ?: dragFingerRootPos) - rootBoxPosition
                                                                selectedAppForMenu = entry.app
                                                            }
                                                            is GridDrawerEntry.FolderEntry -> activeFolderDialog = entry.folder
                                                        }
                                                    } else {
                                                        commitGridDrop(entry)
                                                    }
                                                }
                                                draggingEntry = null
                                                hoveredCenterKey = null
                                                centerHoverSinceMs = 0L
                                                hoveredTargetKey = null
                                                activeDropIntent = GridDropIntent.NONE
                                            },
                                            onCancel = {
                                                (entry as? GridDrawerEntry.AppEntry)?.let {
                                                    onAppDragRecognizerCancel(it.app)
                                                }
                                                draggingEntry = null
                                                hoveredCenterKey = null
                                                centerHoverSinceMs = 0L
                                                hoveredTargetKey = null
                                                activeDropIntent = GridDropIntent.NONE
                                            }
                                        )
                                    }
                            ) {
                                when (entry) {
                                    is GridDrawerEntry.FolderEntry -> {
                                        AppFolderGridCell(
                                            folder = entry.folder,
                                            memberApps = entry.apps,
                                            accentColor = accent.color,
                                            cornerRadiusDp = settings.tileCornerRadiusDp,
                                            useRealAppIcons = settings.useRealAppIcons,
                                            isHighlightedForMerge = isFolderMergeTarget,
                                            onClick = { activeFolderDialog = entry.folder }
                                        )
                                    }
                                    is GridDrawerEntry.AppEntry -> {
                                        AppGridCell(
                                            app = entry.app,
                                            accentColor = accent.color,
                                            cornerRadiusDp = settings.tileCornerRadiusDp,
                                            useRealAppIcons = settings.useRealAppIcons,
                                            isBeingDragged = isBeingDragged,
                                            isHighlightedForMerge = isFolderMergeTarget,
                                            isHighlightedForReorder = isReorderTarget,
                                            onClick = { launchDrawerApp(entry.app) }
                                        )
                                    }
                                }
                            }
                        }

                        // Empty space at bottom of grid — long-press enters launcher Edit/Settings Mode
                        if (!paged || pageEntries.size < cols) item(
                            key = "grid_empty_space_footer",
                            span = { GridItemSpan(cols) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .pointerInput(isEditMode) {
                                        detectTapGestures(
                                            onLongPress = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onEnterEditMode()
                                            }
                                        )
                                    }
                                    .testTag("app_drawer_empty_space")
                            )
                        }
                    }
                    }
                    if (settings.allAppsSortOrder == AllAppsSortOrder.CUSTOM && !inSearch) {
                        BoxWithConstraints(Modifier.fillMaxSize()) {
                            val rowHeight = 54.dp + 6.dp + 18.dp * density.fontScale + 12.dp + 14.dp
                            val capacity = drawerPageCapacity(
                                (maxHeight.value - 50f).coerceAtLeast(0f), rowHeight.value, cols)
                            val pages = remember(gridEntries, capacity) { gridEntries.chunked(capacity) }
                            val state = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
                            LaunchedEffect(pages.size) {
                                if (state.currentPage >= pages.size && pages.isNotEmpty()) {
                                    state.scrollToPage(pages.lastIndex)
                                }
                            }
                            if (pages.size <= 1) {
                                LaunchedEffect(Unit) { innerPagingActive = false }
                                // No nested horizontal gesture when the drawer fits on one page.
                                renderGrid(gridEntries, true)
                            } else {
                                DisposableEffect(Unit) {
                                    innerPagingActive = true
                                    onDispose {
                                        innerPagingActive = false
                                        drawerPageChanging = false
                                        latestPageEdges(false, false)
                                    }
                                }
                                LaunchedEffect(state.currentPage, pages, isDrawerVisible) {
                                    visibleDrawerPage = state.currentPage
                                    visiblePageKeys = pages.getOrNull(state.currentPage)?.map { it.key }?.toSet()
                                    latestPageEdges(isDrawerVisible && state.currentPage > 0,
                                        isDrawerVisible && state.currentPage < pages.lastIndex)
                                }
                                val edge = if (rootWidthPx > 0f && dragTotalDistancePx > with(density) { 14.dp.toPx() } &&
                                    isDrawerVisible && draggingEntry != null)
                                    drawerInnerEdgeDirection((dragFingerRootPos.x - rootBoxPosition.x) / rootWidthPx,
                                        state.currentPage, pages.size) else 0
                                LaunchedEffect(draggingEntry?.key, edge, state.currentPage, isDrawerVisible) {
                                    val key = draggingEntry?.key
                                    val from = state.currentPage
                                    if (key != null && edge != 0 && isDrawerVisible) {
                                        delay(550)
                                        if (draggingEntry?.key == key && state.currentPage == from) {
                                            drawerPageChanging = true
                                            hoveredTargetKey = null
                                            hoveredCenterKey = null
                                            centerHoverSinceMs = 0L
                                            activeDropIntent = GridDropIntent.NONE
                                            try {
                                                val target = (from + edge).coerceIn(0, pages.lastIndex)
                                                visiblePageKeys = pages[target].map { it.key }.toSet()
                                                state.scrollToPage(target)
                                                visibleDrawerPage = target
                                                latestPageEdges(target > 0, target < pages.lastIndex)
                                            } finally {
                                                drawerPageChanging = false
                                            }
                                        }
                                    }
                                }
                                Column(Modifier.fillMaxSize()) {
                                    HorizontalPager(state = state,
                                        modifier = Modifier.weight(1f).fillMaxWidth().testTag("drawer_horizontal_pages"),
                                        userScrollEnabled = draggingEntry == null,
                                        // Keep the original recognizer attached until UP; lazy pages can otherwise cancel it.
                                        beyondViewportPageCount = if (draggingEntry != null)
                                            (abs(state.currentPage - dragSourcePage) + 1).coerceAtMost(pages.lastIndex)
                                            else 0
                                    ) { page ->
                                        renderGrid(pages.getOrElse(page) { emptyList() }, true)
                                    }
                                    Row(Modifier.fillMaxWidth().height(28.dp)
                                        .testTag("drawer_page_indicator")
                                        .semantics { contentDescription = "Trang ${state.currentPage + 1} trên ${pages.size}" },
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically) {
                                        val start = (state.currentPage - 3).coerceIn(0, (pages.size - 7).coerceAtLeast(0))
                                        for (index in start until minOf(start + 7, pages.size)) {
                                            Box(Modifier.padding(horizontal = 3.dp)
                                                .size(if (index == state.currentPage) 8.dp else 6.dp)
                                                .background(Color.White.copy(alpha = if (index == state.currentPage) 1f else 0.35f), CircleShape))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LaunchedEffect(Unit) { innerPagingActive = false }
                        renderGrid(gridEntries, false)
                    }
                }
            }
            // Bottom search remains reachable without shifting drag targets.
            if (isAndroidSearchMode) {
                AndroidDefaultSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    accentColor = accent.color,
                    focusRequester = searchFocusRequester,
                    onCloseSearch = {
                        isAndroidSearchMode = false
                        searchQuery = ""
                        keyboardController?.hide()
                    },
                    onSubmitLocalSearch = { keyboardController?.hide() },
                    onOpenNativeFinder = { openNativeFinder() }
                )
            } else {
                OneUiDrawerBottomBar(
                    sortOrder = settings.allAppsSortOrder,
                    onSortOrder = { order -> onMutateSettings { latest -> latest.copy(allAppsSortOrder = order) } },
                    onSettings = onOpenDrawerSettings,
                    onOpenSearch = { openNativeFinder(notifyOnFailure = false) },
                    onOpenLocalSearch = { openLocalSearch() },
                    onOpenNativeFinder = { openNativeFinder() }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

        }

            // Live Drag-and-Drop Action Banner when dragging an app in Grid View
            AnimatedVisibility(visible = draggingEntry != null,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                    .padding(horizontal = 20.dp).padding(bottom = 72.dp).zIndex(45f),
                enter = fadeIn(), exit = fadeOut()) {
                val hintText = when (activeDropIntent) {
                    GridDropIntent.GROUP_INTO_FOLDER -> {
                        val title = settings.appDrawerFolders.firstOrNull {
                            "folder:${it.id}" == hoveredTargetKey
                        }?.title
                        "Thả vào ${title ?: "thư mục"}"
                    }
                    GridDropIntent.CREATE_APP_PAIR_FOLDER -> "Thả để tạo thư mục từ hai ứng dụng"
                    GridDropIntent.REJECT_APP_PAIR_FOLDER -> "Không thể nhóm ứng dụng trùng hồ sơ"
                    GridDropIntent.REORDER_SLOT -> "Thả để đổi vị trí"
                    GridDropIntent.NONE -> "Thả vào thư mục hoặc vị trí mới"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xED20242B))
                        .border(1.dp, accent.color.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = hintText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }


        // Floating Dragged App/Folder Ghost Preview during Grid Drag-and-Drop
        draggingEntry?.let { currentDragged ->
            val ghostSizePx = with(density) { 64.dp.toPx() }
            Box(
                modifier = Modifier
                    .offset {
                        // Read the high-frequency pointer state in placement, not composition.
                        val localOffset = dragFingerRootPos - rootBoxPosition
                        IntOffset(
                            (localOffset.x - ghostSizePx / 2f).roundToInt(),
                            (localOffset.y - ghostSizePx / 2f).roundToInt()
                        )
                    }
                    .zIndex(50f)
                    .scale(1.12f)
                    .shadow(18.dp, RoundedCornerShape(16.dp))
            ) {
                when (currentDragged) {
                    is GridDrawerEntry.AppEntry -> {
                        val iconBitmap = if (settings.useRealAppIcons) {
                            rememberAppIcon(currentDragged.app)
                        } else null
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.color)
                                .border(2.dp, Color.White, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap,
                                    contentDescription = currentDragged.app.label,
                                    modifier = Modifier.size(38.dp)
                                )
                            } else {
                                Text(
                                    text = (currentDragged.app.label.firstOrNull() ?: '?').uppercaseChar().toString(),
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    is GridDrawerEntry.FolderEntry -> {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1E293B))
                                .border(2.dp, accent.color, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = currentDragged.folder.title,
                                tint = accent.color,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }

        // Galaxy-style centered folder surface; browsing and management are separate.
        activeFolderDialog?.let { currentFolder ->
            val freshFolder = settings.appDrawerFolders.find { it.id == currentFolder.id } ?: currentFolder
            val folderApps = freshFolder.appPackages.mapNotNull { pkg ->
                LauncherIdentityPolicy.legacyFolderSlot(pkg, categorizedApps)
            }
            var editingFolder by remember(freshFolder.id) { mutableStateOf(false) }
            var folderTitleText by remember(freshFolder.id) { mutableStateOf(freshFolder.title) }
            var showAddAppsList by remember(freshFolder.id) { mutableStateOf(false) }
            var addAppsQuery by remember(freshFolder.id) { mutableStateOf("") }
            var memberDrag by remember(freshFolder.id) { mutableStateOf<AppItem?>(null) }
            var memberFinger by remember(freshFolder.id) { mutableStateOf(Offset.Zero) }
            var memberStart by remember(freshFolder.id) { mutableStateOf(Offset.Zero) }
            var folderRect by remember(freshFolder.id) { mutableStateOf<Rect?>(null) }
            var overlayRect by remember(freshFolder.id) { mutableStateOf<Rect?>(null) }
            val memberRects = remember(freshFolder.id) { mutableMapOf<String, Rect>() }

            // One full-screen dialog window owns DOWN through UP. The folder is
            // not dissolved on hover: outside release commits, Back/cancel does not.
            Dialog(onDismissRequest = { memberDrag = null; activeFolderDialog = null },
                properties = DialogProperties(usePlatformDefaultWidth = false,
                    dismissOnClickOutside = false)) {
                Box(Modifier.fillMaxSize().testTag("drawer_folder_overlay")
                    .onGloballyPositioned { overlayRect = it.boundsInRoot() }) {
                Box(Modifier.fillMaxSize().clickable {
                    if (memberDrag == null) activeFolderDialog = null
                })
                val maxFolderHeight = (LocalConfiguration.current.screenHeightDp * 0.78f).dp
                Surface(
                    modifier = Modifier.align(Alignment.Center).fillMaxWidth(0.90f).widthIn(max = 420.dp)
                        .heightIn(max = maxFolderHeight).testTag("drawer_folder_dialog")
                        .onGloballyPositioned { folderRect = it.boundsInRoot() },
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xF52D3035), contentColor = Color.White
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (editingFolder) OutlinedTextField(
                            value = folderTitleText,
                            onValueChange = { newTitle -> folderTitleText = newTitle },
                            label = { Text("Tên thư mục", color = Color.White.copy(alpha = 0.65f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = accent.color,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) else {
                            Text(freshFolder.title.ifBlank { "Thư mục" }, color = Color.White,
                                fontSize = 21.sp, fontWeight = FontWeight.Medium, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        }
                        IconButton(onClick = {
                            if (editingFolder) {
                                val title = folderTitleText.trim().ifBlank { freshFolder.title }
                                if (title != freshFolder.title) {
                                    onMutateSettings { latest ->
                                        latest.copy(appDrawerFolders = latest.appDrawerFolders.map {
                                            if (it.id == freshFolder.id) it.copy(title = title) else it
                                        })
                                    }
                                }
                            } else {
                                folderTitleText = freshFolder.title
                            }
                            editingFolder = !editingFolder
                        }, modifier = Modifier.testTag("drawer_folder_edit")) {
                            Icon(if (editingFolder) Icons.Default.Check else Icons.Default.Edit,
                                contentDescription = if (editingFolder) "Xong" else "Chỉnh sửa thư mục",
                                tint = Color.White)
                        }
                        if (editingFolder) IconButton(
                            onClick = {
                                // Dissolve folder (ungroup apps back to grid)
                                onMutateSettings { latest -> latest.copy(
                                    appDrawerFolders = latest.appDrawerFolders.filter { it.id != freshFolder.id },
                                    appDrawerCustomOrder = latest.appDrawerCustomOrder.filterNot {
                                        it == "folder:${freshFolder.id}"
                                    }
                                ) }
                                activeFolderDialog = null
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Tách thư mục; ứng dụng vẫn còn trong lưới",
                                tint = Color(0xFFFF6B6B)
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp * ((folderApps.size + 1 + 2) / 3).coerceIn(1, 3))
                    ) {
                        items(folderApps, key = { it.drawerKey }) { memberApp ->
                            val memberCoords = remember(memberApp.drawerKey) { arrayOfNulls<LayoutCoordinates>(1) }
                            DisposableEffect(memberApp.drawerKey, memberRects) {
                                onDispose { memberRects.remove(memberApp.drawerKey) }
                            }
                            Box(modifier = Modifier.fillMaxWidth()
                                .testTag("drawer_folder_member_" + memberApp.drawerKey)
                                .onGloballyPositioned {
                                    memberCoords[0] = it
                                    memberRects[memberApp.drawerKey] = it.boundsInRoot()
                                }
                                .pointerInput(memberApp.drawerKey, freshFolder.id) {
                                    detectDrawerDragAfterLongPress(
                                        onStart = { local ->
                                            if (categorizedApps.count { it.packageName == memberApp.packageName } == 1) {
                                                val root = memberCoords[0]?.takeIf { it.isAttached }?.localToRoot(local)
                                                if (root != null) {
                                                    memberStart = root
                                                    memberFinger = root
                                                    memberDrag = memberApp
                                                }
                                            }
                                        },
                                        onMove = { local ->
                                            if (memberDrag?.drawerKey == memberApp.drawerKey) {
                                                memberCoords[0]?.takeIf { it.isAttached }?.localToRoot(local)?.let {
                                                    memberFinger = it
                                                }
                                            }
                                        },
                                        onRelease = {
                                            if (memberDrag?.drawerKey == memberApp.drawerKey) {
                                                val distance = (memberFinger - memberStart).getDistance()
                                                val moved = distance >= with(density) { 14.dp.toPx() }
                                                if (moved && folderMemberDropOutside(memberFinger, folderRect, overlayRect)) {
                                                    removeAppFromFolder(memberApp, freshFolder.id, returnToGrid = true)
                                                } else if (moved && folderRect?.contains(memberFinger) == true) {
                                                    val target = folderApps.firstOrNull {
                                                        it.drawerKey != memberApp.drawerKey &&
                                                            memberRects[it.drawerKey]?.contains(memberFinger) == true
                                                    }
                                                    if (target != null) reorderFolderMember(freshFolder.id, memberApp, target)
                                                } else if (!moved) {
                                                    editingFolder = true
                                                }
                                            }
                                            memberDrag = null
                                        },
                                        onCancel = { memberDrag = null }
                                    )
                                }) {
                                AppGridCell(
                                    app = memberApp,
                                    accentColor = accent.color,
                                    cornerRadiusDp = settings.tileCornerRadiusDp,
                                    useRealAppIcons = settings.useRealAppIcons,
                                    onClick = {
                                        if (!editingFolder) {
                                            activeFolderDialog = null
                                            launchDrawerApp(memberApp)
                                        }
                                    }
                                )
                                if (editingFolder) Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .clickable {
                                            removeAppFromFolder(memberApp, freshFolder.id)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Bỏ ${memberApp.label} khỏi thư mục",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        item(key = "add_more_to_folder_btn") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showAddAppsList = !showAddAppsList }
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, accent.color.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Thêm ứng dụng",
                                        tint = accent.color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Thêm app",
                                    color = accent.color,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showAddAppsList) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = addAppsQuery,
                                onValueChange = { addAppsQuery = it },
                                label = { Text("Tìm ứng dụng") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                                    .testTag("folder_add_app_search")
                            )
                            val candidates = remember(categorizedApps, freshFolder.appPackages, addAppsQuery) {
                                categorizedApps.filter { app ->
                                    app.packageName !in freshFolder.appPackages &&
                                        (addAppsQuery.isBlank() || app.label.contains(addAppsQuery, ignoreCase = true))
                                }
                            }
                            LazyColumn(modifier = Modifier.fillMaxWidth().height(240.dp)) {
                                items(candidates, key = { it.drawerKey }) { candidate ->
                                    MenuActionRow(Icons.Default.Add, candidate.label, accent.color) {
                                        addAppToExistingFolder(candidate, freshFolder.id)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
                }
                memberDrag?.let { member ->
                    val origin = overlayRect?.topLeft ?: Offset.Zero
                    val half = with(density) { 30.dp.toPx() }
                    Box(Modifier.offset {
                        val point = memberFinger - origin
                        IntOffset((point.x - half).roundToInt(), (point.y - half).roundToInt())
                    }.size(60.dp).zIndex(2f)
                        .background(Color(0xDD303034), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center) {
                        val icon = if (settings.useRealAppIcons) rememberAppIcon(member) else null
                        if (icon != null) Image(icon, contentDescription = null,
                            modifier = Modifier.size(48.dp), contentScale = ContentScale.Fit)
                        else Text(member.label.take(1), color = Color.White, fontSize = 24.sp)
                    }
                    if (folderMemberDropOutside(memberFinger, folderRect, overlayRect)) {
                        Text("Thả để đưa ra lưới ứng dụng", color = Color.White,
                            modifier = Modifier.align(Alignment.BottomCenter)
                                .navigationBarsPadding().padding(bottom = 24.dp)
                                .background(Color(0xED303034), RoundedCornerShape(20.dp))
                                .padding(horizontal = 18.dp, vertical = 10.dp))
                    }
                }
                }
            }
        }

        legacyFolderChoicePackage?.let { legacyPkg ->
            val choices = categorizedApps.filter { it.packageName == legacyPkg }
            AlertDialog(
                onDismissRequest = { legacyFolderChoicePackage = null },
                title = { Text("Chọn ứng dụng và hồ sơ") },
                text = {
                    Column {
                        choices.forEach { choice ->
                            TextButton(onClick = {
                                legacyFolderChoicePackage = null
                                onLaunchApp(choice)
                            }) { Text(choice.label) }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { legacyFolderChoicePackage = null }) { Text("Đóng") }
                }
            )
        }

        // Anchor the compact action menu to the held icon; platform popup clamps to screen.
        selectedAppForMenu?.let { app ->
            val defaultHomeId = homePages.firstOrNull { it.id == settings.defaultHomePageId }?.id
                ?: homePages.firstOrNull()?.id ?: "page_home_1"
            Box(Modifier.offset {
                IntOffset(menuAnchor.x.roundToInt(), menuAnchor.y.roundToInt())
            }.size(1.dp)) {
              MaterialTheme(colorScheme = darkColorScheme(surface = Color(0xFF2A2B30))) {
                DropdownMenu(expanded = true, onDismissRequest = { selectedAppForMenu = null }) {
                Column(
                    modifier = Modifier.widthIn(min = 210.dp, max = 260.dp)
                        .testTag("drawer_app_actions")
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(app.label, color = Color.White, fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(12.dp))
                    MenuActionRow(Icons.Default.PushPin, "Ghim vào Trang chủ", accent.color) {
                        val resolved = if (app.launcherComponent != null) app
                            else categorizedApps.filter { it.packageName == app.packageName }.singleOrNull()
                        if (resolved != null) onPinAppToPage(resolved, defaultHomeId)
                        else Toast.makeText(context, "Hãy chọn ứng dụng cụ thể trong Tất cả ứng dụng.", Toast.LENGTH_SHORT).show()
                        selectedAppForMenu = null
                    }
                    MenuActionRow(Icons.Default.Folder, "Tạo thư mục", accent.color) {
                        selectedAppForMenu = null
                        createManualFolder(app)
                    }
                    MenuActionRow(Icons.Default.Info, "Thông tin ứng dụng", Color.White) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", app.packageName, null)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try { context.startActivity(intent) } catch (_: Exception) {
                            Toast.makeText(context, "Không mở được thông tin ứng dụng", Toast.LENGTH_SHORT).show()
                        }
                        selectedAppForMenu = null
                    }
                    if (!app.isSystemApp) {
                        MenuActionRow(Icons.Default.Delete, "Gỡ cài đặt", Color(0xFFE81123)) {
                            val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE).apply {
                                data = Uri.fromParts("package", app.packageName, null)
                            }
                            try { context.startActivity(intent) } catch (_: Exception) {
                                Toast.makeText(context, "Không mở được trình gỡ cài đặt", Toast.LENGTH_SHORT).show()
                            }
                            selectedAppForMenu = null
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
                }
              }
            }
        }
    }
}

/** Bottom search pill follows the recent Galaxy Apps screen layout. */
@Composable
private fun OneUiDrawerBottomBar(
    sortOrder: AllAppsSortOrder,
    onSortOrder: (AllAppsSortOrder) -> Unit,
    onSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenLocalSearch: () -> Unit,
    onOpenNativeFinder: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    var sortOpen by remember { mutableStateOf(false) }
    if (sortOpen) {
        AlertDialog(onDismissRequest = { sortOpen = false },
            title = { Text("Sắp xếp") },
            text = {
                Column {
                    listOf(AllAppsSortOrder.CUSTOM, AllAppsSortOrder.NAME_ASC).forEach { mode ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                            onSortOrder(mode)
                            sortOpen = false
                        }.testTag("drawer_sort_" + mode.name),
                            verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.RadioButton(selected = mode == sortOrder,
                                onClick = { onSortOrder(mode); sortOpen = false })
                            Text(if (mode == AllAppsSortOrder.CUSTOM) "Thứ tự tùy chỉnh" else "Thứ tự chữ cái")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { sortOpen = false }) { Text("Hủy") } }
        )
    }
    Row(Modifier.fillMaxWidth().height(52.dp)
        .clip(RoundedCornerShape(28.dp))
        .background(Color(0xDD303034))
        .testTag("app_drawer_bottom_bar"),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).height(52.dp).clickable { onOpenSearch() }
            .testTag("app_search_button").padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text("Tìm kiếm", color = Color.White.copy(alpha = 0.82f), fontSize = 15.sp)
        }
        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.testTag("drawer_more_options")) {
                Icon(Icons.Default.MoreVert, contentDescription = "Tùy chọn", tint = Color.White)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Sắp xếp") }, onClick = {
                    menuOpen = false
                    sortOpen = true
                })
                DropdownMenuItem(text = { Text("Cài đặt") }, onClick = {
                    menuOpen = false
                    onSettings()
                })
                DropdownMenuItem(text = { Text("Tìm ứng dụng nội bộ") }, onClick = {
                    menuOpen = false
                    onOpenLocalSearch()
                })
                DropdownMenuItem(text = { Text("Finder Samsung") }, onClick = {
                    menuOpen = false
                    onOpenNativeFinder()
                })
            }
        }
    }
}

/**
 * Local search remains available independently of Samsung Finder.
 */
@Composable
private fun AndroidDefaultSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    accentColor: Color,
    focusRequester: FocusRequester,
    onCloseSearch: () -> Unit,
    onSubmitLocalSearch: () -> Unit,
    onOpenNativeFinder: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1E2430).copy(alpha = 0.94f))
            .border(1.2.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onCloseSearch,
            modifier = Modifier
                .size(34.dp)
                .testTag("close_android_search_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Đóng tìm kiếm",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Tìm ứng dụng",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(accentColor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { onSubmitLocalSearch() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .testTag("app_search_input")
            )
        }

        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Xóa",
                    tint = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        TextButton(onClick = onOpenNativeFinder, modifier = Modifier.testTag("open_native_finder")) {
            Text("Finder", color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
private fun EmptyCategoryPlaceholder(
    category: AppCategory,
    folderTitle: String?,
    searchQuery: String,
    isAndroidSearchMode: Boolean,
    accentColor: Color,
    onResetFilter: () -> Unit
) {
    val catColor = parseHexColor(category.badgeColorHex, accentColor)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                .padding(24.dp)
        ) {
            Icon(
                imageVector = if (isAndroidSearchMode) Icons.Default.Search else categoryIcon(category),
                contentDescription = null,
                tint = catColor,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = if (searchQuery.isNotBlank()) {
                    "Không có ứng dụng khớp \"$searchQuery\""
                } else {
                    if (folderTitle != null) "Thư mục \"$folderTitle\" chưa có ứng dụng"
                    else "Chưa có ứng dụng"
                },
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable { onResetFilter() }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (searchQuery.isNotBlank()) "Xoá từ khoá" else "Xem Tất cả ứng dụng",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppItemRow(
    app: AppItem,
    accentColor: Color,
    cornerRadiusDp: Int,
    useRealAppIcons: Boolean,
    onClick: () -> Unit
) {
    val iconBitmap = if (useRealAppIcons) rememberAppIcon(app) else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Real app icon only: no tinted square behind it.
        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp)
                )
            } else {
                Text(
                    text = (app.label.firstOrNull() ?: '?').uppercaseChar().toString(),
                    color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = app.label,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Clean Grid Cell for a single App (no cluttered subtitle below app name, supports drag-to-group highlight).
 */
@Composable
private fun AppGridCell(
    app: AppItem,
    accentColor: Color,
    cornerRadiusDp: Int,
    useRealAppIcons: Boolean,
    isBeingDragged: Boolean = false,
    isHighlightedForMerge: Boolean = false,
    isHighlightedForReorder: Boolean = false,
    onClick: () -> Unit
) {
    val iconBitmap = if (useRealAppIcons) rememberAppIcon(app) else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(
                when {
                    isHighlightedForMerge -> Modifier
                        .background(accentColor.copy(alpha = 0.28f))
                        .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                    isHighlightedForReorder -> Modifier
                        .border(1.5.dp, accentColor, RoundedCornerShape(12.dp))
                    else -> Modifier
                }
            )
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Keep drag highlight on the CELL only. Never frame individual app logos.
        Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            if (iconBitmap != null) {
                Image(bitmap = iconBitmap, contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp))
            } else {
                Text(text = (app.label.firstOrNull() ?: '?').uppercaseChar().toString(),
                    color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Neutral 3x3 folder preview, independent of Home tile styling.
 */
@Composable
private fun AppFolderGridCell(
    folder: AppFolder,
    memberApps: List<AppItem>,
    accentColor: Color,
    cornerRadiusDp: Int,
    useRealAppIcons: Boolean,
    isHighlightedForMerge: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (isHighlightedForMerge) {
                    Modifier
                        .background(accentColor.copy(alpha = 0.3f))
                        .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                } else Modifier
            )
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("app_folder_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.20f))
                .padding(6.dp)
        ) {
            val previewApps = memberApps.take(9)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (rowIdx in 0..2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (colIdx in 0..2) {
                            val itemIdx = rowIdx * 3 + colIdx
                            val app = previewApps.getOrNull(itemIdx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        if (app != null) Color.Transparent
                                        else Color.Transparent
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (app != null) {
                                    val bmp = if (useRealAppIcons) rememberAppIcon(app) else null
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = app.label,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = (app.label.firstOrNull() ?: '?').uppercaseChar().toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = folder.title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CategoryBadgePill(
    category: AppCategory,
    isCustom: Boolean
) {
    val badgeColor = parseHexColor(category.badgeColorHex, Color(0xFF0078D7))
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(badgeColor.copy(alpha = 0.22f))
            .border(1.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isCustom) "${category.shortLabel} • Tuỳ chỉnh" else category.shortLabel,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun categoryIcon(category: AppCategory): ImageVector = when (category) {
    AppCategory.ALL -> Icons.Default.GridView
    AppCategory.COMMUNICATION -> Icons.Default.Phone
    AppCategory.SOCIAL -> Icons.Default.Forum
    AppCategory.GAMES -> Icons.Default.SportsEsports
    AppCategory.MEDIA -> Icons.Default.Movie
    AppCategory.TOOLS -> Icons.Default.Build
    AppCategory.PRODUCTIVITY -> Icons.Default.Work
    AppCategory.SYSTEM -> Icons.Default.Settings
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(text = label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Normal)
    }
}
