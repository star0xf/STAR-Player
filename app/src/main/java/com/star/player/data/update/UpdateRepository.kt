package com.star.player.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.star.player.BuildConfig
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class AppUpdate(
    val versionCode: Long,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String = "",
    val sha256: String = "",
    val mandatory: Boolean = false
)

sealed interface UpdateCheckResult {
    data object Latest : UpdateCheckResult
    data class Available(val update: AppUpdate) : UpdateCheckResult
    data object NotConfigured : UpdateCheckResult
    data object Failed : UpdateCheckResult
}

enum class UpdateDownloadFailure {
    NETWORK,
    INVALID_APK,
    SHA_MISMATCH,
    VERSION_MISMATCH,
    SIGNATURE_MISMATCH,
    STORAGE,
    CANCELLED
}

class UpdateDownloadException(
    val failure: UpdateDownloadFailure,
    cause: Throwable? = null
) : Exception(failure.name, cause)

/**
 * تحديث التطبيق من بره متجر جوجل.
 *
 * التطبيق بيقرأ ملف update.json من رابط HTTPS متظبط وقت البناء، ولو لقى
 * versionCode أعلى يعرض التحديث. عند الموافقة ينزّل APK، يتحقق من الحزمة
 * والنسخة والتوقيع، وبعدين يسلّمه لمثبّت أندرويد. أندرويد نفسه لازم يوافق
 * والمستخدم لازم يأكد التثبيت؛ مفيش تثبيت صامت لتطبيق عادي.
 */
object UpdateRepository {
    private const val PREFS_NAME = "star_player_updates"
    private const val KEY_DISMISSED_VERSION = "dismissed_version_code"
    private const val MAX_MANIFEST_BYTES = 256 * 1024
    private const val MAX_APK_BYTES = 500L * 1024L * 1024L
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000

    val currentVersionCode: Long
        get() = BuildConfig.VERSION_CODE.toLong()

    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME

    val isConfigured: Boolean
        get() = isHttpsUrl(BuildConfig.UPDATE_MANIFEST_URL)

    fun dismissedVersionCode(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_DISMISSED_VERSION, 0L)

