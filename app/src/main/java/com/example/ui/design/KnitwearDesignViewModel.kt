package com.example.ui.design

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.KnitwearDesignResult
import com.example.ai.TextileAiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "KnitwearDesignVM"

enum class DesignGenerationStage {
  GENERATING_IMAGE,
  EXTRACTING_PANTONE,
}

sealed interface DesignGenerationUiState {
  data object Idle : DesignGenerationUiState

  data class Loading(val stage: DesignGenerationStage) : DesignGenerationUiState

  data class Success(val result: KnitwearDesignResult) : DesignGenerationUiState

  data class Error(val message: String) : DesignGenerationUiState
}

@Immutable
data class KnitwearDesignFormState(
  val themeInput: String = "",
  val dimensionsInput: String = "",
  val layoutInput: String = "",
  val themeError: Boolean = false,
  val generationState: DesignGenerationUiState = DesignGenerationUiState.Idle,
)

class KnitwearDesignViewModel(
  private val repository: TextileAiRepository = TextileAiRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(KnitwearDesignFormState())
  val uiState: StateFlow<KnitwearDesignFormState> = _uiState.asStateFlow()

  val themePresets =
    listOf(
      "Геометрия и треугольники",
      "Скандинавский узор",
      "Ботаника и листья",
      "Детский принт со звёздами",
    )

  val dimensionPresets =
    listOf(
      "Раппорт 10×10 см",
      "Раппорт 15×15 см, ширина 180 см",
      "Крупный мотив 30×30 см",
    )

  fun onThemeChanged(value: String) {
    _uiState.update { it.copy(themeInput = value, themeError = false) }
  }

  fun onDimensionsChanged(value: String) {
    _uiState.update { it.copy(dimensionsInput = value) }
  }

  fun onLayoutChanged(value: String) {
    _uiState.update { it.copy(layoutInput = value) }
  }

  fun onThemePresetSelected(preset: String) {
    _uiState.update { it.copy(themeInput = preset, themeError = false) }
  }

  fun onDimensionPresetSelected(preset: String) {
    _uiState.update { it.copy(dimensionsInput = preset) }
  }

  fun onResetForm() {
    _uiState.update {
      KnitwearDesignFormState()
    }
  }

  fun generateDesign() {
    val current = _uiState.value
    val theme = current.themeInput.trim()
    if (theme.isEmpty()) {
      _uiState.update { it.copy(themeError = true) }
      return
    }
    if (current.generationState is DesignGenerationUiState.Loading) return

    val dimensions = current.dimensionsInput.trim()
    val layout = current.layoutInput.trim()

    viewModelScope.launch {
      _uiState.update {
        it.copy(generationState = DesignGenerationUiState.Loading(DesignGenerationStage.GENERATING_IMAGE))
      }
      try {
        val bitmap = repository.generateKnitwearPatternBitmap(theme, dimensions, layout)
        _uiState.update {
          it.copy(
            generationState = DesignGenerationUiState.Loading(DesignGenerationStage.EXTRACTING_PANTONE)
          )
        }
        val (summary, swatches) =
          repository.extractKnitwearPantoneSwatches(bitmap, theme, dimensions, layout)

        _uiState.update {
          it.copy(
            generationState =
              DesignGenerationUiState.Success(
                KnitwearDesignResult(
                  bitmap = bitmap,
                  theme = theme,
                  dimensions = dimensions,
                  layoutNotes = layout,
                  designSummary = summary,
                  pantoneSwatches = swatches,
                )
              )
          )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Design generation timed out", e)
        _uiState.update {
          it.copy(
            generationState =
              DesignGenerationUiState.Error(
                "Превышено время ожидания (60 сек). Попробуйте ещё раз."
              )
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Design generation failed", e)
        _uiState.update {
          it.copy(
            generationState =
              DesignGenerationUiState.Error(
                e.localizedMessage ?: "Не удалось создать дизайн. Проверьте подключение и попробуйте снова."
              )
          )
        }
      }
    }
  }
}
