package com.danzyyy.moneytracker.data

import android.app.PendingIntent
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.danzyyy.moneytracker.BuildConfig
import com.danzyyy.moneytracker.domain.AppReleaseInfo
import com.danzyyy.moneytracker.domain.AppUpdateParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

sealed interface UpdateCheckResult {
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class Available(val release: AppReleaseInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface ApkDownloadResult {
    data class Success(val apkFile: File) : ApkDownloadResult
    data class Error(val message: String) : ApkDownloadResult
}

sealed interface InstallLaunchResult {
    data class ViewIntent(val intent: Intent) : InstallLaunchResult
    data object SessionStarted : InstallLaunchResult
    data class NeedPermission(val permissionIntent: Intent) : InstallLaunchResult
    data class Error(val message: String) : InstallLaunchResult
}

class AppUpdateManager(private val context: Context) {

    companion object {
        private const val LATEST_RELEASE_API =
            "https://api.github.com/repos/danzyyy19/MoneyTracker/releases/latest"
        private const val USER_AGENT = "MoneyTracker-Android-Updater"
        private const val PREFS_NAME = "money_tracker_updater"
        private const val KEY_PENDING_APK_PATH = "pending_apk_path"
        const val ACTION_INSTALL_COMMIT = "com.danzyyy.moneytracker.ACTION_INSTALL_COMMIT"
    }

    private val updaterPrefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val currentVersionName: String get() = BuildConfig.VERSION_NAME
    val currentVersionCode: Int get() = BuildConfig.VERSION_CODE

    private fun getPackageArchiveInfoCompat(apkPath: String, flags: Int = 0): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageArchiveInfo(
                    apkPath,
                    PackageManager.PackageInfoFlags.of(flags.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageArchiveInfo(apkPath, flags)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun extractCertDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            if (signingInfo != null) {
                if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
                else signingInfo.signingCertificateHistory
            } else {
                emptyArray()
            }
        } else {
            info.signatures
        } ?: emptyArray()

        if (signatures.isEmpty()) return emptySet()
        val md = MessageDigest.getInstance("SHA-256")
        return signatures.mapTo(mutableSetOf()) { sig ->
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }
    }

    private fun hasCompatibleSignature(apkPath: String): Boolean {
        return runCatching {
            val signFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(signFlag.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, signFlag)
            }
            val archiveInfo = getPackageArchiveInfoCompat(apkPath, signFlag) ?: return@runCatching true
            val installedDigests = extractCertDigests(installedInfo)
            val archiveDigests = extractCertDigests(archiveInfo)
            if (installedDigests.isEmpty() || archiveDigests.isEmpty()) return@runCatching true
            installedDigests.any { it in archiveDigests }
        }.getOrDefault(true)
    }

    fun isValidNewerMatchingApk(apkFile: File): Boolean {
        if (!apkFile.exists() || apkFile.length() < 100_000L) return false
        val info = getPackageArchiveInfoCompat(apkFile.absolutePath) ?: return false
        if (info.packageName != context.packageName) return false
        val archiveVersionCode = PackageInfoCompat.getLongVersionCode(info)
        return archiveVersionCode > currentVersionCode.toLong() && hasCompatibleSignature(apkFile.absolutePath)
    }

    fun validateApkForInstall(apkFile: File): String? {
        if (!apkFile.exists() || apkFile.length() < 100_000L) {
            return "File APK tidak ditemukan atau rusak."
        }
        val info = getPackageArchiveInfoCompat(apkFile.absolutePath)
            ?: return "File APK tidak valid atau unduhan belum lengkap."
        if (info.packageName != context.packageName) {
            return "Paket APK (${info.packageName}) berbeda dengan aplikasi terpasang (${context.packageName}). Unduh rilis yang sesuai."
        }
        val archiveVersionCode = PackageInfoCompat.getLongVersionCode(info)
        if (archiveVersionCode <= currentVersionCode.toLong()) {
            return "APK versi ini (${info.versionName ?: archiveVersionCode}) tidak lebih baru dari versi terpasang ($currentVersionName)."
        }
        if (!hasCompatibleSignature(apkFile.absolutePath)) {
            return "Tanda tangan APK tidak cocok dengan aplikasi terpasang sehingga pembaruan dibatalkan."
        }
        return null
    }

    suspend fun checkLatestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                useCaches = false
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error("Server rilis merespons kode $code.")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()

            val parsed = AppUpdateParser.parseReleaseJson(body)
                ?: return@withContext UpdateCheckResult.Error("Respons info rilis tidak valid.")

            if (AppUpdateParser.isNewerVersion(parsed.tagName, currentVersionName)) {
                UpdateCheckResult.Available(parsed)
            } else {
                UpdateCheckResult.UpToDate(currentVersionName)
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error("Tidak dapat memeriksa pembaruan. Periksa koneksi internet.")
        }
    }

