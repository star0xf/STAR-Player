package com.star.player.data.library

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.LruCache
import android.util.Size
import com.star.player.data.model.LibraryScanResult
import com.star.player.data.model.VideoItem
import com.star.player.data.model.normalizeFolderPath
import java.io.File

/**
 * قراءة فيديوهات الجهاز من MediaStore.
 * الاستعلام خفيف: أعمدة لازمة فقط، ومن غير استخراج Metadata لكل ملف على حدة.
 */
object LibraryRepository {

    fun queryVideos(context: Context): LibraryScanResult {
        val result = mutableListOf<VideoItem>()
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = mutableListOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.ORIENTATION,
            MediaStore.Video.Media.MIME_TYPE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projection.add(MediaStore.Video.Media.RELATIVE_PATH)
        } else {
            @Suppress("DEPRECATION")
            projection.add(MediaStore.Video.Media.DATA)
        }

        return try {
            context.contentResolver.query(
                collection,
                projection.toTypedArray(),
                null,
                null,
                MediaStore.Video.Media.DATE_ADDED + " DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durationCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                val dateCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                val bucketCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                val orientationCol = cursor.getColumnIndex(MediaStore.Video.Media.ORIENTATION)
                val mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE)
                val relativePathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Video.Media.RELATIVE_PATH)
                } else {
                    -1
                }
                @Suppress("DEPRECATION")
                val dataCol = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Video.Media.DATA)
                } else {
                    -1
                }

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id)
                    val bucket = cursor.stringOrNull(bucketCol).orEmpty()
                    val relativePath = when {
                        relativePathCol >= 0 -> normalizeFolderPath(
                            cursor.stringOrNull(relativePathCol).orEmpty()
                        )
                        dataCol >= 0 -> normalizeFolderPath(
                            cursor.stringOrNull(dataCol)
                                ?.let { File(it).parent }
                                .orEmpty()
                        )
                        else -> normalizeFolderPath(bucket)
                    }

                    result.add(
                        VideoItem(
                            uri = uri.toString(),
                            title = cursor.stringOrNull(nameCol) ?: "Video",
                            durationMs = cursor.longOrZero(durationCol),
                            sizeBytes = cursor.longOrZero(sizeCol),
                            dateAddedSec = cursor.longOrZero(dateCol),
                            folder = bucket,
                            relativePath = relativePath,
                            width = cursor.intOrZero(widthCol),
                            height = cursor.intOrZero(heightCol),
                            rotationDegrees = cursor.intOrZero(orientationCol),
                            mimeType = cursor.stringOrNull(mimeCol).orEmpty()
                        )
                    )
                }
            } ?: return LibraryScanResult(emptyList(), success = false)

            LibraryScanResult(result, success = true)
        } catch (e: Exception) {
            // صلاحية مرفوضة أو خطأ قراءة: لا نعتبر ده مكتبة فاضية،
            // عشان خط أساس الفيديوهات الجديدة ما يتبنيش على فحص فاشل.
            LibraryScanResult(emptyList(), success = false)
        }
    }

    /**
     * قراءة أبعاد العرض الحقيقية من بيانات الفيديو نفسه.
     * MediaStore أحياناً يرجع صفر أو أبعاد من غير دوران، فدي القراءة الاحتياطية
     * اللي المشغل يستخدمها قبل ما يقرر Portrait أو Landscape.
     */
    fun videoDimensions(context: Context, uriString: String): Pair<Int, Int>? {
        val retriever = MediaMetadataRetriever()
        return try {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "http" || uri.scheme == "https") {
                retriever.setDataSource(uriString, emptyMap())
            } else {
                retriever.setDataSource(context, uri)
            }
            val width = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
            )?.toIntOrNull() ?: 0
            val height = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
            )?.toIntOrNull() ?: 0
            val rotation = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION
            )?.toIntOrNull() ?: 0
            if (width <= 0 || height <= 0) {
                null
            } else if (rotation == 90 || rotation == 270) {
                height to width
            } else {
                width to height
            }
        } catch (e: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                // تجاهل خطأ التحرير؛ قراءة الأبعاد نفسها انتهت.
            }
        }
    }

    fun displayName(context: Context, uri: Uri): String {
        var name: String? = null
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) name = cursor.getString(0)
            }
        } catch (e: Exception) {
            // هنستخدم آخر جزء من الرابط كاسم احتياطي.
        }
        return name?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "Video"
    }

    fun sizeOf(context: Context, uri: Uri): Long {
        var size = 0L
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) size = cursor.getLong(0)
            }
        } catch (e: Exception) {
            // الحجم معلومة عرض فقط، غيابه لا يمنع التشغيل.
        }
        return size
    }

    private fun android.database.Cursor.stringOrNull(column: Int): String? =
        if (column >= 0 && !isNull(column)) getString(column) else null

    private fun android.database.Cursor.longOrZero(column: Int): Long =
        if (column >= 0 && !isNull(column)) getLong(column) else 0L

    private fun android.database.Cursor.intOrZero(column: Int): Int =
        if (column >= 0 && !isNull(column)) getInt(column) else 0
}

/** كاش صور مصغرة محدود بالحجم الفعلي في الذاكرة، مش بعدد الصور بس. */
object Thumbnails {
    private const val THUMB_WIDTH = 320
    private const val THUMB_HEIGHT = 180

    private val cache = object : LruCache<String, Bitmap>(cacheSizeBytes()) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private fun cacheSizeBytes(): Int {
        val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        return (maxMemoryKb / 8).coerceAtLeast(4 * 1024) * 1024
    }

    // فشل الصورة المصغرة بيتخزن مؤقتاً، وإلا كل ظهور للصف يعيد المحاولة
    // وينافس فتح الفيديو على التخزين والمعالج.
    private val failedAtMs = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val inFlight = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private const val FAILURE_CACHE_MS = 60_000L

    fun load(resolver: ContentResolver, uriString: String): Bitmap? {
        cache.get(uriString)?.let { return it }
        if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
            return null
        }
        val failedAt = failedAtMs[uriString]
        if (failedAt != null &&
            System.currentTimeMillis() - failedAt < FAILURE_CACHE_MS
        ) {
            return null
        }
        // نفس الصورة ما تتحمّلش مرتين بالتوازي من صفين أو تبويبين.
        if (!inFlight.add(uriString)) return null
        try {
            return loadUncached(resolver, uriString)
        } finally {
            inFlight.remove(uriString)
        }
    }

    private fun loadUncached(resolver: ContentResolver, uriString: String): Bitmap? {
        cache.get(uriString)?.let { return it }
        val uri = Uri.parse(uriString)
        val bitmap: Bitmap? = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                resolver.loadThumbnail(uri, Size(THUMB_WIDTH, THUMB_HEIGHT), null)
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
        if (bitmap != null) {
            cache.put(uriString, bitmap)
            failedAtMs.remove(uriString)
        } else {
            failedAtMs[uriString] = System.currentTimeMillis()
        }
        return bitmap
    }
}
