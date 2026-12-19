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
}
