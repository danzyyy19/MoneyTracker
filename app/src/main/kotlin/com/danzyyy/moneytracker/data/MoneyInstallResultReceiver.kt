package com.danzyyy.moneytracker.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface InstallCommitEvent {
    data object Succeeded : InstallCommitEvent
    data object Aborted : InstallCommitEvent
    data class Failed(val message: String) : InstallCommitEvent
}

/**
 * Explicit BroadcastReceiver for PackageInstaller.Session commit callbacks.
 * Using an explicit component avoids Android 14/15 IllegalArgumentException on mutable implicit PendingIntents
 * and handles confirmation prompts reliably across Samsung One UI, Xiaomi HyperOS, Oppo ColorOS, Vivo, and Pixel.
 */
class MoneyInstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -999)
        val rawMsg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = IntentCompat.getParcelableExtra(
                    intent,
                    Intent.EXTRA_INTENT,
                    Intent::class.java
                )
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching {
                        context.startActivity(confirmIntent)
                    }.onFailure { err ->
                        _events.tryEmit(
                            InstallCommitEvent.Failed(
                                err.message ?: "Gagal membuka dialog pemasangan sistem."
                            )
                        )
                    }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                _events.tryEmit(InstallCommitEvent.Succeeded)
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                _events.tryEmit(InstallCommitEvent.Aborted)
            }
            else -> {
                val friendly = when {
                    rawMsg.contains("INCOMPATIBLE", ignoreCase = true) ||
                        rawMsg.contains("CONFLICT", ignoreCase = true) ->
                        "Konflik tanda tangan dengan versi lama. Backup JSON dulu, hapus versi lama, lalu pasang versi baru."
                    rawMsg.contains("STORAGE", ignoreCase = true) ->
                        "Ruang penyimpanan perangkat penuh untuk memasang pembaruan."
                    rawMsg.isNotBlank() -> rawMsg
                    else -> "Gagal memasang pembaruan (kode $status)."
                }
                _events.tryEmit(InstallCommitEvent.Failed(friendly))
            }
        }
    }

    companion object {
        private val _events = MutableSharedFlow<InstallCommitEvent>(extraBufferCapacity = 4)
        val events = _events.asSharedFlow()
    }
}
