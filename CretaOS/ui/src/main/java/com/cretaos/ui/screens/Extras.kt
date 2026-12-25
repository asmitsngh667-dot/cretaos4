package com.cretaos.ui.screens

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

fun status(context: Context): String {
    val bt = runCatching {
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter?.isEnabled == true
    }.getOrDefault(false)
    val wifi = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    }.getOrDefault(false)
    val gps = runCatching {
        (context.getSystemService(Context.LOCATION_SERVICE) as LocationManager)
            .isProviderEnabled(LocationManager.GPS_PROVIDER)
    }.getOrDefault(false)
    fun s(on: Boolean) = if (on) "on" else "off"
    return "BT ${s(bt)} | Wi-Fi ${s(wifi)} | GPS ${s(gps)}"
}

@Composable
fun NowPlaying(context: Context, tick: Int) {
    val result = remember(tick) {
        runCatching {
            (context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager)
                .getActiveSessions(ComponentName(context.packageName, "com.cretaos.launcher.MediaListener"))
                .firstOrNull()
        }
    }
    if (result.isFailure) {
        Button({
            runCatching { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }) { Text("Allow song details") }
        return
    }
    val player = result.getOrNull()
    val info = player?.metadata
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        info?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)?.let {
            Image(it.asImageBitmap(), "Album art", Modifier.size(72.dp))
        }
        Column {
            Text(info?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Nothing playing")
            Text(info?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "")
            val length = info?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
            val state = player?.playbackState
            if (length > 0 && state != null) {
                val moved = if (state.state == PlaybackState.STATE_PLAYING)
                    ((SystemClock.elapsedRealtime() - state.lastPositionUpdateTime) * state.playbackSpeed).toLong() else 0L
                val done = ((state.position + moved).toFloat() / length).coerceIn(0f, 1f)
                LinearProgressIndicator(progress = { done })
            }
        }
    }
}

@Composable
fun Weather(context: Context) {
    var text by remember { mutableStateOf("Tap for weather and location") }
    var request by remember { mutableIntStateOf(0) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { request++ }
    LaunchedEffect(request) {
        if (request == 0) return@LaunchedEffect
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val place = lm.getProviders(true).firstNotNullOfOrNull {
            runCatching { lm.getLastKnownLocation(it) }.getOrNull()
        }
        if (place == null) {
            text = "No location yet. Allow it, open Maps once, then retry."
            return@LaunchedEffect
        }
        val at = String.format(Locale.US, "latitude=%.2f&longitude=%.2f", place.latitude, place.longitude)
        text = withContext(Dispatchers.IO) {
            runCatching {
                val json = URL("https://api.open-meteo.com/v1/forecast?$at&current=temperature_2m").readText()
                val temp = JSONObject(json).getJSONObject("current").getDouble("temperature_2m")
                "$temp °C near ${String.format(Locale.US, "%.2f, %.2f", place.latitude, place.longitude)} (Open-Meteo)"
            }.getOrDefault("Weather unavailable")
        }
    }
    TextButton({
        ask.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }) { Text(text) }
}
