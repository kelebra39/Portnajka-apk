package com.example.ui.yield

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun AtelierHeaderBanner(modifier: Modifier = Modifier) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
      Image(
        painter = painterResource(id = R.drawable.img_atelier_banner),
        contentDescription = stringResource(R.string.banner_content_desc),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0x331B1410),
                    Color(0xBF1E1713),
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCut,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.screen_title_yield),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        Column {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.screen_subtitle_yield),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun FabricParametersCard(
  uiState: FabricYieldUiState,
  widthPresets: List<String>,
  gsmPresets: List<String>,
  onWidthChanged: (String) -> Unit,
  onGsmChanged: (String) -> Unit,
  onWidthPresetSelected: (String) -> Unit,
  onGsmPresetSelected: (String) -> Unit,
  onClearWidth: () -> Unit,
  onClearGsm: () -> Unit,
  onResetAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.section_parameters),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (uiState.widthInput.isNotEmpty() || uiState.gsmInput.isNotEmpty()) {
          TextButton(
            onClick = onResetAll,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.action_reset))
          }
        }
      }

      // Width input
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = uiState.widthInput,
          onValueChange = onWidthChanged,
          modifier = Modifier.fillMaxWidth().testTag("width_input"),
          label = { Text(stringResource(R.string.label_width_meters)) },
          placeholder = { Text(stringResource(R.string.hint_width_meters)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Straighten,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            if (uiState.widthInput.isNotEmpty()) {
              IconButton(
                onClick = onClearWidth,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_width_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.action_clear),
                )
              }
            }
          },
          suffix = {
            Text(
              text = "м",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          isError = uiState.widthError,
          supportingText =
            if (uiState.widthError) {
              { Text(stringResource(R.string.error_width_invalid)) }
            } else {
              null
            },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Decimal,
              imeAction = ImeAction.Next,
            ),
          shape = MaterialTheme.shapes.small,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )

        PresetRow(
          label = stringResource(R.string.quick_width_label),
          presets = widthPresets,
          selectedValue = uiState.widthInput,
          suffix = " м",
          tagPrefix = "width_preset",
          onSelect = onWidthPresetSelected,
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // GSM input
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = uiState.gsmInput,
          onValueChange = onGsmChanged,
          modifier = Modifier.fillMaxWidth().testTag("gsm_input"),
          label = { Text(stringResource(R.string.label_gsm)) },
          placeholder = { Text(stringResource(R.string.hint_gsm)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Layers,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
            )
          },
          trailingIcon = {
            if (uiState.gsmInput.isNotEmpty()) {
              IconButton(
                onClick = onClearGsm,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_gsm_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.action_clear),
                )
              }
            }
          },
          suffix = {
            Text(
              text = "г/м²",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          isError = uiState.gsmError,
          supportingText =
            if (uiState.gsmError) {
              { Text(stringResource(R.string.error_gsm_invalid)) }
            } else {
              null
            },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Decimal,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          shape = MaterialTheme.shapes.small,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.secondary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )

        PresetRow(
          label = stringResource(R.string.quick_gsm_label),
          presets = gsmPresets,
          selectedValue = uiState.gsmInput,
          suffix = "",
          tagPrefix = "gsm_preset",
          onSelect = onGsmPresetSelected,
        )
      }
    }
  }
}

