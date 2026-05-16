package com.example.weathersnap.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ImageUtils {

    data class CompressionResult(
        val compressedFile: File,
        val originalSize: Long,
        val compressedSize: Long
    )

    fun compressImage(
        context: Context,
        sourceFile: File,
        quality: Int = 60
    ): CompressionResult {
        val originalSize = sourceFile.length()

        val bitmap = BitmapFactory.decodeFile(sourceFile.absolutePath)
            ?: throw IllegalArgumentException("Cannot decode image file")

        val outputFile = File(
            context.cacheDir,
            "compressed_${System.currentTimeMillis()}.jpg"
        )

        FileOutputStream(outputFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        bitmap.recycle()

        return CompressionResult(
            compressedFile = outputFile,
            originalSize = originalSize,
            compressedSize = outputFile.length()
        )
    }

    fun formatFileSize(sizeBytes: Long): String {
        return when {
            sizeBytes < 1024 -> "$sizeBytes B"
            sizeBytes < 1024 * 1024 -> "${"%.1f".format(sizeBytes / 1024.0)} KB"
            else -> "${"%.2f".format(sizeBytes / (1024.0 * 1024.0))} MB"
        }
    }

    fun createTempImageFile(context: Context): File {
        val timeStamp = System.currentTimeMillis()
        return File(context.cacheDir, "photo_$timeStamp.jpg")
    }

    fun deleteTempFile(path: String) {
        try {
            File(path).delete()
        } catch (_: Exception) {}
    }
}
