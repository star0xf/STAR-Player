package com.star.player.shared

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesTest {

    @Test
    fun parsesBoldItalicCodeAndLinks() {
        val segments = parseReleaseNoteLine(
            "جديد **مزامنة الترجمة** و*زوم* و`v1.6` و[الموقع](https://example.com)"
        )
        assertTrue(segments.any { it.text == "مزامنة الترجمة" && it.bold })
        assertTrue(segments.any { it.text == "زوم" && it.italic })
        assertTrue(segments.any { it.text == "v1.6" && it.code })
        assertTrue(
            segments.any { it.text == "الموقع" && it.url == "https://example.com" }
        )
    }

    @Test
    fun plainTextStaysPlain() {
        val segments = parseReleaseNoteLine("إصلاح مشاكل التشغيل")
        assertEquals(1, segments.size)
        assertEquals("إصلاح مشاكل التشغيل", segments[0].text)
    }
}