    suspend fun downloadReleaseApk(
        release: AppReleaseInfo,
        onProgress: (Int) -> Unit
    ): ApkDownloadResult = withContext(Dispatchers.IO) {
        val urlStr = release.apkDownloadUrl
            ?: return@withContext ApkDownloadResult.Error("Berkas APK belum tersedia pada rilis ${release.tagName}.")

        val updatesDir = File(context.cacheDir, "updates").apply {
            if (!exists()) mkdirs()
        }
        updatesDir.listFiles()?.forEach { old ->
            if (old.isFile && (old.name.endsWith(".apk") || old.name.endsWith(".part"))) {
                old.delete()
            }
        }

        val safeTag = release.tagName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val targetFile = File(updatesDir, "MoneyTracker-$safeTag.apk")
        val tempFile = File(updatesDir, "MoneyTracker-$safeTag.apk.part")

        var conn: HttpURLConnection? = null
        try {
            var currentUrl = urlStr
            var redirects = 0
            while (true) {
                val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    setRequestProperty("User-Agent", USER_AGENT)
                }
                val status = c.responseCode
                if (status in 300..399 && redirects < 5) {
                    val loc = c.getHeaderField("Location")
                    c.disconnect()
                    if (loc.isNullOrBlank()) {
                        return@withContext ApkDownloadResult.Error("Tautan unduhan tidak valid.")
                    }
                    currentUrl = URL(URL(currentUrl), loc).toString()
                    redirects++
                } else {
                    conn = c
                    break
                }
            }

            val activeConn = conn
            val status = activeConn.responseCode
            if (status !in 200..299) {
                return@withContext ApkDownloadResult.Error("Gagal mengunduh APK (kode HTTP $status).")
            }

            val totalBytes = activeConn.contentLengthLong.let { len ->
                if (len > 0L) len else release.apkSizeBytes
            }
            var downloaded = 0L
            var lastReportedPct = -1

            activeConn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded < 100_000L) {
                tempFile.delete()
                return@withContext ApkDownloadResult.Error("File APK yang diunduh rusak atau tidak lengkap.")
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            val err = validateApkForInstall(targetFile)
            if (err != null) {
                targetFile.delete()
                return@withContext ApkDownloadResult.Error(err)
            }

            onProgress(100)
            ApkDownloadResult.Success(targetFile)
        } catch (_: Exception) {
            tempFile.delete()
            ApkDownloadResult.Error("Unduhan terputus. Pastikan koneksi internet stabil.")
        } finally {
            conn?.disconnect()
        }
    }

    fun getExistingCachedApk(tagName: String): File? {
        val safeTag = tagName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(File(context.cacheDir, "updates"), "MoneyTracker-$safeTag.apk")
        return if (isValidNewerMatchingApk(file)) {
            file
        } else {
            if (file.exists()) file.delete()
            null
        }
    }

    suspend fun findValidCachedApkAsync(): File? = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates")
        if (!dir.exists()) return@withContext null
        val files = dir.listFiles().orEmpty()
        var best: File? = null
        for (f in files) {
            if (!f.isFile || !f.name.endsWith(".apk")) continue
            if (isValidNewerMatchingApk(f)) {
                if (best == null || f.lastModified() > best.lastModified()) {
                    best = f
                }
            } else {
                f.delete()
            }
        }
        best
    }

    fun clearCachedApksAndPendingState() {
        runCatching {
            File(context.cacheDir, "updates").listFiles()?.forEach { f ->
                if (f.isFile) f.delete()
            }
        }
        savePendingInstallPath(null)
    }

    fun savePendingInstallPath(path: String?) {
        updaterPrefs.edit().apply {
            if (path.isNullOrBlank()) remove(KEY_PENDING_APK_PATH)
            else putString(KEY_PENDING_APK_PATH, path)
        }.commit()
    }

    fun consumePendingInstallPath(): String? {
        val path = updaterPrefs.getString(KEY_PENDING_APK_PATH, null) ?: return null
        updaterPrefs.edit().remove(KEY_PENDING_APK_PATH).commit()
        return path
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun buildInstallPermissionIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
    }

    suspend fun prepareInstall(apkPath: String): InstallLaunchResult = withContext(Dispatchers.IO) {
        val apkFile = File(apkPath)
        val validationError = validateApkForInstall(apkFile)
        if (validationError != null) {
            savePendingInstallPath(null)
            return@withContext InstallLaunchResult.Error(validationError)
        }

        if (!canRequestPackageInstalls()) {
            savePendingInstallPath(apkPath)
            return@withContext InstallLaunchResult.NeedPermission(buildInstallPermissionIntent())
        }

        savePendingInstallPath(null)
        return@withContext runCatching {
            val viewIntent = buildViewApkIntent(apkFile)
            if (viewIntent.resolveActivity(context.packageManager) != null) {
                InstallLaunchResult.ViewIntent(viewIntent)
            } else {
                startFallbackInstallSession(apkPath)
            }
        }.getOrElse { err ->
            InstallLaunchResult.Error("Gagal menyiapkan file installer: ${err.message ?: "error"}")
        }
    }

    suspend fun startFallbackInstallSession(apkPath: String): InstallLaunchResult = withContext(Dispatchers.IO) {
        val apkFile = File(apkPath)
        val validationError = validateApkForInstall(apkFile)
        if (validationError != null) {
            return@withContext InstallLaunchResult.Error(validationError)
        }
        return@withContext try {
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
                }
            }
            val sessionId = installer.createSession(params)
            val session = installer.openSession(sessionId)
            session.use { s ->
                s.openWrite("base.apk", 0, apkFile.length()).use { out ->
                    FileInputStream(apkFile).use { input ->
                        input.copyTo(out, bufferSize = 32 * 1024)
                    }
                    s.fsync(out)
                }
                val callbackIntent = Intent(ACTION_INSTALL_COMMIT).setPackage(context.packageName)
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val pendingIntent = PendingIntent.getBroadcast(context, sessionId, callbackIntent, flags)
                s.commit(pendingIntent.intentSender)
            }
            InstallLaunchResult.SessionStarted
        } catch (e: Exception) {
            InstallLaunchResult.Error("Gagal membuka installer sistem: ${e.message ?: "error sistem"}")
        }
    }

    fun buildViewApkIntent(apkFile: File): Intent {
        val contentUri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            clipData = ClipData.newRawUri("", contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(Intent.EXTRA_RETURN_RESULT, true)
        }
    }
}
