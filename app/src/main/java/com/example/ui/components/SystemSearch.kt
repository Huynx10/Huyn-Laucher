package com.example.ui.components

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.ComponentName
import android.content.pm.PackageManager
import android.util.Log

// Finder is optional OEM software. Its package is a capability probe, not a One UI API contract.
internal const val SAMSUNG_FINDER_PACKAGE = "com.samsung.android.app.galaxyfinder"
// Some One UI versions expose search from the Home package instead of a standalone Finder entry.
internal const val SAMSUNG_HOME_PACKAGE = "com.sec.android.app.launcher"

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

/** A true result means Android accepted the launch, not that Samsung rendered a search screen. */
internal fun launchSamsungFinder(context: Context, query: String = ""): Boolean {
    if (startExportedFinderActivity(context, finderSearchIntent(query))) return true

    // ACTION_SEARCH is a public Android search contract; try only exported, permitted handlers.
    val alternatives = listOf(
        samsungSearchIntent(SAMSUNG_FINDER_PACKAGE, Intent.ACTION_SEARCH, query),
        samsungSearchIntent(SAMSUNG_HOME_PACKAGE, SearchManager.INTENT_ACTION_GLOBAL_SEARCH, query),
        samsungSearchIntent(SAMSUNG_HOME_PACKAGE, Intent.ACTION_SEARCH, query)
    )
    if (alternatives.any { startExportedFinderActivity(context, it) }) return true

    // Never start One UI Home itself or discard a typed query through a generic launcher entry.
    if (query.isNotBlank()) return false
    val launchIntent = try {
        context.packageManager.getLaunchIntentForPackage(SAMSUNG_FINDER_PACKAGE)
    } catch (_: SecurityException) {
        null
    } ?: return false
    return startExportedFinderActivity(context, launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
