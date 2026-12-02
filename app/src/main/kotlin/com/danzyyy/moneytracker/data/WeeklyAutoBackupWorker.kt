package com.danzyyy.moneytracker.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.danzyyy.moneytracker.MoneyTrackerApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * Auto-backup mingguan (WorkManager — Fase 3.6) yang menyimpan salinan JSON lokal
 * di folder internal `filesDir/auto_backups/` dan menjaga maksimal 4 arsip terakhir.
 */
class WeeklyAutoBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        runCatching {
            val app = applicationContext as? MoneyTrackerApp ?: return@withContext Result.failure()
            val json = app.repository.exportBackupJson()
            val dir = File(applicationContext.filesDir, AUTO_BACKUP_DIR).apply { mkdirs() }
            val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))
            val outFile = File(dir, "backup-$stamp.json")
            outFile.writeText(json, Charsets.UTF_8)

            // Rotasi: simpan maksimal 4 salinan terbaru
            dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
                ?.sortedByDescending { it.lastModified() }
                ?.drop(MAX_ARCHIVES)
                ?.forEach { it.delete() }

            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "moneytracker_weekly_auto_backup"
        const val AUTO_BACKUP_DIR = "auto_backups"
        private const val MAX_ARCHIVES = 4
    }
}

object WeeklyAutoBackupScheduler {
    fun sync(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<WeeklyAutoBackupWorker>(
                repeatInterval = 7,
                repeatIntervalTimeUnit = TimeUnit.DAYS
            ).build()
            wm.enqueueUniquePeriodicWork(
                WeeklyAutoBackupWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } else {
            wm.cancelUniqueWork(WeeklyAutoBackupWorker.WORK_NAME)
        }
    }

    fun latestAutoBackupInfo(context: Context): String? {
        val dir = File(context.filesDir, WeeklyAutoBackupWorker.AUTO_BACKUP_DIR)
        val latest = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?.maxByOrNull { it.lastModified() }
            ?: return null
        return latest.name
    }
}
