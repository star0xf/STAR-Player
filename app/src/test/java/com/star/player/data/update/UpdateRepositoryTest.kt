package com.star.player.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateRepositoryTest {

    @Test
    fun onlyHigherVersionCodeIsAnUpdate() {
        assertTrue(UpdateRepository.isUpdateAvailable(5, 6))
        assertFalse(UpdateRepository.isUpdateAvailable(5, 5))
        assertFalse(UpdateRepository.isUpdateAvailable(5, 4))
    }

    @Test
    fun updateUrlsMustUseHttps() {
        assertTrue(UpdateRepository.isHttpsUrl("https://example.com/update.json"))
        assertFalse(UpdateRepository.isHttpsUrl("http://example.com/update.json"))
        assertFalse(UpdateRepository.isHttpsUrl("not a url"))
        assertFalse(UpdateRepository.isHttpsUrl(""))
    }

    @Test
    fun sha256IsNormalizedForComparison() {
        assertEquals(
            "abcd1234",
            UpdateRepository.normalizeSha256("sha256: AB:CD 12:34 ")
        )
    }
}
