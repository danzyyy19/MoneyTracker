package com.danzyyy.moneytracker.domain

data class AppReleaseInfo(
    val tagName: String,
    val title: String,
    val changelog: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long
)

object AppUpdateParser {

    fun parseReleaseJson(jsonText: String): AppReleaseInfo? {
        val root = runCatching { BackupSerializer.parseJsonObject(jsonText) }.getOrNull() ?: return null
        val tagName = (root["tag_name"] as? String)?.trim().orEmpty()
        if (tagName.isEmpty()) return null

        val title = (root["name"] as? String)?.trim()?.ifEmpty { tagName } ?: tagName
        val body = (root["body"] as? String)?.trim().orEmpty()
        val htmlUrl = (root["html_url"] as? String)?.trim().orEmpty()

        val assets = (root["assets"] as? List<*>)?.mapNotNull { it as? Map<*, *> } ?: emptyList()
        val apkAsset = assets.firstOrNull { asset ->
            val name = (asset["name"] as? String).orEmpty()
            name.endsWith(".apk", ignoreCase = true)
        }

        val apkUrl = (apkAsset?.get("browser_download_url") as? String)?.trim()?.takeIf { it.isNotEmpty() }
        val apkName = (apkAsset?.get("name") as? String)?.trim()
        val apkSize = (apkAsset?.get("size") as? Number)?.toLong() ?: 0L

        return AppReleaseInfo(
            tagName = tagName,
            title = title,
            changelog = body,
            htmlUrl = htmlUrl,
            apkDownloadUrl = apkUrl,
            apkFileName = apkName,
            apkSizeBytes = apkSize
        )
    }

    private val expandedAssetsApkRegex = Regex(
        """href=["']([^"']*/releases/download/[^"']+\.apk)["']""",
        RegexOption.IGNORE_CASE
    )

    fun extractTagFromReleaseUrl(urlOrPath: String?): String? {
        if (urlOrPath.isNullOrBlank()) return null
        val marker = "/releases/tag/"
        val idx = urlOrPath.indexOf(marker, ignoreCase = true)
        if (idx < 0) return null
        val tail = urlOrPath.substring(idx + marker.length)
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore('/')
            .trim()
        return tail.takeIf { it.isNotEmpty() }
    }

    fun extractApkAssetFromExpandedAssetsHtml(
        html: String,
        baseHost: String = "https://github.com"
    ): Pair<String, String>? {
        val match = expandedAssetsApkRegex.find(html) ?: return null
        val rawHref = match.groupValues.getOrNull(1)?.trim().orEmpty()
        if (rawHref.isEmpty()) return null
        val fullUrl = when {
            rawHref.startsWith("https://", ignoreCase = true) ||
                rawHref.startsWith("http://", ignoreCase = true) -> rawHref
            rawHref.startsWith("/") -> baseHost.trimEnd('/') + rawHref
            else -> baseHost.trimEnd('/') + "/" + rawHref
        }
        val fileName = fullUrl.substringAfterLast('/').substringBefore('?').ifBlank { "MoneyTracker.apk" }
        return fullUrl to fileName
    }

    fun isNewerVersion(remoteTagOrVersion: String, currentVersion: String): Boolean {
        val remote = normalizeParts(remoteTagOrVersion)
        val current = normalizeParts(currentVersion)
        if (remote.isEmpty() || current.isEmpty()) return false
        val maxLen = maxOf(remote.size, current.size)
        for (i in 0 until maxLen) {
            val r = remote.getOrElse(i) { 0 }
            val c = current.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun normalizeParts(raw: String): List<Int> {
        val clean = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        if (clean.isEmpty()) return emptyList()
        return clean.split('.').mapNotNull { it.trim().toIntOrNull() }
    }
}
