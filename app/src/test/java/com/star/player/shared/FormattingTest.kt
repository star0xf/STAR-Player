package com.star.player.shared

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {

    @Test
    fun smallSizesDoNotRoundDownToZeroMegabytes() {
        assertEquals("512 B", formatSize(512))
        assertEquals("1.0 KB", formatSize(1024))
        assertEquals("512 KB", formatSize(512 * 1024))
        assertEquals("1.5 MB", formatSize(1536 * 1024))
        assertEquals("25 MB", formatSize(25L * 1024 * 1024))
        assertEquals("1.5 GB", formatSize(1536L * 1024 * 1024))
    }

    @Test
    fun unknownSizeStaysBlank() {
        assertEquals("", formatSize(0))
        assertEquals("", formatSize(-1))
    }

    @Test
    fun arabicSecondsUseCorrectPlural() {
        assertEquals("ثانية واحدة", formatSecondsLabel(1, arabic = true))
        assertEquals("ثانيتين", formatSecondsLabel(2, arabic = true))
        assertEquals("5 ثواني", formatSecondsLabel(5, arabic = true))
        assertEquals("10 ثواني", formatSecondsLabel(10, arabic = true))
        assertEquals("15 ثانية", formatSecondsLabel(15, arabic = true))
        assertEquals("30 ثانية", formatSecondsLabel(30, arabic = true))
        assertEquals("1 second", formatSecondsLabel(1, arabic = false))
        assertEquals("10 seconds", formatSecondsLabel(10, arabic = false))
    }

    @Test
    fun speedMultiplierTrimsTrailingZeros() {
        assertEquals("2x", formatSpeedMultiplier(2f))
        assertEquals("1.25x", formatSpeedMultiplier(1.25f))
        assertEquals("2.5x", formatSpeedMultiplier(2.5f))
    }
}
