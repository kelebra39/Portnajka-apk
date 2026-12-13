package com.example.ui.yield

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class SavedYieldEntry(
  val id: Long,
  val widthInput: String,
  val gsmInput: String,
  val result: FabricYieldResult,
)

@Immutable
data class FabricYieldUiState(
  val widthInput: String = "1,8",
  val gsmInput: String = "240",
  val widthError: Boolean = false,
  val gsmError: Boolean = false,
  val result: FabricYieldResult? = FabricYieldCalculator.calculate(1.8, 240.0),
  val history: List<SavedYieldEntry> = emptyList(),
)

class FabricYieldViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(FabricYieldUiState())
  val uiState: StateFlow<FabricYieldUiState> = _uiState.asStateFlow()

  private var nextEntryId = 1L

  val widthPresets = listOf("1,4", "1,5", "1,8", "2,0", "2,2")
  val gsmPresets = listOf("160", "180", "240", "320", "400")

  fun onWidthChanged(raw: String) {
    val sanitized = FabricYieldCalculator.sanitizeDecimalInput(raw)
    updateInputs(widthInput = sanitized, gsmInput = _uiState.value.gsmInput)
  }

  fun onGsmChanged(raw: String) {
    val sanitized = FabricYieldCalculator.sanitizeDecimalInput(raw)
    updateInputs(widthInput = _uiState.value.widthInput, gsmInput = sanitized)
  }

  fun onWidthPresetSelected(preset: String) {
    updateInputs(widthInput = preset, gsmInput = _uiState.value.gsmInput)
  }

  fun onGsmPresetSelected(preset: String) {
    updateInputs(widthInput = _uiState.value.widthInput, gsmInput = preset)
  }

  fun onClearWidth() {
    updateInputs(widthInput = "", gsmInput = _uiState.value.gsmInput)
  }

  fun onClearGsm() {
    updateInputs(widthInput = _uiState.value.widthInput, gsmInput = "")
  }

  fun onResetAll() {
    updateInputs(widthInput = "", gsmInput = "")
  }

  fun onSaveCurrentCalculation(): Boolean {
    val state = _uiState.value
    val result = state.result ?: return false
    val alreadyTop =
      state.history.firstOrNull()?.let { top ->
        top.result.widthMeters == result.widthMeters && top.result.gsm == result.gsm
      } ?: false
    if (alreadyTop) return false

    val entry =
      SavedYieldEntry(
        id = nextEntryId++,
        widthInput = FabricYieldCalculator.formatInputNumber(result.widthMeters),
        gsmInput = FabricYieldCalculator.formatInputNumber(result.gsm),
        result = result,
      )
    _uiState.update { current ->
      current.copy(history = (listOf(entry) + current.history).take(20))
    }
    return true
  }

  fun onRestoreHistoryEntry(entry: SavedYieldEntry) {
    updateInputs(widthInput = entry.widthInput, gsmInput = entry.gsmInput)
  }

  fun onDeleteHistoryEntry(id: Long) {
    _uiState.update { current ->
      current.copy(history = current.history.filterNot { it.id == id })
    }
  }

  fun onClearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  private fun updateInputs(widthInput: String, gsmInput: String) {
    val width = FabricYieldCalculator.parseDecimal(widthInput)
    val gsm = FabricYieldCalculator.parseDecimal(gsmInput)

    val widthError = widthInput.isNotEmpty() && (width == null || width <= 0.0)
    val gsmError = gsmInput.isNotEmpty() && (gsm == null || gsm <= 0.0)

    val result =
      if (width != null && gsm != null && !widthError && !gsmError) {
        FabricYieldCalculator.calculate(width, gsm)
      } else {
        null
      }

    _uiState.update { current ->
      current.copy(
        widthInput = widthInput,
        gsmInput = gsmInput,
        widthError = widthError,
        gsmError = gsmError,
        result = result,
      )
    }
  }
}
