package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = OnTerracottaPrimaryDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = IndigoSecondaryDark,
    onSecondary = OnIndigoSecondaryDark,
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = OnIndigoContainerDark,
    tertiary = BrassTertiaryDark,
    onTertiary = OnBrassTertiaryDark,
    tertiaryContainer = BrassContainerDark,
    onTertiaryContainer = OnBrassContainerDark,
    background = CharcoalBackgroundDark,
    onBackground = OnCharcoalBackgroundDark,
    surface = EspressoSurfaceDark,
    onSurface = OnEspressoSurfaceDark,
    surfaceVariant = EspressoSurfaceVariantDark,
    onSurfaceVariant = OnEspressoSurfaceVariantDark,
    outline = TailorOutlineDark,
    outlineVariant = TailorOutlineVariantDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracottaPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = IndigoSecondary,
    onSecondary = OnIndigoSecondary,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = OnIndigoContainer,
    tertiary = BrassTertiary,
    onTertiary = OnBrassTertiary,
    tertiaryContainer = BrassContainer,
    onTertiaryContainer = OnBrassContainer,
    background = LinenBackground,
    onBackground = OnLinenBackground,
    surface = CreamSurface,
    onSurface = OnCreamSurface,
    surfaceVariant = OatSurfaceVariant,
    onSurfaceVariant = OnOatSurfaceVariant,
    outline = TailorOutline,
    outlineVariant = TailorOutlineVariant,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

val PortnyazhkaShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun PortnyazhkaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = PortnyazhkaTypography,
    shapes = PortnyazhkaShapes,
    content = content,
  )
}
