package com.star.player.feature.player

import androidx.media3.common.PlaybackException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackFormatTest {

    @Test
    fun extensionDetectionIgnoresQueryAndCase() {
        assertEquals("video/mp4", mimeTypeForName("Movie.MP4"))
        assertEquals(
            "application/x-mpegURL",
            mimeTypeForName("https://example.com/live/stream.m3u8?token=abc")
        )
        assertEquals("video/x-msvideo", mimeTypeForName("old.avi"))
        assertNull(mimeTypeForName("1CusbZPABz"))
        assertNull(mimeTypeForName("archive.unknownlong"))
    }

    @Test
    fun mimeNormalizationHandlesAliasesAndGenericTypes() {
        assertEquals(
            "application/x-mpegURL",
            normalizeMimeType("application/vnd.apple.mpegurl; charset=utf-8")
        )
        assertEquals("video/x-matroska", normalizeMimeType("video/matroska"))
        assertNull(normalizeMimeType("application/octet-stream"))
        assertNull(normalizeMimeType(""))
        assertNull(normalizeMimeType(null))
        assertEquals("MKV", formatLabelForMime("video/x-matroska"))
        assertEquals("AVI", formatLabelForMime("video/x-msvideo"))
    }

    @Test
    fun sniffingRecognizesContainersWithoutExtension() {
        val mp4 = ByteArray(16).also {
            "ftypisom".toByteArray().copyInto(it, destinationOffset = 4)
        }
        assertEquals("MP4", sniffFormat(mp4)?.label)

        val mkv = byteArrayOf(0x1A, 0x45, 0xDF.toByte(), 0xA3.toByte(), 0, 0)
        assertEquals("MKV", sniffFormat(mkv)?.label)

        val avi = ByteArray(16).also {
            "RIFF".toByteArray().copyInto(it, destinationOffset = 0)
            "AVI ".toByteArray().copyInto(it, destinationOffset = 8)
        }
        val detectedAvi = sniffFormat(avi)
        assertEquals("AVI", detectedAvi?.label)
        assertTrue(detectedAvi!!.isKnownUnsupported())

        val wmv = byteArrayOf(
            0x30, 0x26, 0xB2.toByte(), 0x75, 0x8E.toByte(), 0x66,
            0xCF.toByte(), 0x11, 0, 0
        )
        assertEquals("WMV", sniffFormat(wmv)?.label)

        assertEquals("FLV", sniffFormat("FLV\u0001".toByteArray())?.label)
        assertEquals("HLS", sniffFormat("#EXTM3U\n#EXTINF:10,".toByteArray())?.label)

        val ts = ByteArray(600).also {
            it[0] = 0x47; it[188] = 0x47; it[376] = 0x47
        }
        assertEquals("TS", sniffFormat(ts)?.label)

        assertNull(sniffFormat("not a video at all".toByteArray()))
        assertNull(sniffFormat(ByteArray(0)))
    }

    @Test
    fun errorCodesMapToFriendlyKinds() {
        assertEquals(
            PlaybackErrorKind.UNSUPPORTED_CONTAINER,
            playbackErrorKind(PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED)
        )
        assertEquals(
            PlaybackErrorKind.MALFORMED_CONTAINER,
            playbackErrorKind(PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED)
        )
        assertEquals(
            PlaybackErrorKind.UNSUPPORTED_CODEC,
            playbackErrorKind(PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED)
        )
        assertEquals(
            PlaybackErrorKind.NETWORK,
            playbackErrorKind(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED)
        )
        assertEquals(
            PlaybackErrorKind.FILE_NOT_FOUND,
            playbackErrorKind(PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND)
        )
        assertEquals(
            PlaybackErrorKind.NO_PERMISSION,
            playbackErrorKind(PlaybackException.ERROR_CODE_IO_NO_PERMISSION)
        )
        assertEquals(
            PlaybackErrorKind.UNKNOWN,
            playbackErrorKind(PlaybackException.ERROR_CODE_UNSPECIFIED)
        )
    }
}
