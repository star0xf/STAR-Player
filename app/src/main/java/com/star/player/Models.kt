package com.star.player

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.LruCache
import android.util.Size
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class VideoItem(
    val uri: String,
    val title: String,
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val dateAddedSec: Long = 0L,
    val folder: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("uri", uri)
        put("title", title)
        put("durationMs", durationMs)
        put("sizeBytes", sizeBytes)
        put("dateAddedSec", dateAddedSec)
        put("folder", folder)
    }

    companion object {
        fun fromJson(o: JSONObject): VideoItem = VideoItem(
            uri = o.optString("uri"),
            title = o.optString("title", "فيديو"),
            durationMs = o.optLong("durationMs"),
            sizeBytes = o.optLong("sizeBytes"),
            dateAddedSec = o.optLong("dateAddedSec"),
            folder = o.optString("folder")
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
            for (i in 0 until arr.length()) list.add(VideoItem.fromJson(arr.getJSONObject(i)))
            return Playlist(o.optString("name", "قائمة"), list)
        }
    }
}

/** حفظ محلي بسيط: مكان الوقوف، السجل، المفضلة، القوائم، الإعدادات. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("star_player", Context.MODE_PRIVATE)

    // --- مكان الوقوف ---
    fun resumePosition(uri: String): Long = prefs.getLong("resume_$uri", 0L)

    fun saveResume(uri: String, positionMs: Long, durationMs: Long) {
        val e = prefs.edit()
        if (durationMs > 0 && positionMs > durationMs - 10_000) {
            e.remove("resume_$uri") // خلص تقريباً، نبدأ من الأول المرة الجاية
        } else if (positionMs > 5_000) {
            e.putLong("resume_$uri", positionMs)
        }
        e.apply()
    }

    fun clearResume(uri: String) = prefs.edit().remove("resume_$uri").apply()

    // --- السجل ---
    fun history(): List<VideoItem> = readVideoList("history")

    fun addHistory(item: VideoItem) {
        val list = history().filter { it.uri != item.uri }.toMutableList()
        list.add(0, item)
        writeVideoList("history", list.take(50))
    }

    fun clearHistory() = prefs.edit().remove("history").apply()

    // --- المفضلة ---
    fun favorites(): List<VideoItem> = readVideoList("favorites")

    fun isFavorite(uri: String): Boolean = favorites().any { it.uri == uri }

    fun toggleFavorite(item: VideoItem): Boolean {
        val list = favorites().toMutableList()
        val exists = list.any { it.uri == item.uri }
        if (exists) list.removeAll { it.uri == item.uri } else list.add(0, item)
        writeVideoList("favorites", list)
        return !exists
    }

    // --- قوائم التشغيل ---
    fun playlists(): MutableList<Playlist> {
        val raw = prefs.getString("playlists", null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { Playlist.fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun savePlaylists(playlists: List<Playlist>) {
        val arr = JSONArray()
        playlists.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("playlists", arr.toString()).apply()
    }

    // --- إعدادات ---
    var speed: Float
        get() = prefs.getFloat("speed", 1f)
        set(v) = prefs.edit().putFloat("speed", v).apply()

    var aspectMode: Int
        get() = prefs.getInt("aspect", 0)
        set(v) = prefs.edit().putInt("aspect", v).apply()

    private fun readVideoList(key: String): List<VideoItem> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { VideoItem.fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeVideoList(key: String, list: List<VideoItem>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(key, arr.toString()).apply()
    }
}

/** قراءة فيديوهات الجهاز من MediaStore. */
object Library {
    fun queryVideos(context: Context): List<VideoItem> {
        val result = mutableListOf<VideoItem>()
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = mutableListOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        )
        if (Build.VERSION.SDK_INT >= 29) projection.add(MediaStore.Video.Media.RELATIVE_PATH)
        try {
            context.contentResolver.query(
                collection, projection.toTypedArray(), null, null,
                MediaStore.Video.Media.DATE_ADDED + " DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id)
                    result.add(
                        VideoItem(
                            uri = uri.toString(),
                            title = cursor.getString(nameCol) ?: "فيديو",
                            durationMs = cursor.getLong(durCol),
                            sizeBytes = cursor.getLong(sizeCol),
                            dateAddedSec = cursor.getLong(dateCol),
                            folder = cursor.getString(bucketCol) ?: ""
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // صلاحية مرفوضة أو خطأ قراءة: نرجع قائمة فاضية والواجهة هتوضح
        }
        return result
    }

    fun displayName(context: Context, uri: Uri): String {
        var name: String? = null
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) name = c.getString(0) }
        } catch (e: Exception) { /* ignore */ }
        if (name.isNullOrBlank()) {
            name = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null } ?: "فيديو"
        }
        return name!!
    }

    fun sizeOf(context: Context, uri: Uri): Long {
        var size = 0L
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { c -> if (c.moveToFirst() && !c.isNull(0)) size = c.getLong(0) }
        } catch (e: Exception) { /* ignore */ }
        return size
    }
}

object Thumbnails {
    private val cache = LruCache<String, Bitmap>(120)

    fun load(resolver: ContentResolver, uriString: String): Bitmap? {
        cache.get(uriString)?.let { return it }
        val uri = Uri.parse(uriString)
        val bmp: Bitmap? = try {
            if (Build.VERSION.SDK_INT >= 29) {
                resolver.loadThumbnail(uri, Size(384, 216), null)
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Video.Thumbnails.getThumbnail(
                    resolver,
                    ContentUris.parseId(uri),
                    MediaStore.Video.Thumbnails.MINI_KIND,
                    null
                )
            }
        } catch (e: Exception) {
            null
        }
        if (bmp != null) cache.put(uriString, bmp)
        return bmp
    }
}

fun formatDuration(ms: Long): String {
    if (ms <= 0) return "--:--"
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return ""
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024) String.format(Locale.US, "%.1f GB", mb / 1024)
    else String.format(Locale.US, "%.0f MB", mb)
}
