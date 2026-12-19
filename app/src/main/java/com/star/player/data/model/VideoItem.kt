package com.star.player.data.model

import org.json.JSONArray
import org.json.JSONObject

data class VideoItem(
    val uri: String,
    val title: String,
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val dateAddedSec: Long = 0L,
    /** اسم مجلد MediaStore المباشر، محفوظ للتوافق مع بيانات النسخ القديمة. */
    val folder: String = "",
    /** المسار النسبي الكامل للمجلد، مثل Movies/Series/Season 1. */
    val relativePath: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val rotationDegrees: Int = 0,
    /** نوع الملف من MediaStore أو مصدر الفتح، ويساعد المشغل يعرف الصيغة من غير امتداد. */
    val mimeType: String = ""
) {
    val folderPath: String
        get() = normalizeFolderPath(relativePath.ifBlank { folder })

    val displayFolder: String
        get() = folderPath.substringAfterLast('/', folderPath)

    /** الأبعاد بعد مراعاة دوران الفيديو المخزن في بياناته. */
    val displayWidth: Int
        get() = if (rotationDegrees == 90 || rotationDegrees == 270) height else width

    val displayHeight: Int
        get() = if (rotationDegrees == 90 || rotationDegrees == 270) width else height

    fun toJson(): JSONObject = JSONObject().apply {
        put("uri", uri)
        put("title", title)
        put("durationMs", durationMs)
        put("sizeBytes", sizeBytes)
        put("dateAddedSec", dateAddedSec)
        put("folder", folder)
        put("relativePath", relativePath)
        put("width", width)
        put("height", height)
        put("rotationDegrees", rotationDegrees)
        put("mimeType", mimeType)
    }

    companion object {
        fun fromJson(o: JSONObject): VideoItem = VideoItem(
            uri = o.optString("uri"),
            title = o.optString("title", "Video"),
            durationMs = o.optLong("durationMs"),
            sizeBytes = o.optLong("sizeBytes"),
            dateAddedSec = o.optLong("dateAddedSec"),
            folder = o.optString("folder"),
            relativePath = o.optString("relativePath"),
            width = o.optInt("width"),
            height = o.optInt("height"),
            rotationDegrees = o.optInt("rotationDegrees"),
            mimeType = o.optString("mimeType")
        )
    }
}

data class Playlist(
    val name: String,
    val items: MutableList<VideoItem> = mutableListOf()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name)
        put("items", JSONArray().apply { items.forEach { put(it.toJson()) } })
    }

    companion object {
        fun fromJson(o: JSONObject): Playlist {
            val arr = o.optJSONArray("items") ?: JSONArray()
            val list = mutableListOf<VideoItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val item = VideoItem.fromJson(obj)
                if (item.uri.isNotBlank()) list.add(item)
            }
            return Playlist(
                o.optString("name", "Playlist").ifBlank { "Playlist" },
                list.distinctBy { it.uri }.toMutableList()
            )
        }
    }
}

data class FolderEntry(
    val path: String,
    val name: String,
    val videoCount: Int,
    val newCount: Int
)

data class LibraryScanResult(
    val videos: List<VideoItem>,
    val success: Boolean
)

/** يوحّد شكل مسار المجلد مهما جاء من MediaStore أو من مسار ملف قديم. */
fun normalizeFolderPath(rawPath: String): String {
    var path = rawPath.replace('\\', '/').trim()
    val storageMarker = "/storage/emulated/0/"
    val storageIndex = path.indexOf(storageMarker)
    if (storageIndex >= 0) {
        path = path.substring(storageIndex + storageMarker.length)
    }
    return path
        .removePrefix("./")
        .trim('/')
        .split('/')
        .filter { it.isNotBlank() && it != "." && it != ".." }
        .joinToString("/")
}

fun folderSegments(path: String): List<String> =
    normalizeFolderPath(path).split('/').filter { it.isNotBlank() }

fun parentFolderPath(path: String): String =
    folderSegments(path).dropLast(1).joinToString("/")

fun isVideoInFolder(video: VideoItem, folderPath: String, recursive: Boolean = true): Boolean {
    val current = normalizeFolderPath(folderPath)
    val videoFolder = video.folderPath
    return if (recursive) {
        current.isBlank() || videoFolder == current || videoFolder.startsWith("$current/")
    } else {
        videoFolder == current
    }
}
