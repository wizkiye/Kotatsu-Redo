package org.koitharu.kotatsu.ui.compose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint

/**
 * The single Compose activity. It is the LAUNCHER entry point of the converted
 * app; the legacy View activities remain declared in the manifest only so that
 * OS/widget/notification intents created by AppRouter keep resolving, they are
 * no longer reachable from the app UI.
 */
@AndroidEntryPoint
class MainComposeActivity : ComponentActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		val initialMangaId = extractMangaId(intent)
		val entryPoint = composeEntryPoint()
		setContent {
			var dynamicColor by remember { mutableStateOf(isComposeDynamicColorEnabled()) }
			var darkMode by remember { mutableStateOf(getComposeDarkMode()) }
			val darkTheme = when (darkMode) {
				"dark" -> true
				"light" -> false
				else -> androidx.compose.foundation.isSystemInDarkTheme()
			}
			KotatsuTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
				CompositionLocalProvider(
					LocalComposeImageLoader provides entryPoint.imageLoader(),
					LocalComposeAppSettings provides entryPoint.appSettings(),
				) {
					KotatsuApp(
						initialMangaId = initialMangaId,
						dynamicColor = dynamicColor,
						onDynamicColorChange = { enabled ->
							dynamicColor = enabled
							setComposeDynamicColorEnabled(enabled)
						},
						darkMode = darkMode,
						onDarkModeChange = { mode ->
							darkMode = mode
							setComposeDarkMode(mode)
						},
					)
				}
			}
		}
	}

	private fun extractMangaId(intent: Intent?): Long {
		if (intent == null) return 0L
		val extra = intent.getLongExtra("id", 0L)
		if (extra > 0L) return extra
		val data = intent.data ?: return 0L
		data.getQueryParameter("id")?.toLongOrNull()?.let { return it }
		return data.lastPathSegment?.toLongOrNull() ?: 0L
	}
}

