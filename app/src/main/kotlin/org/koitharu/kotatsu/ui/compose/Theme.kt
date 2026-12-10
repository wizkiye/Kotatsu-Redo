package org.koitharu.kotatsu.ui.compose

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive theme (material3 1.5.0 stable).
 *
 * From M3 (skill tokens.md): expressive springs via [MotionScheme.expressive]
 * (spatial damping 0.8 / stiffness 380, effects 1.0 / 1600), emphasized type =
 * same sizes, heavier weights (headline/title-large → Medium, title/label → Bold).
 * Colour: the original Kotatsu Material Theme Builder palettes
 * (res/values/colors_kotatsu.xml + values-night) used verbatim as the default
 * schemes — rich blue primary with violet tertiary — instead of the muted
 * wallpaper-derived dynamic scheme, which read as washed-out grey-blue.
 * Dynamic colour remains available as a Settings opt-in.
 */
val KotatsuSeedPrimary = Color(0xFF0059C8)

private val KotatsuLight = lightColorScheme(
	primary = Color(0xFF0059C8),
	onPrimary = Color(0xFFFFFFFF),
	primaryContainer = Color(0xFFD9E2FF),
	onPrimaryContainer = Color(0xFF001944),
	secondary = Color(0xFF575E71),
	onSecondary = Color(0xFFFFFFFF),
	secondaryContainer = Color(0xFFDBE2F9),
	onSecondaryContainer = Color(0xFF141B2C),
	tertiary = Color(0xFF725573),
	onTertiary = Color(0xFFFFFFFF),
	tertiaryContainer = Color(0xFFFDD7FB),
	onTertiaryContainer = Color(0xFF2A132C),
	error = Color(0xFFBA1A1A),
	onError = Color(0xFFFFFFFF),
	errorContainer = Color(0xFFFFDAD6),
	onErrorContainer = Color(0xFF93000A),
	// Expressive theme (original ThemeOverlay.Kotatsu.Expressive): tinted surface =
	// surfaceContainerLow, elevated containers jump to chromatic roles.
	surface = Color(0xFFF5F3F7),
	onSurface = Color(0xFF1B1B1F),
	surfaceVariant = Color(0xFFE1E2EC),
	onSurfaceVariant = Color(0xFF44464F),
	surfaceDim = Color(0xFFDBD9DD),
	surfaceBright = Color(0xFFFBF8FD),
	surfaceContainerLowest = Color(0xFFFFFFFF),
	surfaceContainerLow = Color(0xFFF5F3F7),
	surfaceContainer = Color(0xFFEFEDF1),
	surfaceContainerHigh = Color(0xFFE1E2EC),
	surfaceContainerHighest = Color(0xFFDBE2F9),
	background = Color(0xFFF5F3F7),
	onBackground = Color(0xFF1B1B1F),
	outline = Color(0xFF757780),
	outlineVariant = Color(0xFFC4C6D0),
	inverseSurface = Color(0xFF303034),
	inverseOnSurface = Color(0xFFF2F0F4),
	inversePrimary = Color(0xFFAFC6FF),
	scrim = Color(0xFF000000),
)

