package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TextileAiRepository"
private const val AI_TIMEOUT_MS = 60_000L

class TextileAiRepository {

  private val imageGenModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-nano-banana-2.1",
      generationConfig =
        generationConfig {
          responseModalities = listOf(ResponseModality.IMAGE)
        },
    )
  }

  private val knitwearSeparationSchema =
    Schema.obj(
      properties =
        mapOf(
          "designSummary" to
            Schema.string(
              description =
                "Краткое описание сгенерированного трикотажного принта и расположения элементов на русском языке"
            ),
          "pantoneSwatches" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "elementName" to
                        Schema.string(
                          description = "Элемент дизайна (например: Фон, Треугольники, Контур)"
                        ),
                      "pantoneCode" to
                        Schema.string(
                          description = "Код цвета Pantone TCX, например: PANTONE 13-0859 TCX"
                        ),
                      "pantoneName" to
                        Schema.string(
                          description = "Официальное название цвета по Pantone, например: Lemon Chrome"
                        ),
                      "russianColorName" to
                        Schema.string(
                          description = "Краткое название цвета на русском, например: Жёлтый или Белый"
                        ),
                      "hex" to
                        Schema.string(
                          description = "HEX-код оттенка в формате #RRGGBB"
                        ),
                      "sharePercent" to
                        Schema.integer(
                          description = "Примерная доля цвета в дизайне от 1 до 100"
                        ),
                    )
                ),
              description = "Разделённые цвета дизайна по палитре Pantone TCX (от 2 до 6 цветов)",
            ),
        )
    )

  private val knitwearSeparationModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = knitwearSeparationSchema
        },
    )
  }

  private val colorAnalysisSchema =
    Schema.obj(
      properties =
        mapOf(
          "overallDescription" to
            Schema.string(
              description =
                "Понятное описание дизайна на русском, например: На белом фоне расположены жёлтые треугольники"
            ),
          "backgroundSwatch" to
            Schema.obj(
              properties =
                mapOf(
                  "elementName" to Schema.string(description = "Всегда 'Фон'"),
                  "pantoneCode" to
                    Schema.string(
                      description = "Код Pantone TCX фона, например: PANTONE 11-0601 TCX"
                    ),
                  "pantoneName" to
                    Schema.string(
                      description = "Официальное название Pantone фона, например: Bright White"
                    ),
                  "russianColorName" to
                    Schema.string(
                      description = "Название цвета фона на русском, например: Белый"
                    ),
                  "hex" to Schema.string(description = "HEX-код фона в формате #RRGGBB"),
                  "sharePercent" to Schema.integer(description = "Примерная доля фона в %"),
                ),
              description = "Цвет основного фона дизайна",
            ),
          "elementSwatches" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "elementName" to
                        Schema.string(
                          description =
                            "Название детали/узора (например: Треугольники, Полосы, Листья)"
                        ),
                      "pantoneCode" to
                        Schema.string(
                          description = "Код цвета Pantone TCX, например: PANTONE 13-0859 TCX"
                        ),
                      "pantoneName" to
                        Schema.string(
                          description = "Официальное название Pantone, например: Lemon Chrome"
                        ),
                      "russianColorName" to
                        Schema.string(
                          description = "Название цвета на русском, например: Жёлтый"
                        ),
                      "hex" to Schema.string(description = "HEX-код оттенка в формате #RRGGBB"),
                      "sharePercent" to Schema.integer(description = "Примерная доля элемента в %"),
                    )
                ),
              description = "Цвета всех узоров и элементов поверх фона по Pantone TCX",
            ),
        )
    )

  private val colorAnalysisModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = colorAnalysisSchema
        },
    )
  }

  suspend fun generateKnitwearPatternBitmap(
    theme: String,
    dimensions: String,
    layoutNotes: String,
  ): Bitmap {
    val prompt = buildString {
      append("Flat top-down seamless knitted fabric textile pattern design for garment production. ")
      append("Subtle realistic knitwear jersey stitch texture, clean flat vector-like textile print with crisp well-separated solid spot colors suitable for Pantone color separation, no shadows, no garment mockup, no mannequin, no text or labels. ")
      append("Theme: $theme. ")
      if (dimensions.isNotBlank()) {
        append("Approximate scale and dimensions: $dimensions. ")
      }
      if (layoutNotes.isNotBlank()) {
        append("Detail placement and layout: $layoutNotes.")
      }
    }

    val response = withTimeout(AI_TIMEOUT_MS) { imageGenModel.generateContent(prompt) }
    val imagePart =
      response.candidates
        .firstOrNull()
        ?.content
        ?.parts
        ?.filterIsInstance<ImagePart>()
        ?.firstOrNull()

    return imagePart?.image ?: throw IllegalStateException("Модель не вернула изображение дизайна.")
  }

  suspend fun extractKnitwearPantoneSwatches(
    bitmap: Bitmap,
    theme: String,
    dimensions: String,
    layoutNotes: String,
  ): Pair<String, List<PantoneSwatch>> {
    val prompt =
      """
      Ты — технолог-колорист трикотажного производства и эксперт по текстильной палитре Pantone TCX (Fashion, Home + Interiors).
      Проанализируй сгенерированный дизайн трикотажа и выполни точное цветоделение по Pantone TCX.
      Контекст: тема «$theme», размеры «$dimensions», расположение деталей «$layoutNotes».
      Выдели от 2 до 6 основных цветов (включая фон и каждый цветной элемент узора).
      Для каждого цвета укажи:
      - elementName (роль в рисунке на русском, например: Фон, Основные треугольники, Акцентные полосы)
      - pantoneCode (точное обозначение PANTONE XX-XXXX TCX)
      - pantoneName (официальное английское название Pantone, например Lemon Chrome, Bright White)
      - russianColorName (понятное название цвета на русском, например Жёлтый, Белый)
      - hex (точный #RRGGBB с изображения)
      - sharePercent (примерная доля площади в %)
      """
        .trimIndent()

    val response =
      withTimeout(AI_TIMEOUT_MS) {
        knitwearSeparationModel.generateContent(
          content {
            image(bitmap)
            text(prompt)
          }
        )
      }

    val jsonText =
      response.text ?: throw IllegalStateException("Не удалось получить цветоделение Pantone.")
    Log.d(TAG, "Knitwear Pantone JSON: $jsonText")
    val json = JSONObject(jsonText)
    val summary = json.optString("designSummary", "")
    val swatches = parseSwatchesArray(json.getJSONArray("pantoneSwatches"))
    return summary to swatches
  }

  suspend fun analyzeImagePantoneColors(bitmap: Bitmap): ColorAnalysisResult {
    val prompt =
      """
      Ты — эксперт-колорист по текстильной палитре Pantone TCX (Fashion, Home + Interiors).
      Проанализируй фотографию ткани, трикотажа или принта.
      Определи основной фон и все цветовые элементы/узоры поверх фона.
      Например, если на белом фоне жёлтые треугольники:
      - backgroundSwatch: elementName="Фон", russianColorName="Белый", pantoneCode="PANTONE 11-0601 TCX", pantoneName="Bright White".
      - elementSwatches: elementName="Треугольники", russianColorName="Жёлтый", pantoneCode="PANTONE 13-0859 TCX", pantoneName="Lemon Chrome" (подбери ближайший точный оттенок по фото!).
      Указывай точные названия Pantone (pantoneCode и pantoneName) и понятные названия элементов и цветов на русском.
      """
        .trimIndent()

    val response =
      withTimeout(AI_TIMEOUT_MS) {
        colorAnalysisModel.generateContent(
          content {
            image(bitmap)
            text(prompt)
          }
        )
      }

    val jsonText =
      response.text ?: throw IllegalStateException("Модель не вернула результат анализа цвета.")
    Log.d(TAG, "Color Analysis JSON: $jsonText")
    val json = JSONObject(jsonText)
    val description = json.optString("overallDescription", "")
    val bgSwatch = parseSwatchObject(json.getJSONObject("backgroundSwatch"))
    val elementSwatches = parseSwatchesArray(json.getJSONArray("elementSwatches"))
    return ColorAnalysisResult(
      overallDescription = description,
      backgroundSwatch = bgSwatch,
      elementSwatches = elementSwatches,
    )
  }

  private fun parseSwatchesArray(array: org.json.JSONArray): List<PantoneSwatch> {
    return (0 until array.length()).map { idx -> parseSwatchObject(array.getJSONObject(idx)) }
  }

  private fun parseSwatchObject(obj: JSONObject): PantoneSwatch {
    return PantoneSwatch(
      elementName = obj.optString("elementName", "Элемент"),
      pantoneCode = obj.optString("pantoneCode", "PANTONE"),
      pantoneName = obj.optString("pantoneName", ""),
      russianColorName = obj.optString("russianColorName", ""),
      hex = obj.optString("hex", "#BDB5AB"),
      sharePercent = obj.optInt("sharePercent", 0).coerceIn(0, 100),
    )
  }
}
