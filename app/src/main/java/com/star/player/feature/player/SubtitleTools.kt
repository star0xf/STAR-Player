package com.star.player.feature.player

import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.SubtitleView
import com.star.player.data.model.VideoItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** جملة ترجمة واحدة بعد قراءة ملف الترجمة الخارجي، بأوقاتها بالمللي ثانية. */
data class ParsedCue(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

/**
 * يقرأ ملف ترجمة خارجي (SRT / VTT / ASS / SSA) ويرجع جمله مرتبة بالوقت،
 * عشان المشغل يقدر يعرضها بنفسه ويطبق تأخير المزامنة عليها.
 * لو القراءة فشلت أو الملف مش معروف، بيرجع قائمة فاضية والمشغل
 * بيكمل بالطريقة العادية بتاعة MediaItem.
 */
private const val MAX_SUBTITLE_BYTES = 8 * 1024 * 1024

fun parseSubtitleFile(context: Context, uri: Uri): List<ParsedCue> {
    val bytes = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                total += count
                if (total > MAX_SUBTITLE_BYTES) return@use null
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
    }.getOrNull() ?: return emptyList()
    val utf8 = bytes.toString(Charsets.UTF_8)
    // ملفات SRT عربية كتير بترميز Windows-1256؛ لو UTF-8 طلّع علامات
    // استبدال كتير، جرّب الترميز التاني بدل عرض حروف مشوهة.
    val raw = if (utf8.count { it == '\uFFFD' } > 8) {
        runCatching { bytes.toString(java.nio.charset.Charset.forName("windows-1256")) }
            .getOrDefault(utf8)
    } else {
        utf8
    }
    // علامة BOM في أول الملف بتخرب أول سطر، نشيلها.
    val text = raw.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n')
    val cues = when {
        text.contains("[Events]") || text.lineSequence().any {
            it.startsWith("Dialogue:", ignoreCase = true)
        } -> parseAss(text)
        else -> parseSrtOrVtt(text)
    }
    return cues.filter { it.text.isNotBlank() && it.endMs > it.startMs }
        .sortedBy { it.startMs }
}

/**
 * نص الجمل النشطة عند وقت معين. الجمل مرتبة بوقت البداية، فبحث ثنائي
 * بدل فلترة ملف الترجمة كله عشرين مرة في الثانية أثناء التشغيل.
 */
fun activeCueText(cues: List<ParsedCue>, effectiveMs: Long): String {
    if (cues.isEmpty() || effectiveMs < 0) return ""
    var low = 0
    var high = cues.lastIndex
    var candidate = -1
    while (low <= high) {
        val mid = (low + high) ushr 1
        if (cues[mid].startMs <= effectiveMs) {
            candidate = mid
            low = mid + 1
        } else {
            high = mid - 1
        }
    }
    if (candidate < 0) return ""
    // جمل متداخلة نادرة؛ نرجع لورا بس طول ما الجملة اللي قبلها لسه شغالة.
    var first = candidate
    while (first > 0 && cues[first - 1].endMs > effectiveMs &&
        candidate - first < 8
    ) {
        first--
    }
    val active = ArrayList<String>(2)
    for (index in first..candidate) {
        val cue = cues[index]
        if (effectiveMs >= cue.startMs && effectiveMs < cue.endMs) {
            active.add(cue.text)
        }
    }
    return active.joinToString("\n")
}

/** SRT وVTT شبه بعض: سطر توقيت فيه --> وبعده سطور النص لحد سطر فاضي. */
fun parseSrtOrVtt(text: String): List<ParsedCue> {
    val cues = mutableListOf<ParsedCue>()
    val blocks = text.split(Regex("\n\\s*\n"))
    for (block in blocks) {
        val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val timingIndex = lines.indexOfFirst { it.contains("-->") }
        if (timingIndex < 0) continue
        val parts = lines[timingIndex].split("-->")
        if (parts.size != 2) continue
        val start = parseSubtitleTime(parts[0]) ?: continue
        // في VTT ممكن ييجي إعدادات بعد وقت النهاية، ناخد أول كلمة بس.
        val end = parseSubtitleTime(parts[1].trim().split(Regex("\\s+")).first()) ?: continue
        val body = lines.drop(timingIndex + 1)
            .joinToString("\n")
            .replace(Regex("<[^>]+>"), "") // وسوم VTT/HTML زي <b> و<c>
            .trim()
        if (body.isNotEmpty()) cues.add(ParsedCue(start, end, body))
    }
    return cues
}

