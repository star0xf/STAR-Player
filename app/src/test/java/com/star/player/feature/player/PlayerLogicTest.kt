package com.star.player.feature.player

import com.star.player.core.settings.ImageAdjustments
import com.star.player.core.settings.OrientationMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerLogicTest {

    @Test
    fun autoOrientationUsesLandscapeForHorizontalVideo() {
        assertEquals(
            RequestedOrientation.LANDSCAPE,
            decideOrientation(OrientationMode.AUTO, videoWidth = 1920, videoHeight = 1080)
        )
    }

    @Test
    fun autoOrientationWaitsForUnknownVideoDimensions() {
        assertEquals(
            RequestedOrientation.UNSPECIFIED,
            decideOrientation(OrientationMode.AUTO, videoWidth = 0, videoHeight = 0)
        )
    }

    @Test
    fun autoOrientationUsesPortraitForVerticalVideo() {
        assertEquals(
            RequestedOrientation.PORTRAIT,
            decideOrientation(OrientationMode.AUTO, videoWidth = 1080, videoHeight = 1920)
        )
    }

    @Test
    fun forcedOrientationModesWinOverVideoDimensions() {
        assertEquals(
            RequestedOrientation.PORTRAIT,
            decideOrientation(OrientationMode.PORTRAIT, videoWidth = 1920, videoHeight = 1080)
        )
        assertEquals(
            RequestedOrientation.LANDSCAPE,
            decideOrientation(OrientationMode.LANDSCAPE, videoWidth = 1080, videoHeight = 1920)
        )
    }

    @Test
    fun defaultImageAdjustmentsProduceIdentityMatrix() {
        val matrix = imageColorMatrixValues(ImageAdjustments())
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        assertEquals(identity.size, matrix.size)
        identity.indices.forEach { index ->
            assertEquals(identity[index], matrix[index], 0.0001f)
        }
    }

    @Test
    fun brightnessAndWarmthChangeExpectedChannels() {
        val matrix = imageColorMatrixValues(
            ImageAdjustments(brightness = 0.2f, warmth = 1f)
        )

        assertTrue(matrix[4] > 0f) // red offset
        assertTrue(matrix[14] < matrix[4]) // warmth keeps blue below red
        assertTrue(matrix[0] > matrix[12]) // red gain above blue gain
    }

    @Test
    fun dragAxisLocksHorizontalOrVertical() {
        assertEquals(DragAxis.UNDECIDED, decideDragAxis(5f, 4f, 18f))
        assertEquals(DragAxis.HORIZONTAL, decideDragAxis(80f, 20f, 18f))
        assertEquals(DragAxis.HORIZONTAL, decideDragAxis(-80f, 20f, 18f))
        assertEquals(DragAxis.VERTICAL, decideDragAxis(20f, -80f, 18f))
        assertEquals(DragAxis.VERTICAL, decideDragAxis(20f, 80f, 18f))
    }

    @Test
    fun centerDoubleTapZoneIsMiddleOnly() {
        assertTrue(isCenterDoubleTap(500f, 1000))
        assertTrue(isCenterDoubleTap(350f, 1000))
        assertTrue(isCenterDoubleTap(650f, 1000))
        assertEquals(false, isCenterDoubleTap(200f, 1000))
        assertEquals(false, isCenterDoubleTap(800f, 1000))
        assertEquals(false, isCenterDoubleTap(500f, 0))
    }

    @Test
    fun horizontalSeekMovesAndClamps() {
        // سحبة نص عرض الشاشة في فيديو طويل = 90 ثانية.
        assertEquals(
            150_000L,
            horizontalSeekTargetMs(60_000L, 0.5f, 3_600_000L)
        )
        assertEquals(
            0L,
            horizontalSeekTargetMs(60_000L, -0.5f, 3_600_000L)
        )
        // فيديو قصير: سحبة كاملة تساوي مدته كلها، ومن غير ما نعدي آخره.
        assertEquals(
            60_000L,
            horizontalSeekTargetMs(30_000L, 1f, 60_000L)
        )
        assertEquals(
            10_000L,
            horizontalSeekTargetMs(10_000L, 0.5f, 0L)
        )
    }

    @Test
    fun verticalDragUpIncreasesAndDownDecreases() {
        assertEquals(
            80f,
            verticalDragValue(50f, -200f, 1000, 150f, 0f, 100f),
            0.001f
        )
        assertEquals(
            20f,
            verticalDragValue(50f, 200f, 1000, 150f, 0f, 100f),
            0.001f
        )
        assertEquals(
            100f,
            verticalDragValue(90f, -1000f, 1000, 150f, 0f, 100f),
            0.001f
        )
        assertEquals(
            0.01f,
            verticalDragValue(0.2f, 1000f, 1000, 1.5f, 0.01f, 1f),
            0.001f
        )
    }
}
