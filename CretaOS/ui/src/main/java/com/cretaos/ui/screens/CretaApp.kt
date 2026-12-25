package com.cretaos.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.view.KeyEvent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cretaos.domain.*
import com.cretaos.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun CretaApp(deviceInfo: List<Pair<String, String>>) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("creta", Context.MODE_PRIVATE) }
    var style by remember {
        mutableStateOf(CretaStyle.entries.find { it.name == prefs.getString("style", null) } ?: CretaStyle.BLUE)
    }
    var demo by remember { mutableStateOf(prefs.getBoolean("demo", false)) }
    var automatic by remember { mutableStateOf(prefs.getBoolean("auto", false)) }
    var diesel by remember { mutableStateOf(prefs.getBoolean("diesel", false)) }
    var facelift by remember { mutableStateOf(prefs.getBoolean("facelift", false)) }
    var day by remember { mutableStateOf(prefs.getBoolean("day", false)) }
    var arcs by remember { mutableStateOf(prefs.getBoolean("arcs", true)) }
    var h24 by remember { mutableStateOf(prefs.getBoolean("h24", true)) }
    var musicFirst by remember { mutableStateOf(prefs.getBoolean("musicFirst", false)) }
    var accent by remember { mutableLongStateOf(prefs.getLong("accent", 0L)) }
    var background by remember { mutableLongStateOf(prefs.getLong("background", 0L)) }
    var anim by remember { mutableLongStateOf(prefs.getLong("anim", 300L)) }
    fun saveLong(key: String, value: Long) = prefs.edit().putLong(key, value).apply()
    var tab by remember { mutableStateOf("Home") }
    val tick by produceState(0) { while (true) { delay(1000); value++ } }
    val data = (if (demo) DemoDataProvider(automatic) else NoDataProvider).read(tick)
    fun save(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    CretaTheme(style, day, accent, background) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.safeDrawingPadding().padding(12.dp)) {
                val now = remember(tick, h24) { SimpleDateFormat(if (h24) "EEE d MMM  HH:mm" else "EEE d MMM  h:mm a", Locale.getDefault()).format(Date()) }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("CRETA OS", color = MaterialTheme.colorScheme.primary)
                    Text(if (demo) "DEMO DATA, NOT REAL" else "No vehicle adapter")
                    Text(now)
                }
                Text(remember(tick) { status(context) })
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (tab) {
                        "Home" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                            if (musicFirst) { NowPlaying(context, tick); MediaControls(context) }
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                                Gauge("Speed km/h", data, 200f, arcs, anim.toInt())
                                Gauge("RPM", data, 6000f, arcs, anim.toInt())
                            }
                            if (!musicFirst) { NowPlaying(context, tick); MediaControls(context) }
                            Apps(context, favouritesOnly = true)
                            Weather(context)
                        }
                        "Cockpit" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                            vehicleKeys.forEach {
                                Text("$it: ${data.getValue(it).label()}", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                        "Apps" -> Apps(context)
                        "Music" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                            NowPlaying(context, tick); MediaControls(context)
                        }
                        "Vehicle" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                            VehicleDetails(prefs)
                        }
                        else -> Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                            Button({ open(context, Intent(android.provider.Settings.ACTION_HOME_SETTINGS)) }) { Text("Set default launcher") }
                            Button({ open(context, Intent(android.provider.Settings.ACTION_SETTINGS)) }) { Text("Android settings") }
                            Choices("Accent colour", listOf("Theme" to 0L, "Blue" to 0xFF2F8CFF, "Red" to 0xFFE5533D, "Silver" to 0xFFC5CCD6)) {
                                accent = it; saveLong("accent", it)
                            }
                            Choices("Night background", listOf("Theme" to 0L, "Black" to 0xFF000000, "Charcoal" to 0xFF15171B, "Navy" to 0xFF04101F)) {
                                background = it; saveLong("background", it)
                            }
                            Choices("Gauge animation", listOf("Off" to 0L, "Low" to 300L, "High" to 800L)) {
                                anim = it; saveLong("anim", it)
                            }
                            Text("Theme")
                            Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                                CretaStyle.entries.forEach {
                                    Button({ style = it; prefs.edit().putString("style", it.name).apply() }) { Text(it.title) }
                                }
                            }
                            Button({ day = !day; save("day", day) }) { Text(if (day) "Day mode" else "Night mode") }
                            Button({ arcs = !arcs; save("arcs", arcs) }) { Text(if (arcs) "Gauges: arc" else "Gauges: digital") }
                            Button({ h24 = !h24; save("h24", h24) }) { Text(if (h24) "Clock: 24 hour" else "Clock: 12 hour") }
                            Button({ musicFirst = !musicFirst; save("musicFirst", musicFirst) }) {
                                Text(if (musicFirst) "Music above gauges" else "Gauges above music")
                            }
                            Text("Vehicle (tap to change)")
                            Button({ facelift = !facelift; save("facelift", facelift) }) {
                                Text(if (facelift) "2018–2020 facelift" else "2015–2018 pre-facelift")
                            }
                            Button({ diesel = !diesel; save("diesel", diesel) }) { Text(if (diesel) "Diesel" else "Petrol") }
                            Button({ automatic = !automatic; save("auto", automatic) }) { Text(if (automatic) "Automatic" else "Manual") }
                            Button({ demo = !demo; save("demo", demo) }) { Text(if (demo) "Turn demo data off" else "Turn demo data on") }
                            deviceInfo.forEach { (name, value) -> Text("$name: $value") }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
                    listOf("Home", "Cockpit", "Maps", "Music", "Phone", "Vehicle", "Apps", "Settings").forEach { name ->
                        Button({
                            when (name) {
                                "Maps" -> open(context, Intent.createChooser(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")), "Navigate with"))
                                "Phone" -> open(context, Intent(Intent.ACTION_DIAL))
                                else -> tab = name
                            }
                        }, Modifier.weight(1f).height(64.dp), contentPadding = PaddingValues(2.dp)) { Text(name, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Gauge(key: String, data: Map<String, Reading<String>>, max: Float, arcs: Boolean, anim: Int) {
    val reading = data.getValue(key)
    val value = (reading as? Reading.Simulated)?.value
    val accent = MaterialTheme.colorScheme.primary
    val fraction by animateFloatAsState(
        ((value?.toFloatOrNull() ?: 0f) / max).coerceIn(0f, 1f), tween(anim), label = key)
    Box(Modifier.size(190.dp), Alignment.Center) {
        if (arcs) Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = Stroke(10.dp.toPx())
            val arc = Size(size.width, size.height)
            drawArc(accent.copy(alpha = 0.2f), 135f, 270f, false, Offset.Zero, arc, style = stroke)
            val sweep = 270f * fraction
            drawArc(accent, 135f, sweep, false, Offset.Zero, arc, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value ?: "--", style = MaterialTheme.typography.displayMedium)
            Text(key)
            Text(if (value == null) "Unavailable" else "Simulated")
        }
    }
}

@Composable
private fun MediaControls(context: Context) {
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    fun press(code: Int) {
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
        Button({ press(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }, Modifier.height(64.dp)) { Text("Previous") }
        Button({ press(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }, Modifier.height(64.dp)) { Text("Play / pause") }
        Button({ press(KeyEvent.KEYCODE_MEDIA_NEXT) }, Modifier.height(64.dp)) { Text("Next") }
    }
}

internal fun open(context: Context, intent: Intent) {
    runCatching { context.startActivity(intent) }
        .onFailure { Toast.makeText(context, "No app can do this", Toast.LENGTH_SHORT).show() }
}
