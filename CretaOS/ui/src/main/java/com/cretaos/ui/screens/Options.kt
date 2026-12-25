package com.cretaos.ui.screens

import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun VehicleDetails(prefs: SharedPreferences) {
    var variant by remember { mutableStateOf(prefs.getString("variant", "").orEmpty()) }
    var features by remember { mutableStateOf(prefs.getStringSet("features", null).orEmpty().toSet()) }
    OutlinedTextField(variant, { variant = it; prefs.edit().putString("variant", it).apply() },
        label = { Text("Variant (edit when parked)") }, singleLine = true)
    listOf("Reverse camera", "Parking sensors", "Steering controls", "Automatic climate control").forEach { name ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(name in features, { on ->
                features = if (on) features + name else features - name
                prefs.edit().putStringSet("features", features).apply()
            })
            Text(name)
        }
    }
}

@Composable
fun Choices(title: String, options: List<Pair<String, Long>>, onPick: (Long) -> Unit) {
    Text(title)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (name, value) -> Button({ onPick(value) }, Modifier.height(56.dp)) { Text(name) } }
    }
}