/** ASS/SSA: سطور Dialogue وأعمدتها معروفة من سطر Format اللي قبلها. */
fun parseAss(text: String): List<ParsedCue> {
    var startIdx = 1
    var endIdx = 2
    var textIdx = 9
    val cues = mutableListOf<ParsedCue>()
    for (line in text.lineSequence()) {
        val trimmed = line.trim()
        when {
            trimmed.startsWith("Format:", ignoreCase = true) -> {
                val fields = trimmed.substringAfter(':').split(',')
                    .map { it.trim().lowercase() }
                fields.indexOf("start").takeIf { it >= 0 }?.let { startIdx = it }
                fields.indexOf("end").takeIf { it >= 0 }?.let { endIdx = it }
                fields.indexOf("text").takeIf { it >= 0 }?.let { textIdx = it }
            }
            trimmed.startsWith("Dialogue:", ignoreCase = true) -> {
                // النص نفسه ممكن يكون فيه فواصل، فبنقسم بعدد الأعمدة بس.
                val fields = trimmed.substringAfter(':')
                    .split(',', limit = textIdx + 1)
                if (fields.size <= maxOf(startIdx, endIdx, textIdx)) continue
                val start = parseSubtitleTime(fields[startIdx]) ?: continue
                val end = parseSubtitleTime(fields[endIdx]) ?: continue
                val body = fields[textIdx]
                    .replace(Regex("\\{[^}]*\\}"), "") // أكواد التنسيق {...}
                    .replace("\\N", "\n")
                    .replace("\\n", "\n")
                    .replace("\\h", " ")
                    .trim()
                if (body.isNotEmpty()) cues.add(ParsedCue(start, end, body))
            }
        }
    }
    return cues
}

/** يقبل 00:01:02,500 و00:01:02.500 و1:02:03.45 و02:03.500 ويرجع مللي ثانية. */
private fun parseSubtitleTime(value: String): Long? {
    val cleaned = value.trim().replace(',', '.')
    val parts = cleaned.split(':')
    if (parts.size !in 2..3) return null
    val secondsPart = parts.last().split('.')
    val seconds = secondsPart[0].toLongOrNull() ?: return null
    val fraction = if (secondsPart.size > 1) {
        // الكسر ممكن يكون خانة أو اتنين أو تلاتة: 5 = 500ms، 45 = 450ms.
        (secondsPart[1] + "000").take(3).toLongOrNull() ?: return null
    } else {
        0L
    }
    val minutes = parts[parts.size - 2].toLongOrNull() ?: return null
    val hours = if (parts.size == 3) parts[0].toLongOrNull() ?: return null else 0L
    return ((hours * 60 + minutes) * 60 + seconds) * 1000 + fraction
}

/**
 * يطبق شكل الترجمة اللي المستخدم اختاره: لون النص وخلفيته وحجمه.
 * بنلغي ستايل الملف نفسه عشان اختيار المستخدم هو اللي يمشي دايماً.
 */
fun applySubtitleStyle(
    view: SubtitleView,
    colorIndex: Int,
    backgroundIndex: Int,
    textScale: Float
) {
    val foreground = when (colorIndex) {
        1 -> android.graphics.Color.YELLOW
        2 -> android.graphics.Color.CYAN
        3 -> android.graphics.Color.GREEN
        else -> android.graphics.Color.WHITE
    }
    val background = when (backgroundIndex) {
        1 -> 0x80000000.toInt()
        2 -> android.graphics.Color.BLACK
        else -> android.graphics.Color.TRANSPARENT
    }
    view.setStyle(
        CaptionStyleCompat(
            foreground,
            background,
            android.graphics.Color.TRANSPARENT,
            CaptionStyleCompat.EDGE_TYPE_OUTLINE,
            android.graphics.Color.BLACK,
            null
        )
    )
    view.setApplyEmbeddedStyles(false)
    view.setApplyEmbeddedFontSizes(false)
    // 0.0533 هي النسبة الافتراضية في Media3، وبنضربها في اختيار المستخدم.
    view.setFractionalTextSize(0.0533f * textScale)
}

