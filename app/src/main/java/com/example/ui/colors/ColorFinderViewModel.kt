package com.example.ui.colors

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ColorAnalysisResult
import com.example.ai.ImageBitmapUtils
import com.example.ai.TextileAiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ColorFinderVM"

sealed interface ColorAnalysisUiState {
  data object Idle : ColorAnalysisUiState

  data object Loading : ColorAnalysisUiState

  data class Success(val result: ColorAnalysisResult) : ColorAnalysisUiState

  data class Error(val message: String) : ColorAnalysisUiState
}

@Immutable
data class ColorFinderScreenState(
  val selectedBitmap: Bitmap? = null,
  val cameraPermissionDenied: Boolean = false,
  val analysisState: ColorAnalysisUiState = ColorAnalysisUiState.Idle,
)

class ColorFinderViewModel(
  private val repository: TextileAiRepository = TextileAiRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(ColorFinderScreenState())
  val uiState: StateFlow<ColorFinderScreenState> = _uiState.asStateFlow()

  var pendingCameraUri: Uri? = null

  fun onCameraPermissionDenied() {
    _uiState.update { it.copy(cameraPermissionDenied = true) }
  }

  fun onCameraPermissionGranted() {
    _uiState.update { it.copy(cameraPermissionDenied = false) }
  }

  fun onImageUriSelected(context: Context, uri: Uri) {
    val appContext = context.applicationContext
    viewModelScope.launch {
      _uiState.update {
        it.copy(cameraPermissionDenied = false, analysisState = ColorAnalysisUiState.Loading)
      }
      try {
        val bitmap = ImageBitmapUtils.decodeScaledBitmap(appContext, uri)
        _uiState.update { it.copy(selectedBitmap = bitmap) }
        analyzeBitmapInternal(bitmap)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to decode image uri", e)
        _uiState.update {
          it.copy(
            analysisState =
              ColorAnalysisUiState.Error(
                e.localizedMessage ?: "Не удалось загрузить выбранное изображение."
              )
          )
        }
      }
    }
  }

  fun retryAnalysis() {
    val bitmap = _uiState.value.selectedBitmap ?: return
    if (_uiState.value.analysisState is ColorAnalysisUiState.Loading) return
    viewModelScope.launch {
      _uiState.update { it.copy(analysisState = ColorAnalysisUiState.Loading) }
      analyzeBitmapInternal(bitmap)
    }
  }

  private suspend fun analyzeBitmapInternal(bitmap: Bitmap) {
    try {
      val result = repository.analyzeImagePantoneColors(bitmap)
      _uiState.update { it.copy(analysisState = ColorAnalysisUiState.Success(result)) }
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Color analysis timed out", e)
      _uiState.update {
        it.copy(
          analysisState =
            ColorAnalysisUiState.Error(
              "Превышено время ожидания (60 сек). Попробуйте ещё раз."
            )
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Color analysis failed", e)
      _uiState.update {
        it.copy(
          analysisState =
            ColorAnalysisUiState.Error(
              e.localizedMessage ?: "Не удалось проанализировать цвета на изображении."
            )
        )
      }
    }
  }
}
