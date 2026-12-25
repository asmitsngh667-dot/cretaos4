package com.cretaos.launcher

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cretaos.ui.screens.CretaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val m = resources.displayMetrics
        val info = listOf(
            "Maker and model" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "Android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Processor type" to Build.SUPPORTED_ABIS.joinToString(),
            "App area" to "${m.widthPixels} x ${m.heightPixels} px",
            "Density" to "${m.densityDpi} dpi (scale ${m.density})",
        )
        setContent { CretaApp(info) }
    }
}