private val KotatsuDark = darkColorScheme(
	primary = Color(0xFFABC7FF),
	onPrimary = Color(0xFF002F65),
	primaryContainer = Color(0xFF00458F),
	onPrimaryContainer = Color(0xFFD7E3FF),
	secondary = Color(0xFFBEC6DC),
	onSecondary = Color(0xFF283041),
	secondaryContainer = Color(0xFF3E4759),
	onSecondaryContainer = Color(0xFFDAE2F9),
	tertiary = Color(0xFFDDBCE0),
	onTertiary = Color(0xFF3F2844),
	tertiaryContainer = Color(0xFF573E5C),
	onTertiaryContainer = Color(0xFFFAD8FD),
	error = Color(0xFFFFB4AB),
	onError = Color(0xFF690005),
	errorContainer = Color(0xFF93000A),
	onErrorContainer = Color(0xFFFFDAD6),
	surface = Color(0xFF1A1B1F),
	onSurface = Color(0xFFC7C6CA),
	surfaceVariant = Color(0xFF44474E),
	onSurfaceVariant = Color(0xFFC4C6D0),
	surfaceDim = Color(0xFF121316),
	surfaceBright = Color(0xFF38393C),
	surfaceContainerLowest = Color(0xFF0D0E11),
	surfaceContainerLow = Color(0xFF1A1B1F),
	surfaceContainer = Color(0xFF1F1F23),
	surfaceContainerHigh = Color(0xFF44474E),
	surfaceContainerHighest = Color(0xFF3E4759),
	background = Color(0xFF1A1B1F),
	onBackground = Color(0xFFC7C6CA),
	outline = Color(0xFF8E9099),
	outlineVariant = Color(0xFF44474E),
	inverseSurface = Color(0xFFE3E2E6),
	inverseOnSurface = Color(0xFF1A1B1F),
	inversePrimary = Color(0xFF205DAF),
	scrim = Color(0xFF000000),
)

private val ExpressiveShapes = Shapes(
	extraSmall = RoundedCornerShape(4.dp),
	small = RoundedCornerShape(8.dp),
	medium = RoundedCornerShape(12.dp),
	large = RoundedCornerShape(20.dp),
	extraLarge = RoundedCornerShape(28.dp),
)

// Google Sans bundled with the original app (res/font/google_sans.ttf), as in the
// original Expressive theme's text appearances.
private val GoogleSans = FontFamily(
	Font(org.koitharu.kotatsu.R.font.google_sans, FontWeight.Normal),
	Font(org.koitharu.kotatsu.R.font.google_sans, FontWeight.Medium),
	Font(org.koitharu.kotatsu.R.font.google_sans, FontWeight.Bold),
)

// Emphasized sets per M3 token table: display/headline/title-large Regular->Medium,
// title-medium/small and labels Medium->Bold. Applied to headlines, titles, labels.
private val ExpressiveTypography: Typography = Typography().let { base ->
	fun androidx.compose.ui.text.TextStyle.emph(weight: FontWeight) =
		copy(fontFamily = GoogleSans, fontWeight = weight)
	base.copy(
		displayLarge = base.displayLarge.emph(FontWeight.Medium),
		displayMedium = base.displayMedium.emph(FontWeight.Medium),
		displaySmall = base.displaySmall.emph(FontWeight.Medium),
		headlineLarge = base.headlineLarge.emph(FontWeight.Medium),
		headlineMedium = base.headlineMedium.emph(FontWeight.Medium),
		headlineSmall = base.headlineSmall.emph(FontWeight.Medium),
		titleLarge = base.titleLarge.emph(FontWeight.Medium),
		titleMedium = base.titleMedium.emph(FontWeight.Bold),
		titleSmall = base.titleSmall.emph(FontWeight.Bold),
		bodyLarge = base.bodyLarge.emph(FontWeight.Medium),
		bodyMedium = base.bodyMedium.copy(fontFamily = GoogleSans),
		bodySmall = base.bodySmall.copy(fontFamily = GoogleSans),
		labelLarge = base.labelLarge.emph(FontWeight.Bold),
		labelMedium = base.labelMedium.emph(FontWeight.Bold),
		labelSmall = base.labelSmall.emph(FontWeight.Bold),
	)
}

@Composable
fun KotatsuTheme(
	darkTheme: Boolean = isSystemInDarkTheme(),
	dynamicColor: Boolean = false,
	content: @Composable () -> Unit,
) {
	val context = LocalContext.current
	val colorScheme = when {
		dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
			if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
		}
		darkTheme -> KotatsuDark
		else -> KotatsuLight
	}
	MaterialExpressiveTheme(
		colorScheme = colorScheme,
		motionScheme = MotionScheme.expressive(),
		shapes = ExpressiveShapes,
		typography = ExpressiveTypography,
		content = content,
	)
}
