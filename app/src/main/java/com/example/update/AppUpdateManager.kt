package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

enum class UpdateChannel(val prefKey: String) {
    GITHUB_RELEASES("github"),
    CUSTOM_JSON("json");

    companion object {
        fun fromPref(value: String?): UpdateChannel =
            entries.firstOrNull { it.prefKey == value } ?: GITHUB_RELEASES
    }
}

data class UpdateSettings(
    val channel: UpdateChannel = UpdateChannel.GITHUB_RELEASES,
    val sourceValue: String = "",
    val autoCheckOnLaunch: Boolean = true,
    val lastCheckedEpochMs: Long = 0L,
)

data class AppReleaseInfo(
    val versionName: String,
    val versionCode: Int?,
    val releaseNotes: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val publishedAt: String,
) {
    val uniqueKey: String
        get() = "${versionName.trim()}_${versionCode ?: 0}"
}

sealed class UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersionName: String, val latestTag: String) : UpdateCheckResult()
    data class NotConfigured(val message: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Google Play Policy-compliant wireless over-the-air (OTA) update manager.
 *
 * Works seamlessly with `.github/workflows/auto-release-apk.yml`: every push to GitHub
 * automatically compiles a consistently signed APK with an incremented versionCode/versionName
 * and publishes a GitHub Release + version.json. When the user opens or resumes the app,
 * [AppUpdateManager] detects the new release and opens the official HTTPS APK link in the
 * device's browser via [Intent.ACTION_VIEW] — requiring zero high-risk install permissions
 * and zero PC/USB connection.
 */
object AppUpdateManager {

    private const val PREFS_NAME = "lich_ota_update_prefs"
    private const val KEY_CHANNEL = "update_channel"
    private const val KEY_SOURCE = "update_source"
    private const val KEY_AUTO_CHECK = "auto_check_on_launch"
    private const val KEY_LAST_CHECKED = "last_checked_ms"
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 8_000
    private const val DEFAULT_FOREGROUND_COOLDOWN_MS = 3 * 60 * 1_000L

    private val BUILD_MARKER_REGEX = Regex("""\[build:(\d+)]""", RegexOption.IGNORE_CASE)
    private val BUILD_TITLE_REGEX = Regex("""\bBuild\s+(\d+)\b""", RegexOption.IGNORE_CASE)

    fun loadSettings(context: Context): UpdateSettings {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedSource = prefs.getString(KEY_SOURCE, null)?.trim().orEmpty()
        val effectiveSource = savedSource.ifBlank { BuildConfig.DEFAULT_UPDATE_REPO.trim() }
        return UpdateSettings(
            channel = UpdateChannel.fromPref(prefs.getString(KEY_CHANNEL, UpdateChannel.GITHUB_RELEASES.prefKey)),
            sourceValue = effectiveSource,
            autoCheckOnLaunch = prefs.getBoolean(KEY_AUTO_CHECK, true),
            lastCheckedEpochMs = prefs.getLong(KEY_LAST_CHECKED, 0L),
        )
    }

    fun saveSettings(context: Context, settings: UpdateSettings) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cleanedSource = normalizeSourceForSaving(settings.channel, settings.sourceValue)
        prefs.edit()
            .putString(KEY_CHANNEL, settings.channel.prefKey)
            .putString(KEY_SOURCE, cleanedSource)
            .putBoolean(KEY_AUTO_CHECK, settings.autoCheckOnLaunch)
            .putLong(KEY_LAST_CHECKED, settings.lastCheckedEpochMs)
            .apply()
    }

    fun shouldAutoCheck(
        settings: UpdateSettings,
        forceInitial: Boolean,
        nowMs: Long = System.currentTimeMillis(),
        minIntervalMs: Long = DEFAULT_FOREGROUND_COOLDOWN_MS,
    ): Boolean {
        if (!settings.autoCheckOnLaunch || settings.sourceValue.isBlank()) return false
        if (forceInitial) return true
        return (nowMs - settings.lastCheckedEpochMs) >= minIntervalMs
    }

    fun markCheckedNow(context: Context): UpdateSettings {
        val updated = loadSettings(context).copy(lastCheckedEpochMs = System.currentTimeMillis())
        saveSettings(context, updated)
        return updated
    }

    /**
     * Checks the configured HTTPS update channel for a newer app version.
     */
    suspend fun checkForUpdates(
        context: Context,
        settings: UpdateSettings = loadSettings(context),
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val trimmedSource = settings.sourceValue.trim()
        if (trimmedSource.isEmpty()) {
            return@withContext UpdateCheckResult.NotConfigured(
                "Chưa cấu hình nguồn cập nhật. Dán đường dẫn kho GitHub (ví dụ: https://github.com/ten-ban/lich) để tự động nhận bản mới sau mỗi lần cập nhật.",
            )
        }

        try {
            val looksLikeJsonUrl = isSafeHttpsUrl(trimmedSource) &&
                trimmedSource.substringBefore('?').endsWith(".json", ignoreCase = true)
            val looksLikeGitHubRepo = !looksLikeJsonUrl && (
                trimmedSource.contains("github.com/", ignoreCase = true) ||
                    !trimmedSource.startsWith("http", ignoreCase = true)
                )

            val release = when {
                looksLikeJsonUrl -> fetchCustomJsonRelease(trimmedSource)
                settings.channel == UpdateChannel.GITHUB_RELEASES || looksLikeGitHubRepo ->
                    fetchLatestGitHubRelease(trimmedSource)
                else -> fetchCustomJsonRelease(trimmedSource)
            }
            markCheckedNow(context)

            val isNewer = isReleaseNewer(
                remoteVersionName = release.versionName,
                remoteVersionCode = release.versionCode,
                localVersionName = BuildConfig.VERSION_NAME,
                localVersionCode = BuildConfig.VERSION_CODE,
            )

            if (isNewer) {
                UpdateCheckResult.UpdateAvailable(release)
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersionName = BuildConfig.VERSION_NAME,
                    latestTag = release.versionName,
                )
            }
        } catch (e: IllegalArgumentException) {
            UpdateCheckResult.Error(e.message ?: "Địa chỉ nguồn cập nhật không hợp lệ.")
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                "Không thể kiểm tra cập nhật (${e.localizedMessage ?: "lỗi kết nối mạng"}). Vui lòng kiểm tra Wi-Fi/4G và thử lại.",
            )
        }
    }

    /**
     * Opens the official HTTPS release/APK link in the phone's browser so Android handles
     * wireless download and installation safely without PC or high-risk permissions.
     */
    fun openWirelessUpdate(context: Context, url: String): Boolean {
        val safeUrl = url.trim()
        if (!isSafeHttpsUrl(safeUrl)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun normalizeSourceForSaving(channel: UpdateChannel, raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        if (channel == UpdateChannel.GITHUB_RELEASES && !trimmed.substringBefore('?').endsWith(".json", ignoreCase = true)) {
            return runCatching { normalizeGitHubRepo(trimmed) }.getOrDefault(trimmed)
        }
        return trimmed
    }

    internal fun normalizeGitHubRepo(raw: String): String {
        var cleaned = raw.trim()
            .substringBefore('?')
            .substringBefore('#')
        cleaned = cleaned
            .removePrefix("https://www.github.com/")
            .removePrefix("http://www.github.com/")
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("www.github.com/")
            .removePrefix("github.com/")
            .trim('/')
        val parts = cleaned.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) {
            throw IllegalArgumentException(
                "Nhập đúng đường dẫn GitHub (ví dụ: https://github.com/ten-ban/lich hoặc ten-ban/lich).",
            )
        }
        val owner = parts[0]
        val repo = parts[1].removeSuffix(".git")
        val validRegex = Regex("^[A-Za-z0-9._-]+$")
        if (!validRegex.matches(owner) || !validRegex.matches(repo)) {
            throw IllegalArgumentException("Tên kho GitHub chứa ký tự không hợp lệ.")
        }
        return "$owner/$repo"
    }

    internal fun isSafeHttpsUrl(raw: String): Boolean {
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    }

    private fun fetchLatestGitHubRelease(rawRepo: String): AppReleaseInfo {
        val repoSlug = normalizeGitHubRepo(rawRepo)
        val latestEndpoint = "https://api.github.com/repos/$repoSlug/releases/latest"
        val releaseObj = try {
            JSONObject(httpGetText(latestEndpoint, acceptHeader = "application/vnd.github+json"))
        } catch (notFound: ReleaseNotFoundException) {
            // Fallback to /releases list in case the latest release was marked prerelease
            val listEndpoint = "https://api.github.com/repos/$repoSlug/releases?per_page=5"
            val listJson = runCatching {
                httpGetText(listEndpoint, acceptHeader = "application/vnd.github+json")
            }.getOrNull()
            val firstValid = listJson?.let { raw ->
                val arr = JSONArray(raw)
                (0 until arr.length())
                    .asSequence()
                    .mapNotNull { arr.optJSONObject(it) }
                    .firstOrNull { !it.optBoolean("draft", false) }
            }
            firstValid ?: throw IllegalArgumentException(
                "Kho $repoSlug chưa có bản phát hành APK nào (hoặc kho đang ở chế độ Riêng tư). Sau khi Push lên GitHub, đợi GitHub Actions chạy xong (~2–3 phút) bản Release mới sẽ tự xuất hiện.",
            )
        }

        val tagName = releaseObj.optString("tag_name").ifBlank { releaseObj.optString("name", "1.0.0") }
        val title = releaseObj.optString("name")
        val htmlUrl = releaseObj.optString("html_url")
        val rawBody = releaseObj.optString("body").trim()
        val parsedBuildCode = extractBuildCode(rawBody, title)
        val cleanNotes = BUILD_MARKER_REGEX.replace(rawBody, "").trim().ifBlank {
            "Phiên bản mới đã sẵn sàng để tải và cài đặt trực tiếp trên điện thoại."
        }
        val publishedAt = releaseObj.optString("published_at").take(10)

        var apkUrl: String? = null
        val assets = releaseObj.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val dl = asset.optString("browser_download_url")
                if (name.endsWith(".apk", ignoreCase = true) && isSafeHttpsUrl(dl)) {
                    apkUrl = dl
                    break
                }
            }
        }

        val finalUrl = apkUrl ?: htmlUrl
        if (!isSafeHttpsUrl(finalUrl)) {
            throw IllegalArgumentException("Bản phát hành chưa có liên kết HTTPS hợp lệ.")
        }

        return AppReleaseInfo(
            versionName = tagName.trimStart('v', 'V'),
            versionCode = parsedBuildCode,
            releaseNotes = cleanNotes,
            downloadUrl = finalUrl,
            releasePageUrl = if (isSafeHttpsUrl(htmlUrl)) htmlUrl else finalUrl,
            publishedAt = publishedAt,
        )
    }

    private fun fetchCustomJsonRelease(rawUrl: String): AppReleaseInfo {
        if (!isSafeHttpsUrl(rawUrl)) {
            throw IllegalArgumentException("Liên kết JSON phải bắt đầu bằng https:// để đảm bảo an toàn.")
        }
        val jsonStr = httpGetText(rawUrl, acceptHeader = "application/json")
        val obj = JSONObject(jsonStr)

        val versionName = obj.optString("versionName").trimStart('v', 'V').ifBlank {
            obj.optString("version", "1.0.0").trimStart('v', 'V')
        }
        val versionCode = if (obj.has("versionCode")) obj.optInt("versionCode", -1).takeIf { it > 0 } else null
        val downloadUrl = obj.optString("downloadUrl").ifBlank { obj.optString("url") }
        val rawNotes = obj.optString("releaseNotes").ifBlank {
            obj.optString("notes", "Bản cập nhật mới đã sẵn sàng để cài đặt trực tiếp trên điện thoại.")
        }
        val cleanNotes = BUILD_MARKER_REGEX.replace(rawNotes, "").trim()
        val publishedAt = obj.optString("publishedAt", "").take(10)

        if (!isSafeHttpsUrl(downloadUrl)) {
            throw IllegalArgumentException("Tệp JSON thiếu trường downloadUrl hợp lệ (https://...).")
        }

        return AppReleaseInfo(
            versionName = versionName,
            versionCode = versionCode,
            releaseNotes = cleanNotes,
            downloadUrl = downloadUrl,
            releasePageUrl = downloadUrl,
            publishedAt = publishedAt,
        )
    }

    private fun extractBuildCode(body: String, title: String): Int? {
        BUILD_MARKER_REGEX.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        BUILD_TITLE_REGEX.find(title)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        return null
    }

    private class ReleaseNotFoundException : Exception()

    private fun httpGetText(endpoint: String, acceptHeader: String): String {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", acceptHeader)
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "LichApp/${BuildConfig.VERSION_NAME} (Android)")
        }
        try {
            val code = conn.responseCode
            if (code == 404) {
                throw ReleaseNotFoundException()
            }
            if (code == 403) {
                throw IllegalArgumentException(
                    "GitHub tạm giới hạn lượt truy cập hoặc kho đang ở chế độ Riêng tư. Hãy đặt kho ở chế độ Công khai (Public) và thử lại sau ít phút.",
                )
            }
            if (code !in 200..299) {
                throw IllegalStateException("Máy chủ phản hồi mã lỗi HTTP $code.")
            }
            return BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    internal fun isReleaseNewer(
        remoteVersionName: String,
        remoteVersionCode: Int?,
        localVersionName: String,
        localVersionCode: Int,
    ): Boolean {
        if (remoteVersionCode != null && remoteVersionCode != localVersionCode) {
            return remoteVersionCode > localVersionCode
        }
        val remoteParts = parseSemanticParts(remoteVersionName)
        val localParts = parseSemanticParts(localVersionName)
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun parseSemanticParts(version: String): List<Int> {
        val cleaned = version.trim().trimStart('v', 'V').substringBefore('-').substringBefore('+')
        return cleaned.split('.').mapNotNull { seg -> seg.filter(Char::isDigit).toIntOrNull() }
    }
}
