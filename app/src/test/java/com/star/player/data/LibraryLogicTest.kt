package com.star.player.data

import com.star.player.data.library.NewVideoState
import com.star.player.data.library.SortMode
import com.star.player.data.library.childFolders
import com.star.player.data.library.isValidMoveDestination
import com.star.player.data.library.normalizeMoveDestination
import com.star.player.data.library.reconcileNewVideos
import com.star.player.data.library.sortVideos
import com.star.player.data.library.toggleSelection
import com.star.player.data.model.VideoItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryLogicTest {

    @Test
    fun firstScanTreatsExistingVideosAsOld() {
        val result = reconcileNewVideos(
            currentUris = setOf("a", "b"),
            previous = NewVideoState(false, emptySet(), emptySet())
        )

        assertTrue(result.baselineEstablished)
        assertEquals(setOf("a", "b"), result.knownOldUris)
        assertTrue(result.newUris.isEmpty())
    }

    @Test
    fun laterVideoStaysNewUntilWatched() {
        val baseline = reconcileNewVideos(
            currentUris = setOf("a"),
            previous = NewVideoState(false, emptySet(), emptySet())
        )
        val discovered = reconcileNewVideos(
            currentUris = setOf("a", "b"),
            previous = baseline
        )
        assertEquals(setOf("b"), discovered.newUris)

        val afterRestart = reconcileNewVideos(
            currentUris = setOf("a", "b"),
            previous = discovered
        )
        assertEquals(setOf("b"), afterRestart.newUris)

        val watched = reconcileNewVideos(
            currentUris = setOf("a", "b"),
            previous = afterRestart,
            watchedUris = setOf("b")
        )
        assertTrue(watched.newUris.isEmpty())
        assertEquals(setOf("a", "b"), watched.knownOldUris)
    }

    @Test
    fun deletedAndReaddedVideoBecomesNewAgain() {
        val baseline = NewVideoState(true, setOf("a", "b"), emptySet())
        val afterDelete = reconcileNewVideos(setOf("a"), baseline)
        val afterReAdd = reconcileNewVideos(setOf("a", "b"), afterDelete)

        assertEquals(setOf("b"), afterReAdd.newUris)
    }

    @Test
    fun childFoldersCountNestedVideosAndNewBadges() {
        val videos = listOf(
            video("1", "Movies/Series/Season 1"),
            video("2", "Movies/Series/Season 2"),
            video("3", "Movies/Other"),
            video("4", "Downloads")
        )

        val root = childFolders(videos, "", setOf("2"))
        val movies = root.first { it.path == "Movies" }
        assertEquals(3, movies.videoCount)
        assertEquals(1, movies.newCount)

        val insideMovies = childFolders(videos, "Movies", setOf("2"))
        val series = insideMovies.first { it.path == "Movies/Series" }
        assertEquals(2, series.videoCount)
        assertEquals(1, series.newCount)
    }

    @Test
    fun recentlyWatchedSortPutsLatestWatchedFirst() {
        val videos = listOf(
            video("old", dateAddedSec = 300),
            video("watched-first", dateAddedSec = 100),
            video("watched-last", dateAddedSec = 200)
        )

        val sorted = sortVideos(
            videos,
            SortMode.RECENTLY_WATCHED,
            mapOf("watched-first" to 10L, "watched-last" to 20L)
        )

        assertEquals(
            listOf("watched-last", "watched-first", "old"),
            sorted.map { it.uri }
        )
    }


    @Test
    fun toggleSelectionAddsAndRemovesOnlyOneVideo() {
        val selected = toggleSelection(setOf("a"), "b")
        assertEquals(setOf("a", "b"), selected)
        assertEquals(setOf("b"), toggleSelection(selected, "a"))
    }

    @Test
    fun moveDestinationValidationAcceptsNestedAndRejectsUnsafePaths() {
        assertEquals(
            "Movies/Series/Season 1",
            normalizeMoveDestination("/Movies//Series/Season 1/")
        )
        assertTrue(isValidMoveDestination("Movies/Series"))
        assertTrue(isValidMoveDestination("مسلسلات/الموسم الأول"))
        assertFalse(isValidMoveDestination(""))
        assertFalse(isValidMoveDestination("../Movies"))
        assertFalse(isValidMoveDestination("Movies/../Downloads"))
        assertFalse(isValidMoveDestination("Movies:Series"))
    }

    private fun video(
        uri: String,
        relativePath: String = "",
        dateAddedSec: Long = 0L
    ): VideoItem = VideoItem(
        uri = uri,
        title = uri,
        dateAddedSec = dateAddedSec,
        relativePath = relativePath
    )
}
