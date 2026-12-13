package com.example.ui.yield

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

data class FabricYieldResult(
  val widthMeters: Double,
  val gsm: Double,
  val gramsPerMeter: Double,
  val kgPerMeter: Double,
  val metersPerKg: Double,
)

object FabricYieldCalculator {
  private val ruSymbols =
    DecimalFormatSymbols(Locale.forLanguageTag("ru-RU")).apply {
      decimalSeparator = ','
      groupingSeparator = ' '
    }

  private val yieldFormat = DecimalFormat("#,##0.##", ruSymbols)
  private val kgPerMeterFormat = DecimalFormat("#,##0.###", ruSymbols)
  private val gramsFormat = DecimalFormat("#,##0.#", ruSymbols)
  private val inputFormat = DecimalFormat("0.##", ruSymbols)

  fun parseDecimal(raw: String): Double? {
    val normalized = raw.trim().replace(',', '.').replace(" ", "")
    if (normalized.isEmpty()) return null
    return normalized.toDoubleOrNull()
  }

  fun sanitizeDecimalInput(raw: String): String {
    val builder = StringBuilder()
    var hasSeparator = false
    for (ch in raw) {
      when {
        ch.isDigit() -> builder.append(ch)
        (ch == ',' || ch == '.') && !hasSeparator -> {
          if (builder.isEmpty()) {
            builder.append('0')
          }
          builder.append(',')
          hasSeparator = true
        }
      }
    }
    return builder.toString()
  }

  fun calculate(widthMeters: Double, gsm: Double): FabricYieldResult? {
    if (!widthMeters.isFinite() || !gsm.isFinite() || widthMeters <= 0.0 || gsm <= 0.0) {
      return null
    }
    val gramsPerMeter = widthMeters * gsm
    val kgPerMeter = gramsPerMeter / 1000.0
    val metersPerKg = 1000.0 / gramsPerMeter
    return FabricYieldResult(
      widthMeters = widthMeters,
      gsm = gsm,
      gramsPerMeter = gramsPerMeter,
      kgPerMeter = kgPerMeter,
      metersPerKg = metersPerKg,
    )
  }

  fun formatYield(metersPerKg: Double): String = yieldFormat.format(metersPerKg)

  fun formatKgPerMeter(kgPerMeter: Double): String = kgPerMeterFormat.format(kgPerMeter)

  fun formatGrams(grams: Double): String = gramsFormat.format(grams)

  fun formatInputNumber(value: Double): String = inputFormat.format(value)
}
