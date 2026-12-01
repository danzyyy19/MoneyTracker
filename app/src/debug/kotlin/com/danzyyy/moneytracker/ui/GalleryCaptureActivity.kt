package com.danzyyy.moneytracker.ui

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf

class GalleryCaptureActivity : ComponentActivity() {
    private val currentScreen = mutableStateOf("02")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        currentScreen.value = intent?.getStringExtra("screen") ?: "02"
        setContent {
            when (currentScreen.value) {
                "01" -> Gallery01BerandaAwal()
                "02" -> Gallery02BerandaAktif()
                "03" -> Gallery03CicilanKartu()
                "04" -> Gallery04Riwayat()
                "05" -> Gallery05Analisis()
                "06" -> Gallery06Akun()
                "07" -> Gallery07TemaGelapKopi()
                "08" -> Gallery08PeriodPicker()
                "09" -> Gallery09DetailKartu()
                else -> Gallery02BerandaAktif()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("screen")?.let { currentScreen.value = it }
    }
}
