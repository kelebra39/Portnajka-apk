package com.example.ui.design

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ai.KnitwearDesignResult
import com.example.ai.PantoneSwatch
import com.example.ui.components.PantoneSwatchCard

@Composable
fun KnitwearDesignScreen(
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: KnitwearDesignViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val swatchCopiedMsg = stringResource(R.string.pantone_copied_snackbar)
  val paletteCopiedMsg = stringResource(R.string.palette_copied_snackbar)

  val copySwatch: (PantoneSwatch) -> Unit = { swatch ->
    val text =
      "${swatch.elementName}: ${swatch.pantoneCode} ${swatch.pantoneName} (${swatch.russianColorName}, ${swatch.hex})"
    copyText(context, "Pantone", text)
    onShowMessage(swatchCopiedMsg)
  }

  val copyPalette: (KnitwearDesignResult) -> Unit = { result ->
    val summary =
      buildString {
        appendLine("Портняжка — Палитра дизайна: ${result.theme}")
        result.pantoneSwatches.forEach { s ->
          appendLine(
            "• ${s.elementName}: ${s.pantoneCode} ${s.pantoneName} (${s.russianColorName}) — ${s.sharePercent}%"
          )
        }
      }
        .trim()
    copyText(context, "Палитра Pantone", summary)
    onShowMessage(paletteCopiedMsg)
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 720.dp
    val scrollState = rememberScrollState()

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
          DesignHeaderBanner()
          DesignParametersForm(
            uiState = uiState,
            themePresets = viewModel.themePresets,
            dimensionPresets = viewModel.dimensionPresets,
            onThemeChanged = viewModel::onThemeChanged,
            onDimensionsChanged = viewModel::onDimensionsChanged,
            onLayoutChanged = viewModel::onLayoutChanged,
            onThemePresetSelected = viewModel::onThemePresetSelected,
            onDimensionPresetSelected = viewModel::onDimensionPresetSelected,
            onResetForm = viewModel::onResetForm,
            onGenerateClick = viewModel::generateDesign,
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          DesignOutputSection(
            generationState = uiState.generationState,
            onRetry = viewModel::generateDesign,
            onCopySwatch = copySwatch,
            onCopyPalette = copyPalette,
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
        DesignHeaderBanner()
        DesignParametersForm(
          uiState = uiState,
          themePresets = viewModel.themePresets,
          dimensionPresets = viewModel.dimensionPresets,
          onThemeChanged = viewModel::onThemeChanged,
          onDimensionsChanged = viewModel::onDimensionsChanged,
          onLayoutChanged = viewModel::onLayoutChanged,
          onThemePresetSelected = viewModel::onThemePresetSelected,
          onDimensionPresetSelected = viewModel::onDimensionPresetSelected,
          onResetForm = viewModel::onResetForm,
          onGenerateClick = viewModel::generateDesign,
        )
        DesignOutputSection(
          generationState = uiState.generationState,
          onRetry = viewModel::generateDesign,
          onCopySwatch = copySwatch,
          onCopyPalette = copyPalette,
        )
      }
    }
  }
}

@Composable
private fun DesignHeaderBanner() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.design_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
          text = stringResource(R.string.design_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
        )
      }
    }
  }
}

