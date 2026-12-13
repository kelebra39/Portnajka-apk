package com.example.ui.yield

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R

@Composable
fun FabricYieldScreen(
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: FabricYieldViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val savedMessage = stringResource(R.string.saved_snackbar)
  val copiedMessage = stringResource(R.string.copied_snackbar)

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 720.dp
    val scrollState = rememberScrollState()

    val handleSave = {
      val added = viewModel.onSaveCurrentCalculation()
      if (added) {
        onShowMessage(savedMessage)
      }
    }

    val handleCopy: (FabricYieldResult) -> Unit = { result ->
      copyResultToClipboard(context, result)
      onShowMessage(copiedMessage)
    }

    if (isWide) {
      Row(
        modifier =
          Modifier.widthIn(max = 1080.dp)
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          AtelierHeaderBanner()
          FabricParametersCard(
            uiState = uiState,
            widthPresets = viewModel.widthPresets,
            gsmPresets = viewModel.gsmPresets,
            onWidthChanged = viewModel::onWidthChanged,
            onGsmChanged = viewModel::onGsmChanged,
            onWidthPresetSelected = viewModel::onWidthPresetSelected,
            onGsmPresetSelected = viewModel::onGsmPresetSelected,
            onClearWidth = viewModel::onClearWidth,
            onClearGsm = viewModel::onClearGsm,
            onResetAll = viewModel::onResetAll,
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          FabricYieldResultCard(
            result = uiState.result,
            onSaveClick = handleSave,
            onCopyClick = handleCopy,
          )
          SavedHistorySection(
            history = uiState.history,
            onRestoreEntry = viewModel::onRestoreHistoryEntry,
            onDeleteEntry = viewModel::onDeleteHistoryEntry,
            onClearHistory = viewModel::onClearHistory,
          )
        }
      }
    } else {
      Column(
        modifier =
          Modifier.widthIn(max = 600.dp)
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        AtelierHeaderBanner()
        FabricParametersCard(
          uiState = uiState,
          widthPresets = viewModel.widthPresets,
          gsmPresets = viewModel.gsmPresets,
          onWidthChanged = viewModel::onWidthChanged,
          onGsmChanged = viewModel::onGsmChanged,
          onWidthPresetSelected = viewModel::onWidthPresetSelected,
          onGsmPresetSelected = viewModel::onGsmPresetSelected,
          onClearWidth = viewModel::onClearWidth,
          onClearGsm = viewModel::onClearGsm,
          onResetAll = viewModel::onResetAll,
        )
        FabricYieldResultCard(
          result = uiState.result,
          onSaveClick = handleSave,
          onCopyClick = handleCopy,
        )
        SavedHistorySection(
          history = uiState.history,
          onRestoreEntry = viewModel::onRestoreHistoryEntry,
          onDeleteEntry = viewModel::onDeleteHistoryEntry,
          onClearHistory = viewModel::onClearHistory,
        )
      }
    }
  }
}

private fun copyResultToClipboard(context: Context, result: FabricYieldResult) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  val w = FabricYieldCalculator.formatInputNumber(result.widthMeters)
  val gsm = FabricYieldCalculator.formatInputNumber(result.gsm)
  val yieldText = FabricYieldCalculator.formatYield(result.metersPerKg)
  val kgText = FabricYieldCalculator.formatKgPerMeter(result.kgPerMeter)
  val summary = "Портняжка: ширина $w м, граммаж $gsm г/м² → выход $yieldText м/кг ($kgText кг/м)"
  clipboard.setPrimaryClip(ClipData.newPlainText("Выход ткани", summary))
}
