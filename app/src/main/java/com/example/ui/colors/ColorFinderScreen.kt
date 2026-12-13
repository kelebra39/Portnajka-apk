package com.example.ui.colors

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ai.ImageBitmapUtils
import com.example.ai.PantoneSwatch
import com.example.ui.components.PantoneSwatchCard

@Composable
fun ColorFinderScreen(
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ColorFinderViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val swatchCopiedMsg = stringResource(R.string.pantone_copied_snackbar)

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) {
          viewModel.onImageUriSelected(context, uri)
        }
      },
    )

  val takePictureLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.TakePicture(),
      onResult = { success ->
        val uri = viewModel.pendingCameraUri
        if (success && uri != null) {
          viewModel.onImageUriSelected(context, uri)
        }
      },
    )

  val launchCameraCapture = {
    val file = ImageBitmapUtils.createTempCameraFile(context)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    viewModel.pendingCameraUri = uri
    takePictureLauncher.launch(uri)
  }

  val cameraPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
      onResult = { granted ->
        if (granted) {
          viewModel.onCameraPermissionGranted()
          launchCameraCapture()
        } else {
          viewModel.onCameraPermissionDenied()
        }
      },
    )

  val onCameraClick = {
    val hasPermission =
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
      viewModel.onCameraPermissionGranted()
      launchCameraCapture()
    } else {
      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  val onPickPhotoClick = {
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )
  }

  val copySwatch: (PantoneSwatch) -> Unit = { swatch ->
    val text =
      "${swatch.elementName}: ${swatch.pantoneCode} ${swatch.pantoneName} (${swatch.russianColorName}, ${swatch.hex})"
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Pantone", text))
    onShowMessage(swatchCopiedMsg)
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
          ColorFinderHeaderBanner()
          PhotoSourceCard(
            selectedBitmap = uiState.selectedBitmap,
            cameraPermissionDenied = uiState.cameraPermissionDenied,
            isLoading = uiState.analysisState is ColorAnalysisUiState.Loading,
            onCameraClick = onCameraClick,
            onPickPhotoClick = onPickPhotoClick,
            onReanalyzeClick = viewModel::retryAnalysis,
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          ColorAnalysisOutputCard(
            analysisState = uiState.analysisState,
            onRetry = viewModel::retryAnalysis,
            onCopySwatch = copySwatch,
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
        ColorFinderHeaderBanner()
        PhotoSourceCard(
          selectedBitmap = uiState.selectedBitmap,
          cameraPermissionDenied = uiState.cameraPermissionDenied,
          isLoading = uiState.analysisState is ColorAnalysisUiState.Loading,
          onCameraClick = onCameraClick,
          onPickPhotoClick = onPickPhotoClick,
          onReanalyzeClick = viewModel::retryAnalysis,
        )
        ColorAnalysisOutputCard(
          analysisState = uiState.analysisState,
          onRetry = viewModel::retryAnalysis,
          onCopySwatch = copySwatch,
        )
      }
    }
  }
}

@Composable
private fun ColorFinderHeaderBanner() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Colorize,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.color_finder_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Text(
          text = stringResource(R.string.color_finder_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
        )
      }
    }
  }
}

@Composable
private fun PhotoSourceCard(
  selectedBitmap: android.graphics.Bitmap?,
  cameraPermissionDenied: Boolean,
  isLoading: Boolean,
  onCameraClick: () -> Unit,
  onPickPhotoClick: () -> Unit,
  onReanalyzeClick: () -> Unit,
) {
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onCameraClick,
          enabled = !isLoading,
          modifier =
            Modifier.weight(1f).minimumInteractiveComponentSize().testTag("camera_button"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.action_take_photo))
        }

        OutlinedButton(
          onClick = onPickPhotoClick,
          enabled = !isLoading,
          modifier =
            Modifier.weight(1f).minimumInteractiveComponentSize().testTag("gallery_button"),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.action_pick_photo))
        }
      }

      if (cameraPermissionDenied) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = MaterialTheme.shapes.small,
        ) {
          Text(
            text = stringResource(R.string.camera_permission_denied),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
          )
        }
      }

      if (selectedBitmap != null) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .aspectRatio(4f / 3f)
              .clip(MaterialTheme.shapes.small)
              .testTag("selected_color_photo")
        ) {
          Image(
            bitmap = selectedBitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.color_finder_photo_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        if (!isLoading) {
          OutlinedButton(
            onClick = onReanalyzeClick,
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_reanalyze))
          }
        }
      }
    }
  }
}

@Composable
private fun ColorAnalysisOutputCard(
  analysisState: ColorAnalysisUiState,
  onRetry: () -> Unit,
  onCopySwatch: (PantoneSwatch) -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    when (analysisState) {
      is ColorAnalysisUiState.Idle -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(60.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Colorize,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(28.dp),
              )
            }
          }
          Text(
            text = stringResource(R.string.color_finder_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.color_finder_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      is ColorAnalysisUiState.Loading -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          CircularProgressIndicator(modifier = Modifier.testTag("color_loading_indicator"))
          Text(
            text = stringResource(R.string.color_finder_loading),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      is ColorAnalysisUiState.Error -> {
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
            text = analysisState.message,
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

      is ColorAnalysisUiState.Success -> {
        val result = analysisState.result
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (result.overallDescription.isNotBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
              shape = MaterialTheme.shapes.small,
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = stringResource(R.string.color_finder_summary_label),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = result.overallDescription,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.testTag("color_analysis_description"),
                )
              }
            }
          }

          Text(
            text = stringResource(R.string.color_finder_background_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          PantoneSwatchCard(
            swatch = result.backgroundSwatch,
            highlightLabel = "Фон",
            onCopySwatch = onCopySwatch,
          )

          if (result.elementSwatches.isNotEmpty()) {
            Text(
              text = stringResource(R.string.color_finder_elements_label),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              result.elementSwatches.forEach { swatch ->
                PantoneSwatchCard(swatch = swatch, onCopySwatch = onCopySwatch)
              }
            }
          }
        }
      }
    }
  }
}