/**
 * يفتح الفيديو في مشغل تاني على الجهاز (زي VLC) لو صيغته مش مدعومة عندنا.
 * بنستبعد تطبيقنا من قائمة الاختيار عشان المستخدم ما يرجعش لنفس المشكلة.
 * بيرجع false لو مفيش أي مشغل تاني يقدر يفتح الملف.
 */
fun openInOtherPlayer(context: Context, item: VideoItem, chooserTitle: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.parse(item.uri), item.mimeType.ifBlank { "video/*" })
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        putExtra(
            Intent.EXTRA_EXCLUDE_COMPONENTS,
            arrayOf(ComponentName(context.packageName, "com.star.player.MainActivity"))
        )
    }
    return try {
        context.startActivity(chooser)
        true
    } catch (e: Exception) {
        false
    }
}

/**
 * يحفظ لقطة من الفيديو كصورة PNG في المعرض (Pictures/STAR Player).
 * على أندرويد 10+ بنستخدم MediaStore من غير صلاحيات، وقبل كده
 * بنحفظ في مجلد التطبيق الخارجي.
 */
fun saveScreenshot(context: Context, bitmap: Bitmap): Boolean {
    val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
    val fileName = "STAR-Player-$timestamp.png"
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/STAR Player")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: return false
            val written = context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: false
            if (!written) {
                context.contentResolver.delete(uri, null, null)
                return false
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            true
        } else {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "STAR Player"
            )
            if (!dir.exists()) dir.mkdirs()
            FileOutputStream(File(dir, fileName)).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
    }.getOrDefault(false)
}

/**
 * مصدر صور المعاينة أثناء السحب على شريط التقدم.
 * MediaMetadataRetriever مش آمن للاستخدام من كذا خيط، فكل العمليات
 * هنا متزامنة على نفس الكائن، وبنعيد تهيئته بس لما الفيديو يتغير.
 */
class PreviewFrameSource {
    private var retriever = MediaMetadataRetriever()
    private var configuredUri: String? = null

    // صور جاهزة بمفتاح الفيديو والثانية، عشان الرجوع لنفس المكان أثناء
    // السحب يظهر فوراً من غير قراءة الملف من أول وجديد.
    private val frameCache = object : LinkedHashMap<String, Bitmap>(32, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<String, Bitmap>?
        ): Boolean = size > 32
    }

    @Synchronized
    private fun configure(context: Context, uri: String): Boolean {
        if (configuredUri == uri) return true
        configuredUri = null
        runCatching { retriever.release() }
        retriever = MediaMetadataRetriever()
        return try {
            if (uri.startsWith("http://") || uri.startsWith("https://")) {
                retriever.setDataSource(uri, HashMap())
            } else {
                retriever.setDataSource(context, Uri.parse(uri))
            }
            configuredUri = uri
            true
        } catch (e: Exception) {
            configuredUri = null
            runCatching { retriever.release() }
            retriever = MediaMetadataRetriever()
            false
        }
    }

    /** يفتح الملف ويجهز الـ retriever بدري، من غير ما يقرأ أي صورة. */
    @Synchronized
    fun warmUp(context: Context, uri: String) {
        configure(context, uri)
    }

    @Synchronized
    fun frameAt(context: Context, uri: String, positionMs: Long): Bitmap? {
        val safePositionMs = positionMs.coerceAtLeast(0L)
        val cacheKey = uri + "|" + (safePositionMs / 1000L)
        frameCache[cacheKey]?.let { return it }
        return try {
            if (!configure(context, uri)) return null
            val frameTimeUs = safePositionMs * 1000
            // من أندرويد 8.1 نقدر نطلب الصورة مصغرة جاهزة، وده أسرع
            // وأخف من قراءة فريم كامل وبعدين تصغيره عندنا.
            val frame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    frameTimeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    320,
                    180
                )
            } else {
                retriever.getFrameAtTime(
                    frameTimeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
            } ?: return null
            val result = if (frame.width > 320) {
                val scaledHeight = (frame.height * 320f / frame.width).toInt()
                    .coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(frame, 320, scaledHeight, true)
                if (scaled !== frame) frame.recycle()
                scaled
            } else {
                frame
            }
            frameCache[cacheKey] = result
            result
        } catch (e: Exception) {
            configuredUri = null
            runCatching { retriever.release() }
            retriever = MediaMetadataRetriever()
            null
        }
    }

    @Synchronized
    fun release() {
        runCatching { retriever.release() }
        configuredUri = null
        frameCache.clear()
    }
}
