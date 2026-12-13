package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageBitmapUtils {
  private const val MAX_DIMENSION_PX = 1024

  suspend fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap =
    withContext(Dispatchers.IO) {
      val bitmap =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          val source = ImageDecoder.createSource(context.contentResolver, uri)
          ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val longest = max(width, height)
            if (longest > MAX_DIMENSION_PX) {
              val scale = MAX_DIMENSION_PX.toFloat() / longest.toFloat()
              decoder.setTargetSize(
                (width * scale).roundToInt().coerceAtLeast(1),
                (height * scale).roundToInt().coerceAtLeast(1),
              )
            }
          }
        } else {
          decodeWithBitmapFactory(context, uri)
        }
      ensureSoftwareArgbBitmap(bitmap)
    }

  private fun decodeWithBitmapFactory(context: Context, uri: Uri): Bitmap {
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOpts)
    }
    var sampleSize = 1
    val longest = max(boundsOpts.outWidth, boundsOpts.outHeight)
    while (longest / sampleSize > MAX_DIMENSION_PX) {
      sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded =
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)
      } ?: error("Не удалось прочитать изображение")

    val currentLongest = max(decoded.width, decoded.height)
    return if (currentLongest > MAX_DIMENSION_PX) {
      val scale = MAX_DIMENSION_PX.toFloat() / currentLongest.toFloat()
      val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
      val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
      Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
        if (it !== decoded) decoded.recycle()
      }
    } else {
      decoded
    }
  }

  private fun ensureSoftwareArgbBitmap(source: Bitmap): Bitmap {
    return if (source.config == Bitmap.Config.ARGB_8888) {
      source
    } else {
      source.copy(Bitmap.Config.ARGB_8888, false)
    }
  }

  fun createTempCameraFile(context: Context): File {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    return File(dir, "capture_${System.currentTimeMillis()}.jpg")
  }
}