@Composable
private fun PresetRow(
  label: String,
  presets: List<String>,
  selectedValue: String,
  suffix: String,
  tagPrefix: String,
  onSelect: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      presets.forEach { preset ->
        val selected = selectedValue == preset
        FilterChip(
          selected = selected,
          onClick = { onSelect(preset) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("${tagPrefix}_$preset"),
          label = {
            Text(
              text = "$preset$suffix",
              style = MaterialTheme.typography.labelLarge,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
      }
    }
  }
}

@Composable
fun FabricYieldResultCard(
  result: FabricYieldResult?,
  onSaveClick: () -> Unit,
  onCopyClick: (FabricYieldResult) -> Unit,
  modifier: Modifier = Modifier,
) {
  val stitchColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (result != null) {
            MaterialTheme.colorScheme.surface
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
          }
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = if (result != null) 2.dp else 0.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth().padding(10.dp).drawBehind {
          if (result != null) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            drawRoundRect(
              color = stitchColor,
              topLeft = Offset.Zero,
              size = size,
              cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
              style = Stroke(width = 1.4.dp.toPx(), pathEffect = dash),
            )
          }
        }
    ) {
      AnimatedContent(
        targetState = result,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "yield_result_animation",
      ) { activeResult ->
        if (activeResult == null) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = CircleShape,
              modifier = Modifier.size(56.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Calculate,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(28.dp),
                )
              }
            }
            Text(
              text = stringResource(R.string.result_empty_prompt),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            // Hero Yield Output
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
              shape = MaterialTheme.shapes.small,
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = stringResource(R.string.result_title_yield),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                Row(
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(
                    text = FabricYieldCalculator.formatYield(activeResult.metersPerKg),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("yield_result_value"),
                  )
                  Text(
                    text = stringResource(R.string.result_unit_meters_per_kg),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp),
                  )
                }
                Text(
                  text = stringResource(R.string.result_subtitle_meters_in_kg),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
              }
            }

            // Secondary Metric Split Row: Weight per linear meter (kg/m and g/m)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              MetricTile(
                label = stringResource(R.string.result_label_weight_per_meter),
                value = FabricYieldCalculator.formatKgPerMeter(activeResult.kgPerMeter),
                unit = stringResource(R.string.result_unit_kg_per_m),
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                valueTag = "weight_kg_result_value",
                modifier = Modifier.weight(1f),
              )
              MetricTile(
                label = stringResource(R.string.result_label_grams_per_meter),
                value = FabricYieldCalculator.formatGrams(activeResult.gramsPerMeter),
                unit = stringResource(R.string.result_unit_g_per_m),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                valueTag = "weight_grams_result_value",
                modifier = Modifier.weight(1f),
              )
            }

            // Fabric swatch visual + transparent formula
            FabricSwatchVisualizer(result = activeResult)

            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
              shape = MaterialTheme.shapes.small,
            ) {
              val wText = FabricYieldCalculator.formatInputNumber(activeResult.widthMeters)
              val gsmText = FabricYieldCalculator.formatInputNumber(activeResult.gsm)
              val kgText = FabricYieldCalculator.formatKgPerMeter(activeResult.kgPerMeter)
              val yieldText = FabricYieldCalculator.formatYield(activeResult.metersPerKg)

              Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = stringResource(R.string.formula_title),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "($wText × $gsmText) / 1000 = $kgText кг/м",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = "1000 / ($wText × $gsmText) = $yieldText м/кг",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            // Action Buttons
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onSaveClick,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("save_button"),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.BookmarkAdd,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.action_save_calc),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              OutlinedButton(
                onClick = { onCopyClick(activeResult) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_button"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ContentCopy,
                  contentDescription = stringResource(R.string.action_copy_result),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetricTile(
  label: String,
  value: String,
  unit: String,
  containerColor: Color,
  contentColor: Color,
  valueTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = containerColor,
    shape = MaterialTheme.shapes.small,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor.copy(alpha = 0.85f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = value,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = contentColor,
          modifier = Modifier.testTag(valueTag),
        )
        Text(
          text = unit,
          style = MaterialTheme.typography.labelMedium,
          color = contentColor.copy(alpha = 0.8f),
          modifier = Modifier.padding(bottom = 2.dp),
        )
      }
    }
  }
}

@Composable
private fun FabricSwatchVisualizer(result: FabricYieldResult, modifier: Modifier = Modifier) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val widthLabel = "${FabricYieldCalculator.formatInputNumber(result.widthMeters)} м"
  val yieldLabel = "${FabricYieldCalculator.formatYield(result.metersPerKg)} м в 1 кг"

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "Ширина полотна: $widthLabel",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = yieldLabel,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
      )
    }

    Canvas(
      modifier =
        Modifier.fillMaxWidth()
          .height(36.dp)
          .clip(RoundedCornerShape(8.dp))
    ) {
      val widthFraction = (result.widthMeters / 2.5).coerceIn(0.25, 1.0).toFloat()
      val barWidth = size.width * widthFraction
      drawRect(color = surfaceVariant)
      drawRoundRect(
        color = secondary.copy(alpha = 0.22f),
        topLeft = Offset.Zero,
        size = Size(barWidth, size.height),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
      )
      val tickStep = 14.dp.toPx()
      var x = tickStep
      while (x < barWidth - 6.dp.toPx()) {
        drawLine(
          color = primary.copy(alpha = 0.45f),
          start = Offset(x, size.height - 10.dp.toPx()),
          end = Offset(x, size.height),
          strokeWidth = 1.5.dp.toPx(),
        )
        x += tickStep
      }
      drawRoundRect(
        color = secondary,
        topLeft = Offset.Zero,
        size = Size(barWidth, size.height),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.5.dp.toPx()),
      )
    }
  }
}

@Composable
fun SavedHistorySection(
  history: List<SavedYieldEntry>,
  onRestoreEntry: (SavedYieldEntry) -> Unit,
  onDeleteEntry: (Long) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (history.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_history_button"),
          ) {
            Text(stringResource(R.string.history_clear_all))
          }
        }
      }

      if (history.isEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.BookmarkBorder,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = stringResource(R.string.history_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          history.forEach { entry ->
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.small)
                  .clickable { onRestoreEntry(entry) }
                  .testTag("history_item_${entry.id}"),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              shape = MaterialTheme.shapes.small,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "${entry.widthInput} м · ${entry.gsmInput} г/м²",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text =
                      "${FabricYieldCalculator.formatYield(entry.result.metersPerKg)} м/кг  •  ${FabricYieldCalculator.formatKgPerMeter(entry.result.kgPerMeter)} кг/м",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }

                IconButton(
                  onClick = { onDeleteEntry(entry.id) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("delete_history_${entry.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete_item),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
