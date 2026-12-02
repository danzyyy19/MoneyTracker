package com.danzyyy.moneytracker.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.danzyyy.moneytracker.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class ExportSavedFile(
    val uri: Uri,
    val fileName: String,
    val folderLocation: String,
    val mimeType: String,
    val isBackup: Boolean
)

class ExportFileManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID_BACKUP = "moneytracker_backup_exports"
        private const val NOTIFICATION_ID_BACKUP = 2601
        private const val NOTIFICATION_ID_CSV = 2602
        private const val REQ_OPEN_BASE = 2610
        private const val REQ_SHARE_BASE = 2620

        private val fileTimestampFormatter: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm")

        fun buildBackupFileName(now: LocalDateTime = LocalDateTime.now()): String {
            return "backup-${now.format(fileTimestampFormatter)}.json"
        }

        fun buildCsvFileName(now: LocalDateTime = LocalDateTime.now()): String {
            return "transaksi-${now.format(fileTimestampFormatter)}.csv"
        }

        /**
         * Mengubah SAF documentId (mis. "primary:Download/MoneyTracker/backup-2026-12-02-0900.json")
         * menjadi lokasi folder yang mudah dibaca manusia.
         */
        fun formatDocumentIdLocation(docId: String?, fileName: String): String {
            if (docId.isNullOrBlank()) return "Folder pilihan perangkat"
            val trimmed = docId.trim()
            if (trimmed.startsWith("raw:", ignoreCase = true)) {
                val rawPath = trimmed.removePrefix("raw:").removePrefix("RAW:")
                val normalized = rawPath.replace('\\', '/')
                val parent = normalized.substringBeforeLast('/', "").trim('/')
                val cleaned = parent
                    .removePrefix("storage/emulated/0")
                    .removePrefix("sdcard")
                    .trim('/')
                return if (cleaned.isEmpty()) {
                    "Penyimpanan Internal"
                } else {
                    "Penyimpanan Internal / ${cleaned.replace("/", " / ")}"
                }
            }

            val colonIdx = trimmed.indexOf(':')
            if (colonIdx > 0) {
                val volume = trimmed.substring(0, colonIdx)
                val relPath = trimmed.substring(colonIdx + 1).replace('\\', '/').trim('/')
                if (volume.equals("msf", ignoreCase = true) || volume.equals("msd", ignoreCase = true)) {
                    return "Folder pilihan perangkat"
                }
                val rootLabel = if (volume.equals("primary", ignoreCase = true)) {
                    "Penyimpanan Internal"
                } else {
                    "Penyimpanan Eksternal ($volume)"
                }
                val parentPath = when {
                    relPath.isEmpty() -> ""
                    relPath.endsWith(fileName, ignoreCase = true) -> relPath.substringBeforeLast('/', "")
                    relPath.contains('/') -> relPath.substringBeforeLast('/', "")
                    else -> ""
                }.trim('/')
                return if (parentPath.isEmpty()) {
                    rootLabel
                } else {
                    "$rootLabel / ${parentPath.replace("/", " / ")}"
                }
            }

            return "Folder pilihan perangkat"
        }
    }

    fun ensureBackupChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID_BACKUP) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID_BACKUP,
                    "Backup",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifikasi hasil penyimpanan file backup JSON dan ekspor CSV"
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    fun canPostBackupNotification(): Boolean {
        val osEnabled = runCatching {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(false)
        if (!osEnabled) return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = nm?.getNotificationChannel(CHANNEL_ID_BACKUP)
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }

    suspend fun writeTextToDocumentUri(
        uri: Uri,
        content: String,
        fallbackFileName: String,
        mimeType: String,
        isBackup: Boolean
    ): Result<ExportSavedFile> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val stream = runCatching { resolver.openOutputStream(uri, "wt") }.getOrNull()
                ?: resolver.openOutputStream(uri)
                ?: error("Tidak dapat membuka lokasi tujuan file.")
            stream.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
            }

            val resolvedName = queryDisplayName(uri) ?: fallbackFileName
            val docId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
            val folderLocation = formatDocumentIdLocation(docId, resolvedName)

            ExportSavedFile(
                uri = uri,
                fileName = resolvedName,
                folderLocation = folderLocation,
                mimeType = mimeType,
                isBackup = isBackup
            )
        }
    }

    suspend fun readTextFromDocumentUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val text = resolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("Tidak dapat membaca file yang dipilih.")
            if (text.isBlank()) error("File yang dipilih kosong.")
            text
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx)?.takeIf { it.isNotBlank() } else null
            }
        }.getOrNull()
    }

    fun buildOpenFileIntent(file: ExportSavedFile): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(file.uri, file.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildShareFileIntent(file: ExportSavedFile): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = file.mimeType
            putExtra(Intent.EXTRA_STREAM, file.uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                if (file.isBackup) "Backup MoneyTracker (${file.fileName})" else "Laporan CSV MoneyTracker (${file.fileName})"
            )
            clipData = ClipData.newRawUri(file.fileName, file.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(
            sendIntent,
            if (file.isBackup) "Bagikan File Backup" else "Bagikan File CSV"
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    @SuppressLint("MissingPermission")
    fun postExportSavedNotification(file: ExportSavedFile): Boolean {
        ensureBackupChannel()
        if (!canPostBackupNotification()) return false

        val notifId = if (file.isBackup) NOTIFICATION_ID_BACKUP else NOTIFICATION_ID_CSV
        val offset = if (file.isBackup) 0 else 1
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val openPending = PendingIntent.getActivity(
            context,
            REQ_OPEN_BASE + offset,
            buildOpenFileIntent(file),
            flags
        )
        val sharePending = PendingIntent.getActivity(
            context,
            REQ_SHARE_BASE + offset,
            buildShareFileIntent(file),
            flags
        )

        val title = if (file.isBackup) "Backup tersimpan" else "Laporan CSV tersimpan"
        val body = "${file.fileName}\nLokasi: ${file.folderLocation}"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_BACKUP)
            .setSmallIcon(R.drawable.ic_stat_moneytracker)
            .setContentTitle(title)
            .setContentText(file.fileName)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "Buka", openPending)
            .addAction(0, "Bagikan", sharePending)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
            true
        }.getOrDefault(false)
    }
}
