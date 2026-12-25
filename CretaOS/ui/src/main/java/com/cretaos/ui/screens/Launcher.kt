package com.cretaos.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private data class App(val name: String, val pkg: String)

private fun installed(context: Context): List<App> {
    val pm = context.packageManager
    return pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        .map { App(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
        .distinctBy { it.pkg }
        .sortedBy { it.name.lowercase() }
}

/** App drawer, or a single row of favourites for the home screen. Long press an app for options. */
@Composable
fun Apps(context: Context, favouritesOnly: Boolean = false) {
    val prefs = remember { context.getSharedPreferences("creta", Context.MODE_PRIVATE) }
    var pinned by remember { mutableStateOf(prefs.getStringSet("pinned", null).orEmpty().toSet()) }
    var hidden by remember { mutableStateOf(prefs.getStringSet("hidden", null).orEmpty().toSet()) }
    var showHidden by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<App?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val all = remember(refresh) { installed(context) }

    fun toggle(key: String, set: Set<String>, pkg: String): Set<String> {
        val next = if (pkg in set) set - pkg else set + pkg
        prefs.edit().putStringSet(key, next).apply()
        return next
    }

    if (favouritesOnly) {
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            all.filter { it.pkg in pinned }.forEach { app ->
                Tile(context, app, { selected = app })
            }
        }
    } else {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(search, { search = it }, Modifier.weight(1f),
                    label = { Text("Search apps (park first)") }, singleLine = true)
                TextButton({ refresh++ }) { Text("Refresh") }
                TextButton({ showHidden = !showHidden }) { Text(if (showHidden) "Done" else "Hidden apps") }
            }
            val shown = all.filter { (it.pkg in hidden) == showHidden && it.name.contains(search, ignoreCase = true) }
            LazyVerticalGrid(GridCells.Adaptive(120.dp)) {
                items(shown, key = { it.pkg }) { app -> Tile(context, app, { selected = app }) }
            }
        }
    }

    selected?.let { app ->
        val uri = Uri.parse("package:${app.pkg}")
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(app.name) },
            confirmButton = { TextButton({ selected = null }) { Text("Close") } },
            text = {
                Column {
                    TextButton({ pinned = toggle("pinned", pinned, app.pkg); selected = null }) {
                        Text(if (app.pkg in pinned) "Remove from home" else "Add to home")
                    }
                    TextButton({ hidden = toggle("hidden", hidden, app.pkg); selected = null }) {
                        Text(if (app.pkg in hidden) "Unhide" else "Hide")
                    }
                    TextButton({ open(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)) }) { Text("App info") }
                    TextButton({ open(context, Intent(Intent.ACTION_DELETE, uri)); selected = null }) { Text("Uninstall") }
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Tile(context: Context, app: App, onLongPress: () -> Unit) {
    val icon = remember(app.pkg) {
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(app.pkg)
            val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
            drawable.setBounds(0, 0, 96, 96)
            drawable.draw(android.graphics.Canvas(bitmap))
            bitmap.asImageBitmap()
        }.getOrNull()
    }
    Column(
        Modifier.width(120.dp).combinedClickable(
            onClick = { context.packageManager.getLaunchIntentForPackage(app.pkg)?.let { open(context, it) } },
            onLongClick = onLongPress,
        ).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        icon?.let { Image(it, null, Modifier.size(56.dp)) }
        Text(app.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
