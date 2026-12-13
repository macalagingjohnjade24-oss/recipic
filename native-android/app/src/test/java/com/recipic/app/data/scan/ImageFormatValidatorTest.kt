package com.recipic.app.data.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageFormatValidatorTest {

    @Test
    fun detectsValidJpegPngAndWebpMagicBytes() {
        val jpeg = byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(),
            0, 0, 0, 0, 0, 0, 0, 0,
        )
        val png = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0, 0, 0, 0,
        )
        val webp = "RIFF\u0024\u0000\u0000\u0000WEBPVP8 ".toByteArray(Charsets.US_ASCII)

        assertEquals(SupportedImageMime.JPEG, ImageFormatValidator.detectMimeFromHeaderBytes(jpeg))
        assertEquals(SupportedImageMime.PNG, ImageFormatValidator.detectMimeFromHeaderBytes(png))
        assertEquals(SupportedImageMime.WEBP, ImageFormatValidator.detectMimeFromHeaderBytes(webp))
    }

    @Test
    fun rejectsUnsupportedMagicBytesAndTruncatedHeaders() {
        val gif = "GIF89a0123456789".toByteArray(Charsets.US_ASCII)
        val pdf = "%PDF-1.7\n1 0 obj".toByteArray(Charsets.US_ASCII)
        val svg = "<svg xmlns='http://www.w3.org/2000/svg'></svg>".toByteArray(Charsets.UTF_8)
        val aviRiff = "RIFF\u0024\u0000\u0000\u0000AVI LIST".toByteArray(Charsets.US_ASCII)
        val tiny = byteArrayOf(0xFF.toByte(), 0xD8.toByte())

        assertNull(ImageFormatValidator.detectMimeFromHeaderBytes(gif))
        assertNull(ImageFormatValidator.detectMimeFromHeaderBytes(pdf))
        assertNull(ImageFormatValidator.detectMimeFromHeaderBytes(svg))
        assertNull(ImageFormatValidator.detectMimeFromHeaderBytes(aviRiff))
        assertNull(ImageFormatValidator.detectMimeFromHeaderBytes(tiny))
    }

    @Test
    fun resizeLimitsPreserveAspectRatioWithoutUpscaling() {
        val (w1, h1) = ImageFormatValidator.calculateTargetDimensions(4000, 3000, 1536)
        assertEquals(1536, w1)
        assertEquals(1152, h1)

        val (w2, h2) = ImageFormatValidator.calculateTargetDimensions(1200, 2400, 1536)
        assertEquals(768, w2)
        assertEquals(1536, h2)

        // Never upscale smaller images
        val (w3, h3) = ImageFormatValidator.calculateTargetDimensions(800, 600, 1536)
        assertEquals(800, w3)
        assertEquals(600, h3)
    }

    @Test
    fun calculatesSafePowerOfTwoInSampleSize() {
        assertEquals(1, ImageFormatValidator.calculateInSampleSize(1200, 900, 1536))
        assertEquals(2, ImageFormatValidator.calculateInSampleSize(4032, 3024, 1536))
        assertEquals(4, ImageFormatValidator.calculateInSampleSize(8000, 6000, 1536))
    }

    @Test
    fun validatesMinimumAndMaximumPayloadSizes() {
        assertTrue(ImageFormatValidator.validatePayloadSize(32) is ImageValidationResult.Invalid)
        assertTrue(ImageFormatValidator.validatePayloadSize(250_000) is ImageValidationResult.Valid)
        assertTrue(
            ImageFormatValidator.validatePayloadSize(ImageFormatValidator.HARD_MAX_BYTES)
                is ImageValidationResult.Valid
        )
        assertTrue(
            ImageFormatValidator.validatePayloadSize(ImageFormatValidator.HARD_MAX_BYTES + 1)
                is ImageValidationResult.Invalid
        )
    }
}
