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
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive theme (androidx.compose.material3:material3:1.5.0, stable).
 *
 * From M3: expressive corner scale 12/20/28/32, [MotionScheme.expressive] springs,
 * dynamic colour on Android 12+, emphasized type on headlines/selection only.
 * My design decision: Kotatsu seed blue fallback #0059C8 / inverse #AFC6FF
 * (values taken from res/values/colors_kotatsu.xml of the original theme).
 */
val KotatsuSeedPrimary = Color(0xFF0059C8)
val KotatsuSeedPrimaryInverse = Color(0xFFAFC6FF)

private val ExpressiveShapes = Shapes(
	extraSmall = RoundedCornerShape(8.dp),
	small = RoundedCornerShape(12.dp),
	medium = RoundedCornerShape(20.dp),
	large = RoundedCornerShape(28.dp),
	extraLarge = RoundedCornerShape(32.dp),
)

private val ExpressiveTypography: Typography = Typography().let { base ->
	base.copy(
		headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold),
		headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
		headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
		titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
		titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
		labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
	)
}

@Composable
fun KotatsuTheme(
	darkTheme: Boolean = isSystemInDarkTheme(),
	dynamicColor: Boolean = true,
	content: @Composable () -> Unit,
) {
	val context = LocalContext.current
	val colorScheme = when {
		dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
			if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
		}
		darkTheme -> darkColorScheme(primary = KotatsuSeedPrimaryInverse)
		else -> expressiveLightColorScheme()
	}
	MaterialExpressiveTheme(
		colorScheme = colorScheme,
		motionScheme = MotionScheme.expressive(),
		shapes = ExpressiveShapes,
		typography = ExpressiveTypography,
		content = content,
	)
}

