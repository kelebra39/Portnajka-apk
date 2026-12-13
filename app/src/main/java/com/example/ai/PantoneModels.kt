package com.example.ai

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class PantoneSwatch(
  val elementName: String,
  val pantoneCode: String,
  val pantoneName: String,
  val russianColorName: String,
  val hex: String,
  val sharePercent: Int,
) {
  val colorOrDefault: Color
    get() = parseHexColor(hex)
}

@Immutable
data class KnitwearDesignResult(
  val bitmap: android.graphics.Bitmap,
  val theme: String,
  val dimensions: String,
  val layoutNotes: String,
  val designSummary: String,
  val pantoneSwatches: List<PantoneSwatch>,
)

@Immutable
data class ColorAnalysisResult(
  val overallDescription: String,
  val backgroundSwatch: PantoneSwatch,
  val elementSwatches: List<PantoneSwatch>,
)

fun parseHexColor(rawHex: String): Color {
  val cleaned = rawHex.trim().removePrefix("#")
  val value = cleaned.toLongOrNull(16) ?: return Color(0xFFBDB5AB)
  return when (cleaned.length) {
    6 -> Color(0xFF000000L or value)
    8 -> Color(value)
    else -> Color(0xFFBDB5AB)
  }
}
