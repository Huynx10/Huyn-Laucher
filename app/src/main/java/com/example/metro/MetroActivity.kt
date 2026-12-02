package com.example.metro

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LauncherPage
import com.example.ui.components.AppDrawer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LauncherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Standalone app entry. Classic's activity remains source-only, not an exported Home. */
class MetroActivity : ComponentActivity() {
    private val model: LauncherViewModel by viewModels { LauncherViewModel.Factory }
    private var homeRequest by mutableIntStateOf(0)
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); homeRequest++ }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MyApplicationTheme(darkTheme = true) { MetroApp(model, homeRequest) } }
    }
    override fun onResume() { super.onResume(); model.refreshApps(fromResume = true) }
}

@Composable
private fun MetroApp(model: LauncherViewModel, homeRequest: Int) {
    val context = LocalContext.current
    val apps by model.apps.collectAsStateWithLifecycle()
    val settings by model.settings.collectAsStateWithLifecycle()
    val store = remember { MetroLayoutStore(context) }
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<MetroEntry>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var corrupt by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var drawer by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var preferences by rememberSaveable { mutableStateOf(false) }
    var gap by remember { mutableIntStateOf(4) }
    var showCorruptWarning by remember { mutableStateOf(true) }
    LaunchedEffect(homeRequest) { drawer = false; editing = false; preferences = false }
    LaunchedEffect(store) {
        val result = withContext(Dispatchers.IO) { store.read() to store.hasStoredLayout() }
        gap = withContext(Dispatchers.IO) { store.readGap() }
        entries = result.first.orEmpty()
        corrupt = result.first == null && result.second
        loaded = true
    }
    fun save(next: List<MetroEntry>) {
        if (!loaded || saving || corrupt) return
        saving = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { store.write(next) }.getOrDefault(false) }
            if (ok) entries = next
            else Toast.makeText(context, "Không lưu được bố cục. Hãy thử lại.", Toast.LENGTH_SHORT).show()
            saving = false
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
                onChange = { save(it) }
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
                    TextButton(enabled = !saving, onClick = {
                        saving = true
                        scope.launch {
                            if (withContext(Dispatchers.IO) { store.writeGap(value) }) gap = value
                            else Toast.makeText(context, "Không lưu được cài đặt.", Toast.LENGTH_SHORT).show()
                            saving = false
                        }
                    }) { Text(if (gap == value) "$value ✓" else "$value") }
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
