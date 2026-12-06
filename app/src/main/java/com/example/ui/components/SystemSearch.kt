package com.example.ui.components

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Process
import androidx.annotation.RequiresApi
import java.util.Locale
import android.util.Log

// Finder is optional OEM software. Its package is a capability probe, not a One UI API contract.
internal const val SAMSUNG_FINDER_PACKAGE = "com.samsung.android.app.galaxyfinder"
// Some One UI versions expose search from the Home package instead of a standalone Finder entry.
internal const val SAMSUNG_HOME_PACKAGE = "com.sec.android.app.launcher"
// Optional compatibility probe, not a documented One UI integration API.
internal const val SAMSUNG_HOME_SEARCH_ACTIVITY = "com.sec.android.app.launcher.search.SearchActivity"

internal fun oneUiHomeSearchIntent(): Intent =
    Intent(Intent.ACTION_MAIN).apply {
        component = ComponentName(SAMSUNG_HOME_PACKAGE, SAMSUNG_HOME_SEARCH_ACTIVITY)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

/**
 * Some One UI builds export their Home Finder activity without a search intent
 * filter. Only attempt this known component for a user-initiated blank search;
 * never bypass Android's export/permission checks or depend on private APIs.
 */
internal fun launchOneUiHomeSearch(context: Context): Boolean {
    val intent = oneUiHomeSearchIntent()
    val component = intent.component ?: return false
    val pm = context.packageManager
    val info = try {
        pm.getActivityInfo(component, 0)
    } catch (_: PackageManager.NameNotFoundException) {
        Log.d("HuynFinder", "One UI Home search component unavailable")
        return false
    } catch (_: SecurityException) {
        Log.d("HuynFinder", "One UI Home search component not accessible")
        return false
    }
    if (info.packageName != component.packageName || info.name != component.className ||
        !info.exported || !info.enabled || info.applicationInfo?.enabled == false) {
        Log.d("HuynFinder", "One UI Home search component not exported or enabled")
        return false
    }
    val permission = info.permission
    if (!permission.isNullOrBlank() &&
        pm.checkPermission(permission, context.packageName) != PackageManager.PERMISSION_GRANTED) {
        Log.d("HuynFinder", "One UI Home search component requires unavailable permission")
        return false
    }
    return try {
        context.startActivity(intent)
        Log.d("HuynFinder", "One UI Home search launch accepted")
        true
    } catch (_: ActivityNotFoundException) {
        Log.d("HuynFinder", "One UI Home search component disappeared")
        false
    } catch (_: SecurityException) {
        Log.d("HuynFinder", "One UI Home search launch denied")
        false
    }
}

internal fun finderSearchIntent(query: String): Intent =
    Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH).apply {
        setPackage(SAMSUNG_FINDER_PACKAGE)
        if (query.isNotBlank()) putExtra(SearchManager.QUERY, query)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

/** Only launch an activity that Finder actually exports for the requested public intent. */
private fun startExportedFinderActivity(context: Context, intent: Intent): Boolean {
    val activity = try {
        // MAIN/LAUNCHER entries need not declare CATEGORY_DEFAULT.
        val flags = if (intent.action == Intent.ACTION_MAIN) 0 else PackageManager.MATCH_DEFAULT_ONLY
        context.packageManager.resolveActivity(intent, flags)?.activityInfo
    } catch (_: SecurityException) {
        null
    }
    val expectedPackage = intent.`package` ?: intent.component?.packageName ?: return false
    if (expectedPackage != SAMSUNG_FINDER_PACKAGE && expectedPackage != SAMSUNG_HOME_PACKAGE) return false
    if (activity?.exported != true || !activity.enabled || activity.packageName != expectedPackage) {
        Log.d("HuynFinder", "No exported enabled handler for " + expectedPackage + " / " + intent.action)
        return false
    }
    val requiredPermission = activity.permission
    if (!requiredPermission.isNullOrBlank() &&
        context.packageManager.checkPermission(requiredPermission, context.packageName) != PackageManager.PERMISSION_GRANTED) {
        Log.d("HuynFinder", "Handler requires unavailable permission")
        return false
    }

    return try {
        context.startActivity(Intent(intent).setComponent(ComponentName(activity.packageName, activity.name)))
        Log.d("HuynFinder", "Public search launch requested: " + expectedPackage + " / " + intent.action)
        true
    } catch (_: ActivityNotFoundException) {
        Log.d("HuynFinder", "Handler no longer available")
        false
    } catch (_: SecurityException) {
        Log.d("HuynFinder", "System denied handler launch")
        false
    }
}

/** Only public search actions resolved within Samsung's known packages; no private class names. */
internal fun samsungSearchIntent(packageName: String, action: String, query: String): Intent =
    Intent(action).apply {
        setPackage(packageName)
        putExtra(SearchManager.QUERY, query)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

/** A blank Finder request may be opened as a normal app in the current profile. */
private fun launchFinderApp(context: Context): Boolean {
    val pm = context.packageManager
    val launchIntent = try {
        pm.getLaunchIntentForPackage(SAMSUNG_FINDER_PACKAGE)
    } catch (_: SecurityException) {
        null
    }
    if (launchIntent != null &&
        startExportedFinderActivity(context, launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) return true

    // LauncherApps may synthesize an app-details entry for non-launchable packages.
    // Intersect its list with actual MAIN/LAUNCHER activities; never start a synthetic entry.
    return try {
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(SAMSUNG_FINDER_PACKAGE)
        val publicComponents = pm.queryIntentActivities(main, 0).mapNotNull { resolved ->
            val info = resolved.activityInfo ?: return@mapNotNull null
            if (info.packageName != SAMSUNG_FINDER_PACKAGE || !info.exported || !info.enabled ||
                (!info.permission.isNullOrBlank() &&
                    pm.checkPermission(info.permission, context.packageName) != PackageManager.PERMISSION_GRANTED)
            ) null else ComponentName(info.packageName, info.name)
        }.toSet()
        val launcher = context.getSystemService(LauncherApps::class.java) ?: return false
        val user = Process.myUserHandle()
        val candidates = launcher.getActivityList(SAMSUNG_FINDER_PACKAGE, user)
            .map { it.componentName }.distinct().filter { it in publicComponents }
        val component = candidates.singleOrNull() ?: return false
        launcher.startMainActivity(component, user, null, null)
        Log.d("HuynFinder", "Public launcher entry accepted")
        true
    } catch (_: RuntimeException) {
        Log.d("HuynFinder", "No accessible Finder launcher entry")
        false
    }
}

internal fun isFinderSearchShortcutLabel(label: CharSequence?): Boolean =
    label?.toString()?.trim()?.lowercase(Locale.ROOT) in
        setOf("finder", "s finder", "home finder", "search", "tìm kiếm")

@RequiresApi(25)
private fun launchFinderShortcut(context: Context): Boolean = try {
    val launcher = context.getSystemService(LauncherApps::class.java)
    if (launcher == null || !launcher.hasShortcutHostPermission()) false else {
        val query = LauncherApps.ShortcutQuery()
            .setPackage(SAMSUNG_FINDER_PACKAGE)
            .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
        val matches = launcher.getShortcuts(query, Process.myUserHandle()).orEmpty()
            .filter { it.isEnabled && it.`package` == SAMSUNG_FINDER_PACKAGE &&
                (isFinderSearchShortcutLabel(it.shortLabel) || isFinderSearchShortcutLabel(it.longLabel)) }
        // Avoid guessing between distinct published shortcuts.
        val shortcut = matches.singleOrNull()
        if (shortcut == null) false else {
            launcher.startShortcut(shortcut, null, null)
            Log.d("HuynFinder", "Published Finder shortcut accepted")
            true
        }
    }
} catch (_: RuntimeException) {
    Log.d("HuynFinder", "No accessible Finder shortcut")
    false
}

/** A true result means Android accepted the launch, not that Samsung rendered a search screen. */
internal fun launchSamsungFinder(context: Context, query: String = ""): Boolean {
    // A blank search may use the verified exported Home component. Its query
    // contract is undocumented, so never send or silently discard typed text.
    if (query.isBlank() && launchOneUiHomeSearch(context)) return true
    if (query.isBlank() && launchFinderApp(context)) return true
    if (startExportedFinderActivity(context, finderSearchIntent(query))) return true

    // ACTION_SEARCH is a public Android search contract; try only exported, permitted handlers.
    val alternatives = listOf(
        samsungSearchIntent(SAMSUNG_FINDER_PACKAGE, Intent.ACTION_SEARCH, query),
        samsungSearchIntent(SAMSUNG_HOME_PACKAGE, SearchManager.INTENT_ACTION_GLOBAL_SEARCH, query),
        samsungSearchIntent(SAMSUNG_HOME_PACKAGE, Intent.ACTION_SEARCH, query)
    )
    if (alternatives.any { startExportedFinderActivity(context, it) }) return true

    // Only published Finder shortcuts, never One UI Home's generic launcher entry.
    return query.isBlank() && Build.VERSION.SDK_INT >= 25 && launchFinderShortcut(context)
}
