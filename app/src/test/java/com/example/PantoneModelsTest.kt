package com.example

import androidx.compose.ui.graphics.Color
import com.example.ai.PantoneSwatch
import com.example.ai.parseHexColor
import org.junit.Assert.assertEquals
import org.junit.Test

class PantoneModelsTest {
  @Test
  fun parseHexColor_parsesSixDigitHexCorrectly() {
    assertEquals(Color(0xFFF3D03E), parseHexColor("#F3D03E"))
    assertEquals(Color(0xFFFFFFFF), parseHexColor("FFFFFF"))
  }

  @Test
  fun parseHexColor_fallsBackGracefullyOnMalformedHex() {
    assertEquals(Color(0xFFBDB5AB), parseHexColor("invalid"))
    assertEquals(Color(0xFFBDB5AB), parseHexColor("#123"))
  }

  @Test
  fun swatch_exposesParsedColor() {
    val swatch =
      PantoneSwatch(
        elementName = "Треугольники",
        pantoneCode = "PANTONE 13-0859 TCX",
        pantoneName = "Lemon Chrome",
        russianColorName = "Жёлтый",
        hex = "#F3D03E",
        sharePercent = 35,
      )
    assertEquals(Color(0xFFF3D03E), swatch.colorOrDefault)
  }
}
