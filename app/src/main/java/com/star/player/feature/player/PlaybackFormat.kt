package com.star.player.feature.player

import androidx.media3.common.PlaybackException

/**
 * اكتشاف صيغة الفيديو قبل التشغيل، عشان المشغل يعرف نوع الملف حتى لو
 * اسمه من غير امتداد، ورسالة الخطأ تقول الصيغة بالاسم بدل كود إنجليزي طويل.
 */
data class DetectedFormat(
    val mimeType: String? = null,
    val label: String? = null
)

/** صيغ معروفة إن ExoPlayer مش بيشغّلها، فالرسالة تقول كده صراحة. */
private val UNSUPPORTED_LABELS = setOf("AVI", "WMV", "ASF", "RM", "RMVB")

fun DetectedFormat.isKnownUnsupported(): Boolean = label in UNSUPPORTED_LABELS

private val EXTENSION_MIME_TYPES = mapOf(
    "mp4" to "video/mp4",
    "m4v" to "video/mp4",
    "mov" to "video/quicktime",
    "mkv" to "video/x-matroska",
    "webm" to "video/webm",
    "ts" to "video/mp2t",
    "mts" to "video/mp2t",
    "m2ts" to "video/mp2t",
    "mpg" to "video/mpeg",
    "mpeg" to "video/mpeg",
    "3gp" to "video/3gpp",
    "3gpp" to "video/3gpp",
    "flv" to "video/x-flv",
    "avi" to "video/x-msvideo",
    "wmv" to "video/x-ms-wmv",
    "asf" to "video/x-ms-asf",
    "rm" to "application/vnd.rn-realmedia",
    "rmvb" to "application/vnd.rn-realmedia-vbr",
    "m3u8" to "application/x-mpegURL",
    "mpd" to "application/dash+xml"
)

private val MIME_LABELS = mapOf(
    "video/mp4" to "MP4",
    "video/quicktime" to "MOV",
    "video/x-matroska" to "MKV",
    "video/webm" to "WebM",
    "video/mp2t" to "TS",
    "video/mpeg" to "MPEG",
    "video/3gpp" to "3GP",
    "video/x-flv" to "FLV",
    "video/x-msvideo" to "AVI",
    "video/x-ms-wmv" to "WMV",
    "video/x-ms-asf" to "ASF",
    "application/vnd.rn-realmedia" to "RM",
    "application/vnd.rn-realmedia-vbr" to "RMVB",
    "application/x-mpegurl" to "HLS",
    "application/dash+xml" to "DASH"
)

/** يوحّد أسماء الـ MIME المختلفة لنفس الصيغة، ويتجاهل الأنواع العامة اللي مش بتقول حاجة. */
fun normalizeMimeType(raw: String?): String? {
    val mime = raw
        ?.substringBefore(';')
        ?.trim()
        ?.lowercase()
        ?.takeIf { it.isNotBlank() }
        ?: return null
    return when (mime) {
        "application/octet-stream", "binary/octet-stream", "*/*" -> null
        "application/vnd.apple.mpegurl", "application/mpegurl",
        "audio/mpegurl", "audio/x-mpegurl" -> "application/x-mpegURL"
        "video/x-mpeg", "video/mpeg4" -> "video/mp4"
        "video/matroska" -> "video/x-matroska"
        "video/avi", "video/msvideo" -> "video/x-msvideo"
        else -> mime
    }
}

fun formatLabelForMime(mimeType: String?): String? =
    normalizeMimeType(mimeType)?.lowercase()?.let { MIME_LABELS[it] }

/** يستخرج الصيغة من امتداد الاسم أو الرابط، مع تجاهل أي Query بعد الامتداد. */
fun mimeTypeForName(nameOrUri: String?): String? {
    val clean = nameOrUri
        ?.substringBefore('?')
        ?.substringBefore('#')
        ?.substringAfterLast('/')
        ?.trim()
        .orEmpty()
    val extension = clean.substringAfterLast('.', "")
        .lowercase()
        .takeIf { it.isNotBlank() && it.length <= 5 }
        ?: return null
    return EXTENSION_MIME_TYPES[extension]
}