@Composable
private fun DesignParametersForm(
  uiState: KnitwearDesignFormState,
  themePresets: List<String>,
  dimensionPresets: List<String>,
  onThemeChanged: (String) -> Unit,
  onDimensionsChanged: (String) -> Unit,
  onLayoutChanged: (String) -> Unit,
  onThemePresetSelected: (String) -> Unit,
  onDimensionPresetSelected: (String) -> Unit,
  onResetForm: () -> Unit,
  onGenerateClick: () -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val isLoading = uiState.generationState is DesignGenerationUiState.Loading

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.design_params_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (
          uiState.themeInput.isNotEmpty() ||
            uiState.dimensionsInput.isNotEmpty() ||
            uiState.layoutInput.isNotEmpty()
        ) {
          TextButton(
            onClick = onResetForm,
            enabled = !isLoading,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("design_reset_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_reset))
          }
        }
      }

      // Theme field
      OutlinedTextField(
        value = uiState.themeInput,
        onValueChange = onThemeChanged,
        modifier = Modifier.fillMaxWidth().testTag("design_theme_input"),
        label = { Text(stringResource(R.string.label_design_theme)) },
        placeholder = { Text(stringResource(R.string.hint_design_theme)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          if (uiState.themeInput.isNotEmpty()) {
            IconButton(
              onClick = { onThemeChanged("") },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.action_clear),
              )
            }
          }
        },
        isError = uiState.themeError,
        supportingText =
          if (uiState.themeError) {
            { Text(stringResource(R.string.error_theme_required)) }
          } else {
            null
          },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        shape = MaterialTheme.shapes.small,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        themePresets.forEach { preset ->
          FilterChip(
            selected = uiState.themeInput == preset,
            onClick = { onThemePresetSelected(preset) },
            modifier = Modifier.minimumInteractiveComponentSize(),
            label = { Text(preset) },
          )
        }
      }

      // Approximate dimensions field
      OutlinedTextField(
        value = uiState.dimensionsInput,
        onValueChange = onDimensionsChanged,
        modifier = Modifier.fillMaxWidth().testTag("design_dimensions_input"),
        label = { Text(stringResource(R.string.label_design_dimensions)) },
        placeholder = { Text(stringResource(R.string.hint_design_dimensions)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.PhotoSizeSelectLarge,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        shape = MaterialTheme.shapes.small,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        dimensionPresets.forEach { preset ->
          FilterChip(
            selected = uiState.dimensionsInput == preset,
            onClick = { onDimensionPresetSelected(preset) },
            modifier = Modifier.minimumInteractiveComponentSize(),
            label = { Text(preset) },
          )
        }
      }

      // Detail placement / layout field
      OutlinedTextField(
        value = uiState.layoutInput,
        onValueChange = onLayoutChanged,
        modifier = Modifier.fillMaxWidth().testTag("design_layout_input"),
        label = { Text(stringResource(R.string.label_design_layout)) },
        placeholder = { Text(stringResource(R.string.hint_design_layout)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.DashboardCustomize,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
          )
        },
        minLines = 2,
        maxLines = 4,
        shape = MaterialTheme.shapes.small,
      )

      Button(
        onClick = {
          focusManager.clearFocus()
          onGenerateClick()
        },
        enabled = !isLoading,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("generate_design_button"),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.action_generate_design),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun DesignOutputSection(
  generationState: DesignGenerationUiState,
  onRetry: () -> Unit,
  onCopySwatch: (PantoneSwatch) -> Unit,
  onCopyPalette: (KnitwearDesignResult) -> Unit,
) {
  var showZoomedImage by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    when (generationState) {
      is DesignGenerationUiState.Idle -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(60.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(28.dp),
              )
            }
          }
          Text(
            text = stringResource(R.string.design_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.design_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      is DesignGenerationUiState.Loading -> {
        val stageText =
          when (generationState.stage) {
            DesignGenerationStage.GENERATING_IMAGE -> stringResource(R.string.design_stage_image)
            DesignGenerationStage.EXTRACTING_PANTONE ->
              stringResource(R.string.design_stage_pantone)
          }
        Column(
          modifier = Modifier.fillMaxWidth().padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          CircularProgressIndicator(modifier = Modifier.testTag("design_loading_indicator"))
          Text(
            text = stageText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      is DesignGenerationUiState.Error -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(36.dp),
          )
          Text(
            text = generationState.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
          OutlinedButton(
            onClick = onRetry,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(stringResource(R.string.action_retry))
          }
        }
      }

      is DesignGenerationUiState.Success -> {
        val result = generationState.result
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          // Generated design preview
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.small)
                .clickable { showZoomedImage = true }
                .testTag("generated_design_image")
          ) {
            Image(
              bitmap = result.bitmap.asImageBitmap(),
              contentDescription = stringResource(R.string.design_result_image_desc),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Surface(
              color = Color.Black.copy(alpha = 0.55f),
              shape = RoundedCornerShape(50),
              modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ZoomIn,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "1:1",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                )
              }
            }
          }

          if (result.designSummary.isNotBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              shape = MaterialTheme.shapes.small,
            ) {
              Text(
                text = result.designSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth().padding(14.dp),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.design_pantone_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            TextButton(
              onClick = { onCopyPalette(result) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_palette_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.action_copy_palette))
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            result.pantoneSwatches.forEach { swatch ->
              PantoneSwatchCard(swatch = swatch, onCopySwatch = onCopySwatch)
            }
          }
        }

        if (showZoomedImage) {
          Dialog(
            onDismissRequest = { showZoomedImage = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(Color.Black.copy(alpha = 0.92f))
                  .clickable { showZoomedImage = false },
              contentAlignment = Alignment.Center,
            ) {
              Image(
                bitmap = result.bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.design_result_image_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
              )
              IconButton(
                onClick = { showZoomedImage = false },
                modifier =
                  Modifier.align(Alignment.TopEnd)
                    .padding(20.dp)
                    .minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.action_close),
                  tint = Color.White,
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun copyText(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
