package com.example.metro

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LauncherPage
import com.example.data.model.WidgetProviderItem
import com.example.ui.widget.LumiaWidgetHostManager
import com.example.ui.components.AppDrawer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LauncherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Standalone app entry. Classic's activity remains source-only, not an exported Home. */
class MetroActivity : ComponentActivity() {
    private val widgetRequest: MetroWidgetRequestViewModel by viewModels()
    private val layoutModel: MetroLayoutViewModel by viewModels()
    private val model: LauncherViewModel by viewModels { LauncherViewModel.Factory }
    private var widgetResult by mutableStateOf<Int?>(null)
    @Deprecated("Platform AppWidgetHost result bridge")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 8201) widgetResult = resultCode
    }
    private var homeRequest by mutableIntStateOf(0)
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); homeRequest++ }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MyApplicationTheme(darkTheme = true) { MetroApp(model, layoutModel, widgetRequest, homeRequest, widgetResult) { widgetResult = null } } }
    }
    override fun onStart() { super.onStart(); LumiaWidgetHostManager.getInstance(this).startListening() }
    override fun onStop() { LumiaWidgetHostManager.getInstance(this).stopListening(); super.onStop() }
    override fun onResume() { super.onResume(); model.refreshApps(fromResume = true) }
}

@Composable
private fun MetroApp(model: LauncherViewModel, layoutModel: MetroLayoutViewModel, request: MetroWidgetRequestViewModel, homeRequest: Int, widgetResult: Int?, consumeWidgetResult: () -> Unit) {
    val context = LocalContext.current
    val apps by model.apps.collectAsStateWithLifecycle()
    val settings by model.settings.collectAsStateWithLifecycle()
    val widgets by model.installedWidgets.collectAsStateWithLifecycle()
    val host = remember(context) { LumiaWidgetHostManager.getInstance(context) }
    val availableWidthDp = LocalConfiguration.current.screenWidthDp - 24
    val layout by layoutModel.state.collectAsStateWithLifecycle()
    val entries = layout.entries
    val loaded = layout.loaded
    val corrupt = layout.corrupt
    val saving = layout.saving
    val gap = layout.gap
    var drawer by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var preferences by rememberSaveable { mutableStateOf(false) }
    var showCorruptWarning by remember { mutableStateOf(true) }
    LaunchedEffect(homeRequest) { drawer = false; editing = false; preferences = false }
    LaunchedEffect(loaded, saving) {
        if (loaded && !saving && !corrupt) {
            // This standalone app has one widget host. Retain any active permission/configuration request.
            val activeIds = entries.filter { it.isWidget && it.widgetId > 0 }.map { it.widgetId }.toMutableSet()
            if (request.widgetId > 0) activeIds.add(request.widgetId)
            host.pruneOrphanWidgetIds(activeIds)
        }
    }
    LaunchedEffect(layout.error) {
        layout.error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); layoutModel.clearError() }
    }
    fun save(next: List<MetroEntry>, completed: (Boolean) -> Unit = {}) = layoutModel.save(next, completed)
    fun cancelWidget() {
        request.ready = false
        host.releaseWidgetId(request.widgetId)
        request.widgetId = -1; request.provider = ""; request.replacingKey = null
    }
    fun finishWidget() {
        if (!loaded || saving) return
        val id = request.widgetId
        if (entries.any { it.widgetId == id && it.isWidget }) {
            request.widgetId = -1; request.provider = ""; request.replacingKey = null; request.ready = false; return
        }
        val provider = host.findProviderItem(request.provider)
        if (id <= 0 || provider == null || host.appWidgetManager.getAppWidgetInfo(id)?.provider?.flattenToString() != request.provider) {
            cancelWidget(); return
        }
        val entry = MetroEntry(request.replacingKey ?: "widget:$id", MetroSize.WIDE, id, provider.providerComponent,
            provider.label, provider.minWidthDp, provider.minHeightDp)
        val next = if (request.replacingKey == null) entries + entry else entries.map { if (it.appKey == request.replacingKey) entry else it }
        save(next) { ok ->
            if (!ok) host.releaseWidgetId(id)
            request.ready = false
            request.widgetId = -1; request.provider = ""; request.replacingKey = null
            if (ok) drawer = false
        }
    }
    LaunchedEffect(widgetResult) {
        if (widgetResult != null) {
            if (widgetResult == Activity.RESULT_OK) request.ready = true else cancelWidget()
            consumeWidgetResult()
        }
    }
    LaunchedEffect(loaded, saving, request.ready) {
        if (loaded && !saving && request.ready) finishWidget()
    }
    fun configureOrFinish() {
        val component = host.getConfigureComponent(request.widgetId, request.provider)
        if (component == null) request.ready = true
        else runCatching {
            host.appWidgetHost.startAppWidgetConfigureActivityForResult(context as Activity, request.widgetId, 0, 8201, null)
        }.onFailure { cancelWidget(); Toast.makeText(context, "Không mở được cấu hình widget.", Toast.LENGTH_SHORT).show() }
    }
    val binding = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) configureOrFinish() else cancelWidget()
    }
    fun addWidget(provider: WidgetProviderItem, oldKey: String? = null) {
        if (saving || corrupt || !loaded || request.widgetId > 0) return
        if (provider.minWidthDp > availableWidthDp) {
            Toast.makeText(context, "Widget cần màn hình rộng hơn.", Toast.LENGTH_SHORT).show(); return
        }
        val id = host.allocateWidgetId()
        if (id <= 0) return
        request.widgetId = id; request.provider = provider.providerComponent; request.replacingKey = oldKey
        if (host.bindWidgetIfAllowed(id, provider.providerComponent)) configureOrFinish()
        else {
            val intent = host.createBindPermissionIntent(id, provider.providerComponent)
            if (intent == null) cancelWidget()
            else runCatching { binding.launch(intent) }.onFailure { cancelWidget() }
        }
    }
    BackHandler(drawer || editing || preferences) {
        when { preferences -> preferences = false; drawer -> drawer = false; else -> editing = false }
    }
    Surface(color = Color.Black, modifier = Modifier.fillMaxSize()) {
        if (drawer) {
            AppDrawer(
                apps = apps,
                homePages = listOf(LauncherPage("metro", "Metro Home")),
                settings = settings,
                installedWidgets = widgets,
                onPinWidgetToPage = { provider, _ -> addWidget(provider) },
                onLaunchApp = { app ->
                    if (!model.launchApp(app)) Toast.makeText(context, "Không mở được ứng dụng.", Toast.LENGTH_SHORT).show()
                },
                onPinAppToPage = { app, _ ->
                    if (entries.none { it.appKey == app.drawerKey } && !saving && !corrupt) {
                        save(entries + MetroEntry(app.drawerKey)); drawer = false
                    }
                },
                onMutateSettings = { model.mutateSettings(it) }
            )
        } else if (loaded) {
            MetroHomeBeta(
                entries = entries, apps = apps, editing = editing, busy = saving || corrupt,
                gap = gap.dp,
                onEdit = { editing = true }, onDone = { editing = false },
                onOpenDrawer = { editing = false; drawer = true },
                onSettings = { preferences = true },
                onOpenApp = { app ->
                    if (!model.launchApp(app)) Toast.makeText(context, "Không mở được ứng dụng.", Toast.LENGTH_SHORT).show()
                },
                onChange = { save(it) },
                onRebindWidget = { entry -> host.findProviderItem(entry.widgetProvider)?.let { addWidget(it, entry.appKey) } },
                canConfigureWidget = { host.canReconfigureWidget(it.widgetId, it.widgetProvider) },
                onConfigureWidget = { entry ->
                    if (host.canReconfigureWidget(entry.widgetId, entry.widgetProvider)) runCatching {
                        host.appWidgetHost.startAppWidgetConfigureActivityForResult(context as Activity, entry.widgetId, 0, 8202, null)
                    }.onFailure { Toast.makeText(context, "Không mở được cài đặt widget.", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        if (corrupt && showCorruptWarning) AlertDialog(
            onDismissRequest = {}, title = { Text("Chưa đọc được bố cục") },
            text = { Text("Dữ liệu cũ vẫn được giữ. Có thể mở ứng dụng từ danh sách.") },
            confirmButton = { TextButton(onClick = { showCorruptWarning = false; drawer = true }) { Text("Ứng dụng") } }
        )
        if (preferences) AlertDialog(
            onDismissRequest = { preferences = false }, title = { Text("Cài đặt") },
            text = { Column {
                Text("Khoảng cách ô")
                Row { listOf(2, 4, 8).forEach { value ->
                    TextButton(enabled = !saving, onClick = { layoutModel.setGap(value) }) { Text(if (gap == value) "$value ✓" else "$value") }
                } }
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                        .onFailure { Toast.makeText(context, "Không mở được cài đặt hệ thống.", Toast.LENGTH_SHORT).show() }
                }) { Text("Chọn launcher mặc định") }
            } },
            confirmButton = { TextButton(onClick = { preferences = false }) { Text("Xong") } }
        )
    }
}