    fun dismissVersion(context: Context, versionCode: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_DISMISSED_VERSION, versionCode)
            .apply()
    }

    /** لازم تتنادى من IO dispatcher. */
    fun checkForUpdate(): UpdateCheckResult {
        val manifestUrl = BuildConfig.UPDATE_MANIFEST_URL.trim()
        if (!isHttpsUrl(manifestUrl)) return UpdateCheckResult.NotConfigured

        return try {
            val jsonText = downloadText(manifestUrl, MAX_MANIFEST_BYTES)
            val update = parseManifest(jsonText, manifestUrl)
                ?: return UpdateCheckResult.Failed
            if (isUpdateAvailable(currentVersionCode, update.versionCode)) {
                UpdateCheckResult.Available(update)
            } else {
                UpdateCheckResult.Latest
            }
        } catch (e: Exception) {
            UpdateCheckResult.Failed
        }
    }

    /**
     * تنزيل والتحقق من APK. لازم تتنادى من IO dispatcher.
     * onProgress تستقبل نسبة 0..100 أو null لو حجم الملف مش معروف.
     */
    fun downloadUpdate(
        context: Context,
        update: AppUpdate,
        isCancelled: () -> Boolean,
        onProgress: (Int?) -> Unit
    ): File {
        if (!isHttpsUrl(update.apkUrl)) {
            throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "STAR-Player-${update.versionCode}.apk")
        val partFile = File(updatesDir, "STAR-Player-${update.versionCode}.apk.part")
        partFile.delete()

        var connection: HttpURLConnection? = null
        try {
            connection = openHttpsConnection(update.apkUrl)
            val totalBytes = connection.contentLengthLong
            if (totalBytes > MAX_APK_BYTES) {
                throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)
            }
            // مساحة فاضية معروفة قبل ما نبدأ، بدل فشل غامض في نص التنزيل.
            if (totalBytes > 0 && updatesDir.usableSpace in 1 until totalBytes) {
                throw UpdateDownloadException(UpdateDownloadFailure.STORAGE)
            }

            var downloadedBytes = 0L
            var lastPercent = -1
            connection.inputStream.use { input ->
                FileOutputStream(partFile).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        if (isCancelled()) {
                            throw UpdateDownloadException(UpdateDownloadFailure.CANCELLED)
                        }
                        val count = input.read(buffer)
                        if (count < 0) break
                        downloadedBytes += count
                        if (downloadedBytes > MAX_APK_BYTES) {
                            throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)
                        }
                        output.write(buffer, 0, count)
                        val percent = if (totalBytes > 0) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            null
                        }
                        if (percent != lastPercent) {
                            lastPercent = percent ?: -2
                            onProgress(percent)
                        }
                    }
                }
            }

            if (downloadedBytes <= 0L) {
                throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)
            }
            if (totalBytes > 0 && downloadedBytes != totalBytes) {
                // اتصال اتقطع في النص: الملف ناقص ومش هنحاول نثبته.
                throw UpdateDownloadException(UpdateDownloadFailure.NETWORK)
            }
            if (update.sha256.isNotBlank()) {
                val actualSha256 = sha256(partFile)
                if (!actualSha256.equals(normalizeSha256(update.sha256), ignoreCase = true)) {
                    throw UpdateDownloadException(UpdateDownloadFailure.SHA_MISMATCH)
                }
            }
            verifyDownloadedApk(context, partFile, update)

            apkFile.delete()
            if (!partFile.renameTo(apkFile)) {
                partFile.copyTo(apkFile, overwrite = true)
                partFile.delete()
            }
            onProgress(100)
            return apkFile
        } catch (e: UpdateDownloadException) {
            partFile.delete()
            throw e
        } catch (e: java.io.IOException) {
            partFile.delete()
            // فشل كتابة محلي غير انقطاع الشبكة، والرسالة لازم تفرّق بينهم.
            val failure = if (e is java.io.FileNotFoundException ||
                e.message?.contains("space", ignoreCase = true) == true
            ) {
                UpdateDownloadFailure.STORAGE
            } else {
                UpdateDownloadFailure.NETWORK
            }
            throw UpdateDownloadException(failure, e)
        } catch (e: Exception) {
            partFile.delete()
            throw UpdateDownloadException(UpdateDownloadFailure.NETWORK, e)
        } finally {
            connection?.disconnect()
        }
    }

    fun canInstallUpdates(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    fun installPermissionSettingsIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )

    fun installerIntent(context: Context, apkFile: File): Intent {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun isUpdateAvailable(currentVersionCode: Long, candidateVersionCode: Long): Boolean =
        candidateVersionCode > currentVersionCode

    fun isHttpsUrl(value: String): Boolean =
        try {
            URL(value.trim()).protocol.equals("https", ignoreCase = true)
        } catch (e: Exception) {
            false
        }

    fun normalizeSha256(value: String): String =
        value.trim()
            .removePrefix("sha256:")
            .removePrefix("SHA256:")
            .replace(":", "")
            .replace(" ", "")
            .lowercase()

    private fun parseManifest(jsonText: String, manifestUrl: String): AppUpdate? {
        val json = JSONObject(jsonText)
        val versionCode = when {
            json.has("versionCode") -> json.optLong("versionCode", 0L)
            json.has("version_code") -> json.optLong("version_code", 0L)
            else -> 0L
        }
        val versionName = firstNonBlank(json, "versionName", "version_name", "version")
        val rawApkUrl = firstNonBlank(json, "apkUrl", "apk_url", "downloadUrl", "download_url", "url")
        if (versionCode <= 0L || versionName.isBlank() || rawApkUrl.isBlank()) return null

        val apkUrl = try {
            URL(URL(manifestUrl), rawApkUrl).toString()
        } catch (e: Exception) {
            return null
        }
        if (!isHttpsUrl(apkUrl)) return null

        return AppUpdate(
            versionCode = versionCode,
            versionName = versionName,
            apkUrl = apkUrl,
            releaseNotes = firstNonBlank(json, "releaseNotes", "release_notes", "notes"),
            sha256 = normalizeSha256(firstNonBlank(json, "sha256", "sha_256")),
            mandatory = json.optBoolean("mandatory", false)
        )
    }

    private fun firstNonBlank(json: JSONObject, vararg keys: String): String {
        for (key in keys) {
            val value = json.optString(key, "").trim()
            if (value.isNotBlank()) return value
        }
        return ""
    }

    private fun downloadText(url: String, maxBytes: Int): String {
        var connection: HttpURLConnection? = null
        try {
            connection = openHttpsConnection(url)
            connection.inputStream.use { input ->
                val bytes = input.readBytesUpTo(maxBytes + 1)
                if (bytes.size > maxBytes) error("Update manifest is too large")
                return bytes.toString(Charsets.UTF_8)
            }
        } finally {
            connection?.disconnect()
        }
    }

    private fun java.io.InputStream.readBytesUpTo(limit: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0
        while (total < limit) {
            val count = read(buffer, 0, minOf(buffer.size, limit - total))
            if (count < 0) break
            output.write(buffer, 0, count)
            total += count
        }
        return output.toByteArray()
    }

    private fun openHttpsConnection(url: String): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "STAR-Player/${BuildConfig.VERSION_NAME}")
        connection.setRequestProperty("Accept", "application/json, application/vnd.android.package-archive, */*")
        connection.connect()

        // ما نقبلش تحويل من HTTPS إلى HTTP أثناء التنزيل.
        if (!connection.url.protocol.equals("https", ignoreCase = true)) {
            connection.disconnect()
            error("Update download redirected to a non-HTTPS URL")
        }
        if (connection.responseCode !in 200..299) {
            val code = connection.responseCode
            connection.disconnect()
            error("Update server returned HTTP $code")
        }
        return connection
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun verifyDownloadedApk(context: Context, apkFile: File, update: AppUpdate) {
        val packageManager = context.packageManager
        val archiveInfo = packageInfoForArchive(packageManager, apkFile.absolutePath)
            ?: throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)
        val installedInfo = packageInfoForInstalled(packageManager, context.packageName)
            ?: throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)

        if (archiveInfo.packageName != context.packageName) {
            throw UpdateDownloadException(UpdateDownloadFailure.INVALID_APK)
        }
        if (packageVersionCode(archiveInfo) != update.versionCode ||
            packageVersionCode(archiveInfo) <= currentVersionCode
        ) {
            // أشهر سبب: بيانات التحديث اتنشرت قبل ما ملف النسخة الجديدة
            // يبقى هو اللي الرابط بيشاور عليه فعلاً.
            throw UpdateDownloadException(UpdateDownloadFailure.VERSION_MISMATCH)
        }

        val archiveSignatures = signatureDigests(archiveInfo)
        val installedSignatures = signatureDigests(installedInfo)
        if (archiveSignatures.isEmpty() ||
            installedSignatures.isEmpty() ||
            archiveSignatures.intersect(installedSignatures).isEmpty()
        ) {
            // أندرويد هيرفض التحديث لو التوقيع مختلف، فنوقفه قبل التثبيت برسالة واضحة.
            throw UpdateDownloadException(UpdateDownloadFailure.SIGNATURE_MISMATCH)
        }
    }

    private fun packageInfoForArchive(packageManager: PackageManager, path: String): PackageInfo? =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageArchiveInfo(
                    path,
                    PackageManager.PackageInfoFlags.of(signingFlags().toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageArchiveInfo(path, signingFlags())
            }
        } catch (e: Exception) {
            null
        }

    private fun packageInfoForInstalled(packageManager: PackageManager, packageName: String): PackageInfo? =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(signingFlags().toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, signingFlags())
            }
        } catch (e: Exception) {
            null
        }

    private fun signingFlags(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

    private fun packageVersionCode(info: PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }

    private fun signatureDigests(info: PackageInfo): Set<String> {
        val signatures: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            @Suppress("DEPRECATION")
            info.signatures ?: emptyArray()
        }
        return signatures.mapTo(mutableSetOf()) { signature ->
            MessageDigest.getInstance("SHA-256")
                .digest(signature.toByteArray())
                .joinToString("") { byte -> "%02x".format(byte) }
        }
    }
}
