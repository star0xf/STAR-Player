package com.star.player.data.store

import android.content.Context
import com.star.player.data.library.NewVideoState
import com.star.player.data.library.reconcileNewVideos
import com.star.player.data.model.Playlist
import com.star.player.data.model.VideoItem
import org.json.JSONArray
import org.json.JSONObject

/** علامة مرجعية جوه فيديو: مكانها بالملي ثانية واسم يختاره المستخدم. */
data class Bookmark(val positionMs: Long, val label: String)

/**
 * الحفظ المحلي لبيانات المشاهدة والمكتبة:
 * مكان الوقوف، السجل ووقت آخر مشاهدة، المفضلة، القوائم، والفيديوهات الجديدة.
 */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- مكان الوقوف ---
    fun resumePosition(uri: String): Long = prefs.getLong(resumeKey(uri), 0L)

    fun resumePositions(uris: Collection<String>): Map<String, Long> =
        uris.mapNotNull { uri ->
            resumePosition(uri).takeIf { it > 0L }?.let { uri to it }
        }.toMap()

    fun saveResume(uri: String, positionMs: Long, durationMs: Long) {
        if (uri.isBlank()) return
        val editor = prefs.edit()
        when {
            // الوقوف قرب النهاية أو الرجوع لأول الفيديو يمسح المكان القديم،
            // وإلا الفتحة الجاية ترجع لمكان المستخدم سابه قصداً.
            durationMs > 0 && positionMs > durationMs - RESUME_END_MARGIN_MS ->
                editor.remove(resumeKey(uri))
            positionMs > RESUME_MIN_POSITION_MS ->
                editor.putLong(resumeKey(uri), positionMs)
            else -> editor.remove(resumeKey(uri))
        }
        editor.apply()
    }

    fun clearResume(uri: String) = prefs.edit().remove(resumeKey(uri)).apply()

    // --- العلامات المرجعية ---
    fun bookmarks(uri: String): List<Bookmark> {
        val raw = prefs.getString(bookmarksKey(uri), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { index -> arr.optJSONObject(index) }
                .filterNotNull()
                .map { obj ->
                    Bookmark(
                        positionMs = obj.optLong(KEY_BOOKMARK_POSITION).coerceAtLeast(0L),
                        label = obj.optString(KEY_BOOKMARK_LABEL)
                    )
                }
                .sortedBy { it.positionMs }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addBookmark(uri: String, bookmark: Bookmark): List<Bookmark> {
        val updated = (bookmarks(uri) + bookmark)
            .sortedBy { it.positionMs }
            .take(BOOKMARKS_LIMIT)
        saveBookmarks(uri, updated)
        return updated
    }

    fun deleteBookmark(uri: String, bookmark: Bookmark): List<Bookmark> {
        val list = bookmarks(uri).toMutableList()
        val index = list.indexOfFirst {
            it.positionMs == bookmark.positionMs && it.label == bookmark.label
        }
        if (index >= 0) list.removeAt(index)
        saveBookmarks(uri, list)
        return list
    }

    private fun saveBookmarks(uri: String, list: List<Bookmark>) {
        val arr = JSONArray().apply {
            list.forEach { bookmark ->
                put(
                    JSONObject()
                        .put(KEY_BOOKMARK_POSITION, bookmark.positionMs)
                        .put(KEY_BOOKMARK_LABEL, bookmark.label)
                )
            }
        }
        prefs.edit().putString(bookmarksKey(uri), arr.toString()).apply()
    }

    // --- السجل ووقت آخر مشاهدة ---
    fun history(): List<VideoItem> = readVideoList(KEY_HISTORY)

    fun lastWatchedAt(): Map<String, Long> {
        val raw = prefs.getString(KEY_LAST_WATCHED_AT, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val uri = keys.next()
                    put(uri, obj.optLong(uri))
                }
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun addHistory(item: VideoItem, watchedAtMs: Long = System.currentTimeMillis()) {
        val list = history().filter { it.uri != item.uri }.toMutableList()
        list.add(0, item)

        val watched = lastWatchedAt().toMutableMap()
        watched[item.uri] = watchedAtMs
        val boundedWatched = if (watched.size > LAST_WATCHED_LIMIT) {
            watched.entries
                .sortedByDescending { it.value }
                .take(LAST_WATCHED_LIMIT)
                .associate { it.key to it.value }
        } else {
            watched
        }
        val watchedJson = JSONObject().apply {
            boundedWatched.forEach { (uri, time) -> put(uri, time) }
        }

        val historyJson = JSONArray().apply {
            list.take(HISTORY_LIMIT).forEach { put(it.toJson()) }
        }

        prefs.edit()
            .putString(KEY_HISTORY, historyJson.toString())
            .putString(KEY_LAST_WATCHED_AT, watchedJson.toString())
            .apply()

        markVideosWatched(listOf(item.uri))
    }

    fun clearHistory() {
        prefs.edit()
            .remove(KEY_HISTORY)
            .remove(KEY_LAST_WATCHED_AT)
            .apply()
    }

    // --- المفضلة ---
    fun favorites(): List<VideoItem> = readVideoList(KEY_FAVORITES)

    fun favoriteUris(): Set<String> = favorites().mapTo(mutableSetOf()) { it.uri }

    fun isFavorite(uri: String): Boolean = favorites().any { it.uri == uri }

    fun toggleFavorite(item: VideoItem): Boolean {
        val list = favorites().toMutableList()
        val exists = list.any { it.uri == item.uri }
        if (exists) list.removeAll { it.uri == item.uri } else list.add(0, item)
        writeVideoList(KEY_FAVORITES, list)
        return !exists
    }

    // --- قوائم التشغيل ---
    fun playlists(): MutableList<Playlist> {
        val raw = prefs.getString(KEY_PLAYLISTS, null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            // عنصر واحد بايظ ما يضيّعش كل القوائم.
            MutableList(arr.length()) { index -> arr.optJSONObject(index) }
                .filterNotNull()
                .mapTo(mutableListOf()) { Playlist.fromJson(it) }
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun savePlaylists(playlists: List<Playlist>) {
        val arr = JSONArray()
        playlists.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_PLAYLISTS, arr.toString()).apply()
    }

    /**
     * بعد حذف ملفات فعلية من الجهاز: نشيل أي أثر لها من المفضلة والسجل والقوائم
     * وعلامات الجديد ومكان الوقوف والعلامات المرجعية، عشان ما تظهرش روابط ميتة في الواجهة.
     */
    fun removeVideos(uris: Collection<String>) {
        if (uris.isEmpty()) return
        val uriSet = uris.toSet()

        writeVideoList(KEY_FAVORITES, favorites().filterNot { it.uri in uriSet })
        writeVideoList(KEY_HISTORY, history().filterNot { it.uri in uriSet })

        val updatedPlaylists = playlists().map { playlist ->
            Playlist(
                name = playlist.name,
                items = playlist.items.filterNot { it.uri in uriSet }.toMutableList()
            )
        }
        savePlaylists(updatedPlaylists)

        val watched = lastWatchedAt().filterKeys { it !in uriSet }
        val watchedJson = JSONObject().apply {
            watched.forEach { (uri, time) -> put(uri, time) }
        }

        val editor = prefs.edit()
            .putString(KEY_LAST_WATCHED_AT, watchedJson.toString())
            .putStringSet(
                KEY_KNOWN_OLD_VIDEO_URIS,
                readStringSet(KEY_KNOWN_OLD_VIDEO_URIS) - uriSet
            )
            .putStringSet(
                KEY_NEW_VIDEO_URIS,
                readStringSet(KEY_NEW_VIDEO_URIS) - uriSet
            )
        uriSet.forEach {
            editor.remove(resumeKey(it))
            editor.remove(bookmarksKey(it))
        }
        editor.apply()
    }

    /** بعد نقل ملفات: نحدّث مسارها المحفوظ في المفضلة والسجل والقوائم. */
    fun updateVideoFolder(uris: Collection<String>, destinationFolder: String) {
        if (uris.isEmpty()) return
        val uriSet = uris.toSet()
        val folderName = destinationFolder.substringAfterLast('/')

        fun VideoItem.moved(): VideoItem = if (uri in uriSet) {
            copy(folder = folderName, relativePath = destinationFolder)
        } else {
            this
        }

        writeVideoList(KEY_FAVORITES, favorites().map { it.moved() })
        writeVideoList(KEY_HISTORY, history().map { it.moved() })
        savePlaylists(
            playlists().map { playlist ->
                Playlist(
                    name = playlist.name,
                    items = playlist.items.map { it.moved() }.toMutableList()
                )
            }
        )
    }

    // --- الفيديوهات الجديدة ---
    fun newVideoUris(): Set<String> = readStringSet(KEY_NEW_VIDEO_URIS)

    /**
     * يُستدعى بعد فحص مكتبة ناجح فقط. أول فحص يبني خط الأساس،
     * وبعده أي فيديو يظهر لأول مرة يفضل معلّماً كجديد لحد ما يتشاف.
     */
    fun reconcileLibrary(currentUris: Set<String>): Set<String> {
        val previous = NewVideoState(
            baselineEstablished = prefs.getBoolean(KEY_NEW_BASELINE_ESTABLISHED, false),
            knownOldUris = readStringSet(KEY_KNOWN_OLD_VIDEO_URIS),
            newUris = readStringSet(KEY_NEW_VIDEO_URIS)
        )
        val watchedUris = history().mapTo(mutableSetOf()) { it.uri } + lastWatchedAt().keys
        val next = reconcileNewVideos(currentUris, previous, watchedUris)
        if (next != previous) saveNewVideoState(next)
        return next.newUris
    }

    fun markVideoWatched(uri: String) = markVideosWatched(listOf(uri))

    fun markVideosWatched(uris: Collection<String>) {
        if (uris.isEmpty()) return
        val knownOld = readStringSet(KEY_KNOWN_OLD_VIDEO_URIS).toMutableSet()
        val newUris = readStringSet(KEY_NEW_VIDEO_URIS).toMutableSet()
        val changed = knownOld.addAll(uris) or newUris.removeAll(uris.toSet())
        if (!changed) return
        prefs.edit()
            .putStringSet(KEY_KNOWN_OLD_VIDEO_URIS, knownOld)
            .putStringSet(KEY_NEW_VIDEO_URIS, newUris)
            .apply()
    }

    private fun saveNewVideoState(state: NewVideoState) {
        prefs.edit()
            .putBoolean(KEY_NEW_BASELINE_ESTABLISHED, state.baselineEstablished)
            .putStringSet(KEY_KNOWN_OLD_VIDEO_URIS, state.knownOldUris)
            .putStringSet(KEY_NEW_VIDEO_URIS, state.newUris)
            .apply()
    }

    private fun readStringSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun readVideoList(key: String): List<VideoItem> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { index -> arr.optJSONObject(index) }
                .filterNotNull()
                .map { VideoItem.fromJson(it) }
                .filter { it.uri.isNotBlank() }
                .distinctBy { it.uri }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeVideoList(key: String, list: List<VideoItem>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun resumeKey(uri: String): String = "resume_$uri"

    private fun bookmarksKey(uri: String): String = "bookmarks_$uri"

    private companion object {
        const val PREFS_NAME = "star_player"
        const val KEY_HISTORY = "history"
        const val KEY_LAST_WATCHED_AT = "last_watched_at"
        const val KEY_FAVORITES = "favorites"
        const val KEY_PLAYLISTS = "playlists"
        const val KEY_NEW_BASELINE_ESTABLISHED = "new_video_baseline_established"
        const val KEY_KNOWN_OLD_VIDEO_URIS = "known_old_video_uris"
        const val KEY_NEW_VIDEO_URIS = "new_video_uris"
        const val HISTORY_LIMIT = 50
        const val LAST_WATCHED_LIMIT = 1000
        const val RESUME_MIN_POSITION_MS = 5_000L
        const val RESUME_END_MARGIN_MS = 10_000L
        const val BOOKMARKS_LIMIT = 200
        const val KEY_BOOKMARK_POSITION = "p"
        const val KEY_BOOKMARK_LABEL = "l"
    }
}