/**
 * يتعرف على الصيغة من أول بايتات الملف نفسه (Magic Bytes)،
 * وده بينفع لما الاسم من غير امتداد والمصدر مش مدي MIME type.
 */
fun sniffFormat(header: ByteArray): DetectedFormat? {
    fun ascii(start: Int, text: String): Boolean {
        if (header.size < start + text.length) return false
        return text.indices.all { header[start + it] == text[it].code.toByte() }
    }

    fun bytes(vararg values: Int): Boolean =
        header.size >= values.size &&
            values.indices.all { header[it] == values[it].toByte() }

    return when {
        // MP4/MOV: خانة ftyp بعد حجم الـ Box في أول 4 بايت.
        ascii(4, "ftyp") -> DetectedFormat("video/mp4", "MP4")
        // MKV/WebM: توقيع EBML.
        bytes(0x1A, 0x45, 0xDF, 0xA3) -> DetectedFormat("video/x-matroska", "MKV")
        ascii(0, "RIFF") && ascii(8, "AVI ") ->
            DetectedFormat("video/x-msvideo", "AVI")
        // WMV/ASF: توقيع ASF GUID.
        bytes(0x30, 0x26, 0xB2, 0x75, 0x8E, 0x66, 0xCF, 0x11) ->
            DetectedFormat("video/x-ms-wmv", "WMV")
        ascii(0, "FLV") -> DetectedFormat("video/x-flv", "FLV")
        ascii(0, "#EXTM3U") -> DetectedFormat("application/x-mpegURL", "HLS")
        // MPEG-TS: بايت المزامنة 0x47 بيتكرر كل 188 بايت.
        header.size > 376 &&
            header[0] == 0x47.toByte() &&
            header[188] == 0x47.toByte() &&
            header[376] == 0x47.toByte() -> DetectedFormat("video/mp2t", "TS")
        // MPEG-PS.
        bytes(0x00, 0x00, 0x01, 0xBA) -> DetectedFormat("video/mpeg", "MPEG")
        ascii(0, "OggS") -> DetectedFormat("video/ogg", "OGG")
        else -> null
    }
}

enum class PlaybackErrorKind {
    UNSUPPORTED_CONTAINER,
    MALFORMED_CONTAINER,
    UNSUPPORTED_CODEC,
    NETWORK,
    FILE_NOT_FOUND,
    NO_PERMISSION,
    DRM,
    UNKNOWN
}

/** يحوّل كود خطأ Media3 لنوع مفهوم، والواجهة تختار النص المناسب له. */
fun playbackErrorKind(errorCode: Int): PlaybackErrorKind = when (errorCode) {
    PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
    PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED ->
        PlaybackErrorKind.UNSUPPORTED_CONTAINER

    PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
    PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED ->
        PlaybackErrorKind.MALFORMED_CONTAINER

    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
    PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FAILED ->
        PlaybackErrorKind.UNSUPPORTED_CODEC

    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
    PlaybackException.ERROR_CODE_IO_INVALID_HTTP_CONTENT_TYPE,
    PlaybackException.ERROR_CODE_TIMEOUT ->
        PlaybackErrorKind.NETWORK

    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
        PlaybackErrorKind.FILE_NOT_FOUND

    PlaybackException.ERROR_CODE_IO_NO_PERMISSION ->
        PlaybackErrorKind.NO_PERMISSION

    in PlaybackException.ERROR_CODE_DRM_UNSPECIFIED..
        PlaybackException.ERROR_CODE_DRM_SYSTEM_ERROR ->
        PlaybackErrorKind.DRM

    else -> PlaybackErrorKind.UNKNOWN
}
