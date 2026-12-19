package com.star.player.data.library

import com.star.player.data.model.FolderEntry
import com.star.player.data.model.VideoItem
import com.star.player.data.model.folderSegments
import com.star.player.data.model.isVideoInFolder
import com.star.player.data.model.normalizeFolderPath

enum class SortMode { NEWEST, NAME, DURATION, SIZE, RECENTLY_WATCHED }

fun sortVideos(
    videos: List<VideoItem>,
    mode: SortMode,
    lastWatchedAt: Map<String, Long> = emptyMap()
): List<VideoItem> = when (mode) {
    SortMode.NEWEST -> videos.sortedByDescending { it.dateAddedSec }
    SortMode.NAME -> videos.sortedBy { it.title.lowercase() }
    SortMode.DURATION -> videos.sortedByDescending { it.durationMs }
    SortMode.SIZE -> videos.sortedByDescending { it.sizeBytes }
    SortMode.RECENTLY_WATCHED -> videos.sortedWith(
        compareByDescending<VideoItem> { lastWatchedAt[it.uri] ?: 0L }
            .thenByDescending { it.dateAddedSec }
    )
}

/**
 * المجلدات الفرعية المباشرة داخل المسار الحالي، مع عدّ كل الفيديوهات
 * والجديد منها داخل المجلدات المتداخلة أيضاً.
 */
fun childFolders(
    videos: List<VideoItem>,
    currentPath: String,
    newVideoUris: Set<String>
): List<FolderEntry> {
    val current = normalizeFolderPath(currentPath)
    val currentDepth = folderSegments(current).size
    val counts = linkedMapOf<String, Int>()
    val newCounts = linkedMapOf<String, Int>()

    for (video in videos) {
        if (!isVideoInFolder(video, current, recursive = true)) continue
        val segments = folderSegments(video.folderPath)
        if (segments.size <= currentDepth) continue
        val childPath = segments.take(currentDepth + 1).joinToString("/")
        counts[childPath] = (counts[childPath] ?: 0) + 1
        if (video.uri in newVideoUris) {
            newCounts[childPath] = (newCounts[childPath] ?: 0) + 1
        }
    }

    return counts.entries
        .map { (path, count) ->
            FolderEntry(
                path = path,
                name = path.substringAfterLast('/'),
                videoCount = count,
                newCount = newCounts[path] ?: 0
            )
        }
        .sortedBy { it.name.lowercase() }
}

data class NewVideoState(
    val baselineEstablished: Boolean,
    val knownOldUris: Set<String>,
    val newUris: Set<String>
)

/**
 * منطق اكتشاف الفيديوهات الجديدة من غير اعتماد على أندرويد، عشان يبقى قابل للاختبار.
 *
 * أول فحص ناجح يعتبر كل الموجود قديماً. بعد كده أي URI جديد يفضل "جديد"
 * لحد ما يتشاف أو يتعلم عليه كمقروء، ولو اتحذف ورجع بنفس الـURI يظهر جديد تاني.
 */
fun reconcileNewVideos(
    currentUris: Set<String>,
    previous: NewVideoState,
    watchedUris: Set<String> = emptySet()
): NewVideoState {
    if (!previous.baselineEstablished) {
        return NewVideoState(
            baselineEstablished = true,
            knownOldUris = currentUris,
            newUris = emptySet()
        )
    }

    val watchedNow = watchedUris.intersect(currentUris)
    val knownOld = (previous.knownOldUris.intersect(currentUris) + watchedNow)
    val stillNew = previous.newUris.intersect(currentUris) - knownOld
    val discovered = currentUris - knownOld - stillNew

    return NewVideoState(
        baselineEstablished = true,
        knownOldUris = knownOld,
        newUris = stillNew + discovered
    )
}

/** يبدّل حالة تحديد فيديو واحد من غير ما يغيّر باقي التحديد. */
fun toggleSelection(selectedUris: Set<String>, uri: String): Set<String> =
    if (uri in selectedUris) selectedUris - uri else selectedUris + uri

/** ينظّف مسار مجلد النقل اللي المستخدم كتبه أو اختاره. */
fun normalizeMoveDestination(rawPath: String): String = normalizeFolderPath(rawPath)

/**
 * مسار النقل لازم يكون مجلداً نسبياً داخل تخزين الجهاز،
 * من غير خروج لمجلد أب أو رموز لا يقبلها نظام الملفات.
 */
fun isValidMoveDestination(rawPath: String): Boolean {
    // التطبيع بيشيل مقاطع .. من المسار، فالرفض لازم يبص على النص الأصلي
    // قبل ما تختفي، وإلا مسار خروج لمجلد أب يعدي كأنه مسار عادي.
    val rawSegments = rawPath.replace('\\', '/').split('/')
    if (rawSegments.any { it.trim() == ".." }) return false
    val path = normalizeMoveDestination(rawPath)
    if (path.isBlank() || path.length > 240) return false
    val segments = path.split('/')
    if (segments.any { it.isBlank() || it == "." || it == ".." || it.length > 100 }) {
        return false
    }
    return path.none { it in "<>:\"|?*" || it.code < 32 }
}
