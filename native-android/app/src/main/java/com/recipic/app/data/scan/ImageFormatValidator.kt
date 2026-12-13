package com.recipic.app.data.scan

import kotlin.math.max
import kotlin.math.roundToInt

enum class SupportedImageMime(
    val mimeType: String,
    val extension: String,
) {
    JPEG("image/jpeg", "jpg"),
    PNG("image/png", "png"),
    WEBP("image/webp", "webp");

    companion object {
        fun fromMimeType(raw: String?): SupportedImageMime? =
            entries.firstOrNull { it.mimeType.equals(raw?.trim(), ignoreCase = true) }
    }
}

sealed class ImageValidationResult {
    data object Valid : ImageValidationResult()
    data class Invalid(val reason: String) : ImageValidationResult()
}

/**
 * Pure JVM-testable image validation and sizing rules matching the Recipic Express backend
 * (`backend/src/controllers/apiController.ts`).
 */
object ImageFormatValidator {
    const val MAX_LONGEST_EDGE = 1536
    const val FALLBACK_LONGEST_EDGE = 1024
    const val TARGET_MAX_BYTES = 1_500_000 // ~1.5 MB preferred payload ceiling
    const val HARD_MAX_BYTES = 5 * 1024 * 1024 // 5 MB backend decoded limit
    const val MIN_VALID_BYTES = 128

    /**
     * Inspects actual file header magic bytes instead of trusting filename extensions.
     * Supports JPEG (FF D8 FF), PNG (89 50 4E 47 0D 0A 1A 0A), and WebP (RIFF....WEBP).
     */
    fun detectMimeFromHeaderBytes(bytes: ByteArray): SupportedImageMime? {
        if (bytes.size < 12) return null

        // JPEG: FF D8 FF
        if (
            (bytes[0].toInt() and 0xFF) == 0xFF &&
            (bytes[1].toInt() and 0xFF) == 0xD8 &&
            (bytes[2].toInt() and 0xFF) == 0xFF
        ) {
            return SupportedImageMime.JPEG
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (
            (bytes[0].toInt() and 0xFF) == 0x89 &&
            (bytes[1].toInt() and 0xFF) == 0x50 &&
            (bytes[2].toInt() and 0xFF) == 0x4E &&
            (bytes[3].toInt() and 0xFF) == 0x47 &&
            (bytes[4].toInt() and 0xFF) == 0x0D &&
            (bytes[5].toInt() and 0xFF) == 0x0A &&
            (bytes[6].toInt() and 0xFF) == 0x1A &&
            (bytes[7].toInt() and 0xFF) == 0x0A
        ) {
            return SupportedImageMime.PNG
        }

        // WebP: "RIFF" at 0..3 and "WEBP" at 8..11
        val isRiff =
            bytes[0].toInt().toChar() == 'R' &&
                bytes[1].toInt().toChar() == 'I' &&
                bytes[2].toInt().toChar() == 'F' &&
                bytes[3].toInt().toChar() == 'F'
        val isWebp =
            bytes[8].toInt().toChar() == 'W' &&
                bytes[9].toInt().toChar() == 'E' &&
                bytes[10].toInt().toChar() == 'B' &&
                bytes[11].toInt().toChar() == 'P'
        if (isRiff && isWebp) {
            return SupportedImageMime.WEBP
        }

        return null
    }

    /**
     * Computes scaled dimensions that preserve aspect ratio without upscaling smaller images.
     */
    fun calculateTargetDimensions(
        width: Int,
        height: Int,
        maxLongestEdge: Int = MAX_LONGEST_EDGE,
    ): Pair<Int, Int> {
        require(width > 0 && height > 0) { "Image dimensions must be positive." }
        require(maxLongestEdge > 0) { "maxLongestEdge must be positive." }

        val longest = max(width, height)
        if (longest <= maxLongestEdge) {
            return width to height
        }
        val scale = maxLongestEdge.toDouble() / longest.toDouble()
        val targetW = max(1, (width * scale).roundToInt())
        val targetH = max(1, (height * scale).roundToInt())
        return targetW to targetH
    }

    /**
     * Power-of-two BitmapFactory subsampling factor so very high-resolution camera captures
     * decode safely without excessive heap allocation.
     */
    fun calculateInSampleSize(
        width: Int,
        height: Int,
        maxLongestEdge: Int = MAX_LONGEST_EDGE,
    ): Int {
        if (width <= 0 || height <= 0 || maxLongestEdge <= 0) return 1
        var inSampleSize = 1
        val longest = max(width, height)
        while ((longest / (inSampleSize * 2)) >= maxLongestEdge) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    fun validatePayloadSize(byteCount: Int): ImageValidationResult = when {
        byteCount < MIN_VALID_BYTES -> ImageValidationResult.Invalid(
            "The selected photo is empty or corrupted."
        )
        byteCount > HARD_MAX_BYTES -> ImageValidationResult.Invalid(
            "This photo exceeds the 5 MB upload limit. Please select a smaller image."
        )
        else -> ImageValidationResult.Valid
    }
}
