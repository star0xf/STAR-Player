package com.star.player.feature.player

import org.junit.Assert.assertEquals
import org.junit.Test

class SubtitleToolsTest {

    @Test
    fun parsesSrtCues() {
        val cues = parseSrtOrVtt(
            """
            1
            00:00:01,000 --> 00:00:03,500
            أهلاً بيك

            2
            00:00:04,000 --> 00:00:06,000
            <i>سطر</i> تاني
            """.trimIndent()
        )
        assertEquals(2, cues.size)
        assertEquals(1000L, cues[0].startMs)
        assertEquals(3500L, cues[0].endMs)
        assertEquals("أهلاً بيك", cues[0].text)
        assertEquals("سطر تاني", cues[1].text)
    }

    @Test
    fun parsesVttCues() {
        val cues = parseSrtOrVtt(
            """
            WEBVTT

            00:01.000 --> 00:03.000
            Hello
            """.trimIndent()
        )
        assertEquals(1, cues.size)
        assertEquals(1000L, cues[0].startMs)
        assertEquals("Hello", cues[0].text)
    }

    @Test
    fun activeCueTextFindsCurrentAndOverlappingCues() {
        val cues = listOf(
            ParsedCue(0, 2_000, "أ"),
            ParsedCue(1_500, 3_000, "ب"),
            ParsedCue(4_000, 5_000, "ج")
        )
        assertEquals("", activeCueText(cues, -1))
        assertEquals("أ", activeCueText(cues, 1_000))
        assertEquals("أ\nب", activeCueText(cues, 1_700))
        assertEquals("", activeCueText(cues, 3_500))
        assertEquals("ج", activeCueText(cues, 4_500))
    }

    @Test
    fun parsesAssDialogueAndStripsTags() {
        val cues = parseAss(
            """
            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:01.00,0:00:03.50,Default,,0,0,0,,{\pos(10,10)}أهلاً\Nبيك
            """.trimIndent()
        )
        assertEquals(1, cues.size)
        assertEquals(1000L, cues[0].startMs)
        assertEquals(3500L, cues[0].endMs)
        assertEquals("أهلاً\nبيك", cues[0].text)
    }
}
