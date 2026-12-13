package com.recipic.app.data.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import kotlin.math.max

data class PersistedScanPhoto(
    val localFilePath: String,
    val fileUriString: String,
    val originalMimeType: SupportedImageMime,
    val originalBytes: Long,
    val persistMs: Long,
)

data class PreparedRecognitionImage(
    val base64: String,
    val mimeType: SupportedImageMime,
    val originalWidth: Int,
    val originalHeight: Int,
    val processedWidth: Int,
    val processedHeight: Int,
    val originalBytes: Int,
    val processedBytes: Int,
    val decodeMs: Long,
    val resizeCompressMs: Long,
    val encodeMs: Long,
)

/**
 * Handles safe off-main-thread reading, magic-byte validation, EXIF orientation correction,
 * aspect-ratio resizing (<= 1536px), adaptive JPEG compression (target <= 1.5 MB),
 * and app-private file storage for captured or picked food photographs.
 *
 * Base64 image data is never logged.
 */
class ImagePreprocessor(
    private val context: Context,
) {
    private val appContext = context.applicationContext

    private val scansDir: File
        get() = File(appContext.filesDir, SCANS_FOLDER).apply { mkdirs() }

    private val tempCameraDir: File
        get() = File(appContext.cacheDir, CAMERA_TMP_FOLDER).apply { mkdirs() }

    fun createTempCameraFile(scanId: String): File =
        File(tempCameraDir, "capture_${scanId}_${System.currentTimeMillis()}.jpg")

    /**
     * Validates actual magic bytes from [sourceUri] and stores a persistent copy inside
     * app-private storage so Scan History thumbnails survive restarts and picker permission expiry.
     */
    suspend fun persistScanPhoto(
        sourceUri: Uri,
        scanId: String,
        deleteSourceIfTemp: Boolean = false,
    ): PersistedScanPhoto = withContext(Dispatchers.IO) {
        val t0 = System.currentTimeMillis()
        val rawBytes = readBytesFromUri(sourceUri)
        if (rawBytes.size < ImageFormatValidator.MIN_VALID_BYTES) {
            throw ScanImageException(
                "The selected photo appears empty or corrupted. Please choose another image."
            )
        }
        val detectedMime = ImageFormatValidator.detectMimeFromHeaderBytes(rawBytes)
            ?: throw ScanImageException(
                "Unsupported image format. Please choose a valid JPEG, PNG, or WebP photograph."
            )

        // Verify the image header can actually be decoded as a bitmap
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
            throw ScanImageException(
                "This file could not be read as a photograph. Please choose another image."
            )
        }

        val safeScanId = scanId.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val destFile = File(scansDir, "${safeScanId}.${detectedMime.extension}")

        // Avoid copying over itself if the URI already points to our persisted destination
        val sourcePath = if (sourceUri.scheme == "file") sourceUri.path else null
        if (sourcePath == null || File(sourcePath).canonicalPath != destFile.canonicalPath) {
            destFile.outputStream().use { out ->
                out.write(rawBytes)
                out.flush()
            }
        }

        if (deleteSourceIfTemp && sourcePath != null) {
            val srcFile = File(sourcePath)
            if (srcFile.canonicalPath.startsWith(tempCameraDir.canonicalPath)) {
                runCatching { srcFile.delete() }
            }
        }

        val elapsed = System.currentTimeMillis() - t0
        Log.d(
            TAG,
            "Persisted scan photo scanId=$scanId mime=${detectedMime.mimeType} bytes=${destFile.length()} (${elapsed}ms)"
        )

        PersistedScanPhoto(
            localFilePath = destFile.absolutePath,
            fileUriString = Uri.fromFile(destFile).toString(),
            originalMimeType = detectedMime,
            originalBytes = destFile.length(),
            persistMs = elapsed,
        )
    }

    /**
     * Reads the persisted scan photograph, applies EXIF orientation correction, resizes to
     * <= 1536px longest edge, compresses adaptively to <= 1.5 MB where quality permits,
     * and encodes base64 without newlines for `POST /api/food/recognize`.
     */
    suspend fun prepareForRecognition(imageUriOrPath: String): PreparedRecognitionImage =
        withContext(Dispatchers.IO) {
            val tDecodeStart = System.currentTimeMillis()
            val rawBytes = readBytesFromStringRef(imageUriOrPath)
            if (rawBytes.size < ImageFormatValidator.MIN_VALID_BYTES) {
                throw ScanImageException("The selected photo could not be read. Please choose another image.")
            }

            val detectedMime = ImageFormatValidator.detectMimeFromHeaderBytes(rawBytes)
                ?: throw ScanImageException(
                    "Unsupported image format. Please choose a valid JPEG, PNG, or WebP photograph."
                )

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
            val rawW = boundsOpts.outWidth
            val rawH = boundsOpts.outHeight
            if (rawW <= 0 || rawH <= 0) {
                throw ScanImageException("Could not decode the selected photo. Please try another image.")
            }

            val exifOrientation = readExifOrientation(rawBytes)
            val sampleSize = ImageFormatValidator.calculateInSampleSize(
                width = rawW,
                height = rawH,
                maxLongestEdge = ImageFormatValidator.MAX_LONGEST_EDGE,
            )

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: throw ScanImageException("Could not decode the selected photo. Please try another image.")
            val decodeMs = System.currentTimeMillis() - tDecodeStart

            val tResizeStart = System.currentTimeMillis()
            var oriented: Bitmap = applyExifOrientation(decoded, exifOrientation)
            if (oriented !== decoded) {
                decoded.recycle()
            }

            // Ensure primary max longest edge <= 1536px while keeping aspect ratio
            val (targetW, targetH) = ImageFormatValidator.calculateTargetDimensions(
                width = oriented.width,
                height = oriented.height,
                maxLongestEdge = ImageFormatValidator.MAX_LONGEST_EDGE,
            )
            if (targetW != oriented.width || targetH != oriented.height) {
                val scaled = Bitmap.createScaledBitmap(oriented, targetW, targetH, true)
                if (scaled !== oriented) {
                    oriented.recycle()
                    oriented = scaled
                }
            }

            var finalWidth = oriented.width
            var finalHeight = oriented.height
            var outputBytes = compressAdaptiveJpeg(oriented, qualities = intArrayOf(86, 78, 68))

            // Secondary pass at 1024px if still above target 1.5 MB
            if (outputBytes.size > ImageFormatValidator.TARGET_MAX_BYTES) {
                val (fallbackW, fallbackH) = ImageFormatValidator.calculateTargetDimensions(
                    width = oriented.width,
                    height = oriented.height,
                    maxLongestEdge = ImageFormatValidator.FALLBACK_LONGEST_EDGE,
                )
                val smaller = if (fallbackW != oriented.width || fallbackH != oriented.height) {
                    Bitmap.createScaledBitmap(oriented, fallbackW, fallbackH, true)
                } else {
                    oriented
                }
                finalWidth = smaller.width
                finalHeight = smaller.height
                outputBytes = compressAdaptiveJpeg(smaller, qualities = intArrayOf(72, 62, 54))
                if (smaller !== oriented) {
                    smaller.recycle()
                }
            }

            oriented.recycle()
            val resizeCompressMs = System.currentTimeMillis() - tResizeStart

            val validation = ImageFormatValidator.validatePayloadSize(outputBytes.size)
            if (validation is ImageValidationResult.Invalid) {
                throw ScanImageException(validation.reason)
            }

            val tEncodeStart = System.currentTimeMillis()
            val base64 = Base64.encodeToString(outputBytes, Base64.NO_WRAP)
            val encodeMs = System.currentTimeMillis() - tEncodeStart

            Log.d(
                TAG,
                "Prepared recognition image orig=${rawW}x${rawH} (${rawBytes.size}B, ${detectedMime.mimeType}) " +
                    "-> ${finalWidth}x${finalHeight} (${outputBytes.size}B, image/jpeg) " +
                    "decode=${decodeMs}ms resizeCompress=${resizeCompressMs}ms encode=${encodeMs}ms"
            )

            PreparedRecognitionImage(
                base64 = base64,
                mimeType = SupportedImageMime.JPEG,
                originalWidth = rawW,
                originalHeight = rawH,
                processedWidth = finalWidth,
                processedHeight = finalHeight,
                originalBytes = rawBytes.size,
                processedBytes = outputBytes.size,
                decodeMs = decodeMs,
                resizeCompressMs = resizeCompressMs,
                encodeMs = encodeMs,
            )
        }

    fun deleteFileIfManaged(imageUriOrPath: String?) {
        if (imageUriOrPath.isNullOrBlank()) return
        runCatching {
            val file = resolveFile(imageUriOrPath) ?: return
            val canonical = file.canonicalPath
            val isManaged = canonical.startsWith(scansDir.canonicalPath) ||
                canonical.startsWith(tempCameraDir.canonicalPath)
            if (isManaged && file.exists()) {
                file.delete()
            }
        }
    }

    fun cleanupStaleTempFiles(maxAgeMs: Long = 30 * 60 * 1000L) {
        runCatching {
            val cutoff = System.currentTimeMillis() - maxAgeMs
            tempCameraDir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) {
                    file.delete()
                }
            }
        }
    }

    private fun compressAdaptiveJpeg(bitmap: Bitmap, qualities: IntArray): ByteArray {
        var best = ByteArray(0)
        for (q in qualities) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
            best = out.toByteArray()
            if (best.size <= ImageFormatValidator.TARGET_MAX_BYTES) {
                return best
            }
        }
        return best
    }

    private fun readExifOrientation(bytes: ByteArray): Int = runCatching {
        ByteArrayInputStream(bytes).use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private fun readBytesFromStringRef(ref: String): ByteArray {
        val parsed = Uri.parse(ref)
        return if (parsed.scheme.isNullOrBlank()) {
            FileInputStream(File(ref)).use { readBoundedBytes(it) }
        } else {
            readBytesFromUri(parsed)
        }
    }

    private fun readBytesFromUri(uri: Uri): ByteArray {
        val stream = when (uri.scheme?.lowercase()) {
            "file" -> uri.path?.let { FileInputStream(File(it)) }
            else -> appContext.contentResolver.openInputStream(uri)
        } ?: throw ScanImageException("Could not open the selected photo. Please choose another image.")

        return stream.use { readBoundedBytes(it) }
    }

    private fun readBoundedBytes(input: InputStream): ByteArray {
        val maxReadBytes = 25 * 1024 * 1024 // Guard against huge non-image files (25 MB raw read cap)
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxReadBytes) {
                throw ScanImageException(
                    "This image file is too large to process. Please choose a smaller photograph."
                )
            }
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun resolveFile(uriOrPath: String): File? {
        val parsed = Uri.parse(uriOrPath)
        return when {
            parsed.scheme.isNullOrBlank() -> File(uriOrPath)
            parsed.scheme.equals("file", ignoreCase = true) -> parsed.path?.let { File(it) }
            else -> null
        }
    }

    companion object {
        private const val TAG = "RecipicImagePrep"
        private const val SCANS_FOLDER = "recipic_scans"
        private const val CAMERA_TMP_FOLDER = "camera_tmp"
    }
}
