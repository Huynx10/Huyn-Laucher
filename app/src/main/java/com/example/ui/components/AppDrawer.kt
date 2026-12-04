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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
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
                    change.consume()
                    onRelease()
                    released = true
                    break
                }
                if (change.position != lastPosition) {
                    val delta = change.position - lastPosition
                    lastPosition = change.position
                    change.consume()
                    onMove(delta)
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
    REORDER_SLOT,
    REMOVE_FROM_FOLDER,
    DELETE_FOLDER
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
    var selectedFolderId by remember { mutableStateOf<String?>(null) }
    var selectedAppForMenu by remember { mutableStateOf<AppItem?>(null) }
    var legacyFolderChoicePackage by remember { mutableStateOf<String?>(null) }
    var activeFolderDialog by remember { mutableStateOf<AppFolder?>(null) }
    var showJumpList by remember { mutableStateOf(false) }

    val searchFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Bounds tracking for Grid View drag-and-drop grouping & reordering (plain maps so scrolling never triggers snapshot state writes)
    var rootBoxPosition by remember { mutableStateOf(Offset.Zero) }
    val gridItemBounds = remember(selectedFolderId, settings.allAppsViewMode) { mutableMapOf<String, Rect>() }
    val folderTabBounds = remember(selectedFolderId, settings.appDrawerFolders) { mutableMapOf<String, Rect>() }

    var draggingEntry by remember { mutableStateOf<GridDrawerEntry?>(null) }
    var dragFingerRootPos by remember { mutableStateOf(Offset.Zero) }
    var dragTotalDistancePx by remember { mutableStateOf(0f) }
    var hoveredTargetKey by remember { mutableStateOf<String?>(null) }
    var hoveredFolderId by remember { mutableStateOf<String?>(null) }
    var activeDropIntent by remember { mutableStateOf(GridDropIntent.NONE) }
    var hoveredCenterKey by remember { mutableStateOf<String?>(null) }
    var centerHoverSinceMs by remember { mutableStateOf(0L) }

    LaunchedEffect(selectedFolderId, settings.appDrawerFolders) {
        if (selectedFolderId != null && settings.appDrawerFolders.none { it.id == selectedFolderId }) {
            selectedFolderId = null
        }
    }

    BackHandler(enabled = isAndroidSearchMode || draggingEntry != null || activeFolderDialog != null) {
        when {
            draggingEntry != null -> {
                (draggingEntry as? GridDrawerEntry.AppEntry)?.let { onAppDragAbort(it.app) }
                draggingEntry = null
                hoveredCenterKey = null
                centerHoverSinceMs = 0L
                hoveredTargetKey = null
                hoveredFolderId = null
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

    fun launchFinder(query: String) {
        // Prepare local search even if Android accepts a Samsung intent but the OEM
        // activity immediately closes. Returning to Huyn must never leave a dead search button.
        selectedFolderId = null
        searchQuery = query
        isAndroidSearchMode = true
        if (!launchSamsungFinder(context, query)) {
            Toast.makeText(context, "Finder chưa khả dụng. Tìm ứng dụng tại đây.", Toast.LENGTH_SHORT).show()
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
        selectedFolderId,
        settings.appDrawerFolders,
        settings.allAppsSortOrder
    ) {
        val selectedFolder = settings.appDrawerFolders.firstOrNull { it.id == selectedFolderId }
        val folderPackages = selectedFolder?.appPackages?.toSet()
        val filtered = categorizedApps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.label.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true) ||
                app.category.label.contains(searchQuery, ignoreCase = true)

            matchesQuery && (folderPackages == null || app.packageName in folderPackages)
        }

        if (selectedFolder != null) {
            // Existing manual folder slots are by package, not an arbitrary launcher activity.
            selectedFolder.appPackages.mapNotNull { pkg ->
                LauncherIdentityPolicy.legacyFolderSlot(pkg, filtered)
            }
        } else when (settings.allAppsSortOrder) {
            AllAppsSortOrder.NAME_ASC -> filtered.sortedBy { it.label.lowercase(Locale.getDefault()) }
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
        selectedFolderId,
        searchQuery,
        isAndroidSearchMode
    ) {
        if (selectedFolderId != null) {
            processedApps.map { GridDrawerEntry.AppEntry(it) }
        } else if (isAndroidSearchMode) {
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
            if (settings.appDrawerCustomOrder.isEmpty()) {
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

    val availableLetters = remember(processedApps) {
        processedApps.map { app ->
            val firstChar = app.label.firstOrNull()?.uppercaseChar() ?: '#'
            if (firstChar in 'A'..'Z') firstChar else '#'
        }.toSet()
    }

    val letterIndexMap = remember(processedApps) {
        val map = mutableMapOf<Char, Int>()
        processedApps.forEachIndexed { index, app ->
            val firstChar = app.label.firstOrNull()?.uppercaseChar() ?: '#'
            val key = if (firstChar in 'A'..'Z') firstChar else '#'
            if (!map.containsKey(key)) {
                map[key] = index
            }
        }
        map
    }

    // Legacy folders store package-only membership; do not collapse distinct profiles.
    // Count ALL installed app targets, including other categories and user profiles.
    val packageCounts = remember(apps) {
        DrawerFolderMergePolicy.countAllInstalledPackages(apps.map { it.packageName })
    }

    fun createManualFolder(app: AppItem) {
        // Existing folder JSON is package-only. Never silently group multiple targets.
        if (categorizedApps.count { it.packageName == app.packageName } != 1) return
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
        if (categorizedApps.count { it.packageName == sourceApp.packageName } != 1) return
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

    fun removeAppFromFolder(app: AppItem) {
        onMutateSettings { latest ->
            val updated = latest.appDrawerFolders.mapNotNull { folder ->
                val remaining = folder.appPackages.filterNot { it == app.packageName }
                if (remaining.isEmpty()) null else folder.copy(appPackages = remaining)
            }
            latest.copy(appDrawerFolders = updated)
        }
    }

    fun reorderGridEntries(fromKey: String, toKey: String) {
        if (fromKey == toKey) return
        if (selectedFolderId != null) {
            val fromPkg = (gridEntries.firstOrNull { it.key == fromKey } as? GridDrawerEntry.AppEntry)
                ?.app?.packageName ?: fromKey.removePrefix("app:")
            val toPkg = (gridEntries.firstOrNull { it.key == toKey } as? GridDrawerEntry.AppEntry)
                ?.app?.packageName ?: toKey.removePrefix("app:")
            onMutateSettings { latest ->
                val updated = latest.appDrawerFolders.map { folder ->
                    if (folder.id != selectedFolderId) folder else {
                        val packages = folder.appPackages.toMutableList()
                        val fromIndex = packages.indexOf(fromPkg)
                        val toIndex = packages.indexOf(toPkg)
                        if (fromIndex >= 0 && toIndex >= 0) {
                            packages.add(toIndex, packages.removeAt(fromIndex))
                        }
                        folder.copy(appPackages = packages)
                    }
                }
                latest.copy(appDrawerFolders = updated)
            }
            return
        }
        onMutateSettings { latest ->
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
        if (dragged is GridDrawerEntry.AppEntry || dragged is GridDrawerEntry.FolderEntry) {
            val folderTarget = folderTabBounds.entries.firstOrNull { (id, rect) ->
                when (dragged) {
                    is GridDrawerEntry.AppEntry -> id != "__delete__" &&
                        (id != "__remove__" || selectedFolderId != null) && rect.contains(fingerRootPos)
                    is GridDrawerEntry.FolderEntry -> id == "__delete__" && rect.contains(fingerRootPos)
                }
            }?.key
            if (folderTarget != null) {
                hoveredCenterKey = null
                centerHoverSinceMs = 0L
                hoveredFolderId = folderTarget
                hoveredTargetKey = null
                activeDropIntent = when (folderTarget) {
                    "__remove__" -> GridDropIntent.REMOVE_FROM_FOLDER
                    "__delete__" -> GridDropIntent.DELETE_FOLDER
                    else -> GridDropIntent.GROUP_INTO_FOLDER
                }
                return
            }
        }
        hoveredFolderId = null
        val hitEntry = gridItemBounds.entries.firstOrNull { (key, rect) ->
            key != dragged.key && rect.contains(fingerRootPos) && gridEntries.any { it.key == key }
        }
        hoveredTargetKey = hitEntry?.key
        val targetApp = gridEntries.firstOrNull { it.key == hitEntry?.key } as? GridDrawerEntry.AppEntry
        val rootGrid = selectedFolderId == null && !isAndroidSearchMode &&
            settings.allAppsViewMode == AllAppsViewMode.ONE_UI_GRID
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
        val app = (dragged as? GridDrawerEntry.AppEntry)?.app
        when (activeDropIntent) {
            GridDropIntent.GROUP_INTO_FOLDER -> if (app != null) {
                val folderId = hoveredFolderId ?: hoveredTargetKey?.removePrefix("folder:")
                if (folderId == "__new__") createManualFolder(app)
                else if (folderId != null) addAppToExistingFolder(app, folderId)
            }
            GridDropIntent.CREATE_APP_PAIR_FOLDER -> if (app != null) {
                val target = gridEntries.firstOrNull { it.key == hoveredTargetKey }
                    as? GridDrawerEntry.AppEntry
                if (target != null) createAppPairFolder(app, target.app)
            }
            GridDropIntent.REJECT_APP_PAIR_FOLDER -> {
                Toast.makeText(context, "Không thể nhóm ứng dụng trùng hồ sơ", Toast.LENGTH_SHORT).show()
            }
            GridDropIntent.REMOVE_FROM_FOLDER -> if (app != null && selectedFolderId != null) {
                removeAppFromFolder(app)
            }
            GridDropIntent.DELETE_FOLDER -> if (dragged is GridDrawerEntry.FolderEntry) {
                onMutateSettings { latest -> latest.copy(
                    appDrawerFolders = latest.appDrawerFolders.filterNot { it.id == dragged.folder.id },
                    appDrawerCustomOrder = latest.appDrawerCustomOrder.filterNot { it == dragged.key }
                ) }
            }
            GridDropIntent.REORDER_SLOT -> hoveredTargetKey?.let { target ->
                reorderGridEntries(dragged.key, target)
            }
            GridDropIntent.NONE -> Unit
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
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Actions first, category filters second. Preserve native Metro list as the default.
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
                    onSubmitLocalSearch = { keyboardController?.hide() }
                )
            } else {
                CleanAppDrawerHeaderBar(
                    folders = settings.appDrawerFolders,
                    selectedFolderId = selectedFolderId,
                    viewMode = settings.allAppsViewMode,
                    accentColor = accent.color,
                    hoveredFolderId = hoveredFolderId,
                    showRemoveTarget = draggingEntry is GridDrawerEntry.AppEntry && selectedFolderId != null,
                    showDeleteTarget = draggingEntry is GridDrawerEntry.FolderEntry,
                    showAzButton = settings.allAppsViewMode == AllAppsViewMode.METRO_LIST && selectedFolderId == null,
                    onSelectFolder = { id ->
                        if (id == "__new__") {
                            val folder = AppFolder("folder_${UUID.randomUUID()}",
                                "Thư mục mới", emptyList(), AppCategory.ALL,
                                settings.appDrawerFolders.size)
                            onMutateSettings { latest -> latest.copy(
                                appDrawerFolders = latest.appDrawerFolders +
                                    folder.copy(orderIndex = latest.appDrawerFolders.size)
                            ) }
                            activeFolderDialog = folder
                        } else selectedFolderId = id
                    },
                    onFolderTabPositioned = { id, rect ->
                        folderTabBounds[id] = rect
                    },
                    onOpenAzJump = { showJumpList = true },
                    onToggleViewMode = {
                        onMutateSettings { latest ->
                            val nextMode = if (latest.allAppsViewMode == AllAppsViewMode.METRO_LIST) {
                                AllAppsViewMode.ONE_UI_GRID
                            } else {
                                AllAppsViewMode.METRO_LIST
                            }
                            latest.copy(allAppsViewMode = nextMode)
                        }
                    },
                    onOpenSearchMode = { launchFinder("") }
                )
            }

            // Live Drag-and-Drop Action Banner when dragging an app in Grid View
            AnimatedVisibility(visible = draggingEntry != null) {
                val hintText = when (activeDropIntent) {
                    GridDropIntent.GROUP_INTO_FOLDER -> {
                        val title = settings.appDrawerFolders.firstOrNull {
                            it.id == hoveredFolderId || "folder:${it.id}" == hoveredTargetKey
                        }?.title
                        if (hoveredFolderId == "__new__") "Thả để tạo thư mục"
                        else "Thả vào ${title ?: "thư mục"}"
                    }
                    GridDropIntent.CREATE_APP_PAIR_FOLDER -> "Thả để tạo thư mục từ hai ứng dụng"
                    GridDropIntent.REJECT_APP_PAIR_FOLDER -> "Không thể nhóm ứng dụng trùng hồ sơ"
                    GridDropIntent.REORDER_SLOT -> "Thả để đổi vị trí"
                    GridDropIntent.REMOVE_FROM_FOLDER -> "Thả để bỏ khỏi thư mục"
                    GridDropIntent.DELETE_FOLDER -> "Thả để xóa thư mục"
                    GridDropIntent.NONE -> "Thả vào thư mục hoặc vị trí mới"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.color.copy(alpha = 0.24f))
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

            Spacer(modifier = Modifier.height(2.dp))

            // Main Content: Listing (METRO_LIST) or Grid (ONE_UI_GRID) — direct rendering without heavy crossfade cloning
            val activeCat = AppCategory.ALL
            val viewMode = settings.allAppsViewMode
            val inSearch = isAndroidSearchMode
            Box(modifier = Modifier.fillMaxSize()) {
                if (processedApps.isEmpty() && gridEntries.isEmpty()) {
                    EmptyCategoryPlaceholder(
                        category = activeCat,
                        folderTitle = settings.appDrawerFolders.firstOrNull { it.id == selectedFolderId }?.title,
                        searchQuery = searchQuery,
                        isAndroidSearchMode = inSearch,
                        accentColor = accent.color,
                        onResetFilter = {
                            if (searchQuery.isNotBlank()) {
                                searchQuery = ""
                            } else {
                                selectedFolderId = null
                            }
                        }
                    )
                } else if (viewMode == AllAppsViewMode.METRO_LIST) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(processedApps, key = { _, item -> item.drawerKey }) { index, app ->
                            val currentChar = app.label.firstOrNull()?.uppercaseChar() ?: '#'
                            val currentGroupChar = if (currentChar in 'A'..'Z') currentChar else '#'
                            val prevChar = if (index > 0) {
                                val p = processedApps[index - 1].label.firstOrNull()?.uppercaseChar() ?: '#'
                                if (p in 'A'..'Z') p else '#'
                            } else null

                            val showHeader = selectedFolderId == null && settings.allAppsShowLetterHeaders &&
                                settings.allAppsSortOrder != AllAppsSortOrder.USER_FIRST &&
                                prevChar != currentGroupChar

                            if (showHeader) {
                                Text(
                                    text = currentGroupChar.toString(),
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            top = if (index == 0) 4.dp else 14.dp,
                                            bottom = 6.dp,
                                            start = 10.dp
                                        )
                                        .clickable { showJumpList = true }
                                        .testTag("letter_header_$currentGroupChar")
                                )
                            }

                            val entry = GridDrawerEntry.AppEntry(app)
                            Box(modifier = Modifier.fillMaxWidth()
                                .testTag("drawer_app_list_${app.drawerKey}")
                                .onGloballyPositioned { gridItemBounds[entry.key] = it.boundsInRoot() }
                                .pointerInput(entry.key, selectedFolderId, settings.appDrawerFolders) {
                                    detectDrawerDragAfterLongPress(
                                        onStart = { start ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            draggingEntry = entry
                                            hoveredCenterKey = null
                                            centerHoverSinceMs = 0L
                                            dragTotalDistancePx = 0f
                                            val bounds = gridItemBounds[entry.key]
                                            dragFingerRootPos = if (bounds == null) rootBoxPosition + start
                                                else Offset(bounds.left + start.x, bounds.top + start.y)
                                            onAppDragStart(app, dragFingerRootPos)
                                            hoveredTargetKey = null
                                            hoveredFolderId = null
                                            activeDropIntent = GridDropIntent.NONE
                                        },
                                        onMove = { distance ->
                                            dragFingerRootPos += distance
                                            dragTotalDistancePx += hypot(distance.x, distance.y)
                                            updateDragHoverTarget(dragFingerRootPos, entry)
                                        },
                                        onRelease = {
                                            val handledByHome = onAppDragEnd(app)
                                            if (!handledByHome) {
                                                if (with(density) { dragTotalDistancePx.toDp() } < 14.dp) {
                                                    selectedAppForMenu = app
                                                } else commitGridDrop(entry)
                                            }
                                            draggingEntry = null
                                            hoveredCenterKey = null
                                            centerHoverSinceMs = 0L
                                            hoveredTargetKey = null
                                            hoveredFolderId = null
                                            activeDropIntent = GridDropIntent.NONE
                                        },
                                        onCancel = {
                                            onAppDragRecognizerCancel(app)
                                            draggingEntry = null
                                            hoveredCenterKey = null
                                            centerHoverSinceMs = 0L
                                            hoveredTargetKey = null
                                            hoveredFolderId = null
                                            activeDropIntent = GridDropIntent.NONE
                                        }
                                    )
                                }) {
                                AppItemRow(app, accent.color, settings.tileCornerRadiusDp,
                                    settings.useRealAppIcons,
                                    onClick = { launchDrawerApp(app) })
                            }
                        }

                        // Empty space at bottom of list — long-press enters launcher Edit/Settings Mode
                        item(key = "list_empty_space_footer") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .pointerInput(isEditMode) {
                                        detectTapGestures(
                                            onLongPress = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onEnterEditMode()
                                            }
                                        )
                                    }
                            )
                        }
                    }
                } else {
                    // Clean Grid View with Long-Press Drag & Drop Grouping + Empty Space Long-Press for Settings Mode
                    val cols = settings.allAppsGridColumns.coerceIn(3, 6)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("app_drawer_grid")
                    ) {
                        items(gridEntries, key = { it.key }) { entry ->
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
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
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
                                    .scale(targetScale)
                                    .onGloballyPositioned { coords ->
                                        gridItemBounds[entry.key] = coords.boundsInRoot()
                                    }
                                    .pointerInput(entry.key, gridEntries.size, selectedFolderId,
                                        settings.appDrawerFolders) {
                                        detectDrawerDragAfterLongPress(
                                            onStart = { startOffset ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                val cellBounds = gridItemBounds[entry.key]
                                                draggingEntry = entry
                                                hoveredCenterKey = null
                                                centerHoverSinceMs = 0L
                                                dragTotalDistancePx = 0f
                                                dragFingerRootPos = if (cellBounds != null) {
                                                    Offset(
                                                        cellBounds.left + startOffset.x,
                                                        cellBounds.top + startOffset.y
                                                    )
                                                } else {
                                                    rootBoxPosition + startOffset
                                                }
                                                if (entry is GridDrawerEntry.AppEntry) {
                                                    onAppDragStart(entry.app, dragFingerRootPos)
                                                }
                                                hoveredTargetKey = null
                                                hoveredFolderId = null
                                                activeDropIntent = GridDropIntent.NONE
                                            },
                                            onMove = { dragAmount ->
                                                dragFingerRootPos += dragAmount
                                                dragTotalDistancePx += hypot(dragAmount.x, dragAmount.y)
                                                updateDragHoverTarget(dragFingerRootPos, entry)
                                            },
                                            onRelease = {
                                                val handledByHome = (entry as? GridDrawerEntry.AppEntry)
                                                    ?.let { onAppDragEnd(it.app) } == true
                                                val movedDistanceDp = with(density) { dragTotalDistancePx.toDp() }
                                                if (!handledByHome) {
                                                    updateDragHoverTarget(dragFingerRootPos, entry)
                                                    if (movedDistanceDp < 14.dp) {
                                                        // Short hold without dragging opens quick actions for the app or folder
                                                        when (entry) {
                                                            is GridDrawerEntry.AppEntry -> selectedAppForMenu = entry.app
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
                                                hoveredFolderId = null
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
                                                hoveredFolderId = null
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
                        item(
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
            }
        }

        // Floating Dragged App/Folder Ghost Preview during Grid Drag-and-Drop
        draggingEntry?.let { currentDragged ->
            val localOffset = dragFingerRootPos - rootBoxPosition
            val ghostSizePx = with(density) { 64.dp.toPx() }
            Box(
                modifier = Modifier
                    .offset {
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
                            rememberAppIcon(currentDragged.app.packageName)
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

        // Jump List Modal (for A-Z in Listing mode)
        if (showJumpList) {
            JumpListModal(
                availableLetters = availableLetters,
                accentHex = accent.hex,
                onLetterSelected = { letter ->
                    val targetIndex = letterIndexMap[letter]
                    if (targetIndex != null) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(targetIndex)
                        }
                    }
                },
                onDismiss = { showJumpList = false }
            )
        }

        // Folder Content Popup Sheet (Open folder, launch apps, rename folder, add/remove apps)
        activeFolderDialog?.let { currentFolder ->
            val freshFolder = settings.appDrawerFolders.find { it.id == currentFolder.id } ?: currentFolder
            val folderApps = freshFolder.appPackages.mapNotNull { pkg ->
                LauncherIdentityPolicy.legacyFolderSlot(pkg, categorizedApps)
            }
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            var folderTitleText by remember(freshFolder.id) { mutableStateOf(freshFolder.title) }
            var showAddAppsList by remember(freshFolder.id) { mutableStateOf(false) }
            var addAppsQuery by remember(freshFolder.id) { mutableStateOf("") }

            ModalBottomSheet(
                onDismissRequest = { activeFolderDialog = null },
                sheetState = sheetState,
                containerColor = Color(0xFF141821),
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedTextField(
                            value = folderTitleText,
                            onValueChange = { newTitle ->
                                folderTitleText = newTitle
                                onMutateSettings { latest ->
                                    latest.copy(appDrawerFolders = latest.appDrawerFolders.map {
                                        if (it.id == freshFolder.id) it.copy(title = newTitle) else it
                                    })
                                }
                            },
                            label = { Text("Tên thư mục", color = Color.White.copy(alpha = 0.65f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = accent.color,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(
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
                                contentDescription = "Xóa thư mục; ứng dụng vẫn còn trong Tất cả",
                                tint = Color(0xFFFF6B6B)
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        items(folderApps, key = { it.drawerKey }) { memberApp ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                AppGridCell(
                                    app = memberApp,
                                    accentColor = accent.color,
                                    cornerRadiusDp = settings.tileCornerRadiusDp,
                                    useRealAppIcons = settings.useRealAppIcons,
                                    onClick = {
                                        activeFolderDialog = null
                                        launchDrawerApp(memberApp)
                                    }
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .clickable {
                                            val updatedSettings = onMutateSettings { latest ->
                                                val updatedFolders = latest.appDrawerFolders.mapNotNull { folder ->
                                                    if (folder.id != freshFolder.id) folder else {
                                                        val remaining = folder.appPackages.filterNot {
                                                            it == memberApp.packageName
                                                        }
                                                        if (remaining.isEmpty()) null else folder.copy(appPackages = remaining)
                                                    }
                                                }
                                                latest.copy(appDrawerFolders = updatedFolders)
                                            }
                                            if (updatedSettings.appDrawerFolders.none { it.id == freshFolder.id }) {
                                                activeFolderDialog = null
                                            }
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

        // One compact action sheet for both list and grid. Grouping happens by dragging
        // into an existing folder; app removal here always uses Android's own UI.
        selectedAppForMenu?.let { app ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val defaultHomeId = homePages.firstOrNull { it.id == settings.defaultHomePageId }?.id
                ?: homePages.firstOrNull()?.id ?: "page_home_1"
            ModalBottomSheet(
                onDismissRequest = { selectedAppForMenu = null },
                sheetState = sheetState,
                containerColor = Color(0xFF1A1B20),
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .testTag("drawer_app_actions")
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(app.label, color = Color.White, fontSize = 19.sp,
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
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

/**
 * Metro app list controls: A-Z, layout toggle and Search on the first row.
 * Optional category filter chips sit BELOW. Keep their measured bounds for grid drag grouping.
 */
@Composable
private fun CleanAppDrawerHeaderBar(
    folders: List<AppFolder>,
    selectedFolderId: String?,
    viewMode: AllAppsViewMode,
    accentColor: Color,
    hoveredFolderId: String?,
    showRemoveTarget: Boolean,
    showDeleteTarget: Boolean,
    showAzButton: Boolean,
    onSelectFolder: (String?) -> Unit,
    onFolderTabPositioned: (String, Rect) -> Unit,
    onOpenAzJump: () -> Unit,
    onToggleViewMode: () -> Unit,
    onOpenSearchMode: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().testTag("app_drawer_header")) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Ứng dụng", color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (showAzButton) {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape)
                    .clickable { onOpenAzJump() }.testTag("app_drawer_az_button"),
                    contentAlignment = Alignment.Center) {
                    Text("A–Z", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Box(modifier = Modifier.size(48.dp).clip(CircleShape)
                .clickable { onToggleViewMode() }.testTag("toggle_all_apps_view_mode_button"),
                contentAlignment = Alignment.Center) {
                Icon(if (viewMode == AllAppsViewMode.METRO_LIST) Icons.Default.GridView
                    else Icons.AutoMirrored.Filled.ViewList,
                    contentDescription = if (viewMode == AllAppsViewMode.METRO_LIST)
                        "Chuyển sang dạng lưới" else "Chuyển sang danh sách",
                    tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Box(modifier = Modifier.size(48.dp).clip(CircleShape)
                .clickable { onOpenSearchMode() }.testTag("app_search_button"),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Search, contentDescription = "Mở Finder", tint = Color.White,
                    modifier = Modifier.size(22.dp))
            }
        }

        // These are user-created folders, never automatic category assignments.
        LazyRow(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
            .testTag("app_drawer_folder_bar"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 6.dp)) {
            item(key = "all") {
                FolderFilterChip("Tất cả", selectedFolderId == null, false, accentColor,
                    onClick = { onSelectFolder(null) })
            }
            if (showRemoveTarget) {
                item(key = "remove_from_folder") {
                    FolderFilterChip("Bỏ khỏi thư mục", false, hoveredFolderId == "__remove__",
                        Color(0xFFE81123), onClick = {},
                        onPositioned = { onFolderTabPositioned("__remove__", it) })
                }
            }
            if (showDeleteTarget) {
                item(key = "delete_folder") {
                    FolderFilterChip("Xóa thư mục", false, hoveredFolderId == "__delete__",
                        Color(0xFFE81123), onClick = {},
                        onPositioned = { onFolderTabPositioned("__delete__", it) })
                }
            }
            item(key = "new_folder") {
                FolderFilterChip("+ Thư mục", false, hoveredFolderId == "__new__", accentColor,
                    onClick = { onSelectFolder("__new__") },
                    onPositioned = { onFolderTabPositioned("__new__", it) })
            }
            items(folders, key = { it.id }) { folder ->
                FolderFilterChip(folder.title.ifBlank { "Thư mục" },
                    selectedFolderId == folder.id, hoveredFolderId == folder.id, accentColor,
                    onClick = { onSelectFolder(folder.id) },
                    onPositioned = { onFolderTabPositioned(folder.id, it) })
            }
        }
    }
}

@Composable
private fun FolderFilterChip(
    label: String,
    selected: Boolean,
    hovered: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onPositioned: (Rect) -> Unit = {}
) {
    val active = selected || hovered
    Box(modifier = Modifier
        .onGloballyPositioned { onPositioned(it.boundsInRoot()) }
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(if (active) accentColor.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.30f))
        .border(if (active) 1.dp else 0.dp, if (active) accentColor else Color.Transparent,
            RoundedCornerShape(24.dp))
        .clickable { onClick() }
        .padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1)
    }
}

/**
 * Local app search used when Finder has no public launch entry on this device.
 */
@Composable
private fun AndroidDefaultSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    accentColor: Color,
    focusRequester: FocusRequester,
    onCloseSearch: () -> Unit,
    onSubmitLocalSearch: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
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
 * Clean 2x2 Mini-Icon Folder Grid Cell in Grid View (created when dragging one app onto another).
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
                .clip(RoundedCornerShape(cornerRadiusDp.coerceAtLeast(12).dp))
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(cornerRadiusDp.coerceAtLeast(12).dp))
                .padding(6.dp)
        ) {
            val previewApps = memberApps.take(4)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (rowIdx in 0..1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (colIdx in 0..1) {
                            val itemIdx = rowIdx * 2 + colIdx
                            val app = previewApps.getOrNull(itemIdx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        if (app != null) accentColor.copy(alpha = 0.85f)
                                        else Color.White.copy(alpha = 0.06f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (app != null) {
                                    val bmp = if (useRealAppIcons) rememberAppIcon(app) else null
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = app.label,
                                            modifier = Modifier.size(14.dp)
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
