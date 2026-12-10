package org.koitharu.kotatsu.ui.compose

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koitharu.kotatsu.BuildConfig
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.bookmarks.ui.AllBookmarksViewModel
import org.koitharu.kotatsu.core.prefs.ListMode

private const val COMPOSE_PREFS = "kotatsu_compose_ui"
private const val KEY_DYNAMIC_COLOR = "dynamic_color"

fun Context.isComposeDynamicColorEnabled(): Boolean =
	// Default OFF: the Kotatsu seed scheme is the expressive identity; dynamic is an opt-in.
	getSharedPreferences(COMPOSE_PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DYNAMIC_COLOR, false)

fun Context.setComposeDynamicColorEnabled(enabled: Boolean) {
	getSharedPreferences(COMPOSE_PREFS, Context.MODE_PRIVATE).edit()
		.putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
}

private const val KEY_DARK_MODE = "dark_mode"

/** "dark" (default — covers pop, the expressive identity), "light", or "auto" (system). */
fun Context.getComposeDarkMode(): String =
	getSharedPreferences(COMPOSE_PREFS, Context.MODE_PRIVATE).getString(KEY_DARK_MODE, "dark") ?: "dark"

fun Context.setComposeDarkMode(mode: String) {
	getSharedPreferences(COMPOSE_PREFS, Context.MODE_PRIVATE).edit()
		.putString(KEY_DARK_MODE, mode).apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreHubScreen(
	onNavigate: (String) -> Unit,
) {
	val settings = LocalComposeAppSettings.current
	var tick by remember { mutableIntStateOf(0) }
	// Reading tick subscribes this composable to toggle changes below.
	tick.let { }
	Scaffold(
		topBar = { TopAppBar(title = { Text(stringResource(R.string.more)) }) },
	) { padding ->
		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(padding),
			contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			item {
				androidx.compose.material3.Surface(
					color = MaterialTheme.colorScheme.primary,
					shape = RoundedCornerShape(32.dp),
					modifier = Modifier.fillMaxWidth(),
				) {
					androidx.compose.foundation.layout.Box {
						androidx.compose.material3.Surface(
							color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
							shape = androidx.compose.foundation.shape.CircleShape,
							modifier = Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-48).dp).size(150.dp),
						) {}
						androidx.compose.material3.Surface(
							color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
							shape = androidx.compose.foundation.shape.CircleShape,
							modifier = Modifier.align(Alignment.TopEnd).offset(x = (-70).dp, y = 44.dp).size(72.dp),
						) {}
						Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
							Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimary)
							Text(BuildConfig.VERSION_NAME, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
							Text("Read anything. Anywhere.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
						}
					}
				}
			}
			item {
				SettingsToggleRow(
					title = stringResource(R.string.incognito_mode),
					checked = settings.isIncognitoModeEnabled,
					onCheckedChange = {
						settings.isIncognitoModeEnabled = it
						tick++
					},
				)
			}
			item {
				SettingsNavRow(
					title = stringResource(R.string.updates),
					icon = { NavIconCircle(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Filled.TipsAndUpdates) },
					onClick = { onNavigate(Routes.UPDATES) },
				)
			}
			item {
				SettingsNavRow(
					title = stringResource(R.string.local_manga),
					icon = { NavIconCircle(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Icons.Filled.Folder) },
					onClick = { onNavigate(Routes.LOCAL) },
				)
			}
			item {
				SettingsNavRow(
					title = stringResource(R.string.bookmarks),
					icon = { NavIconCircle(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.Filled.Bookmark) },
					onClick = { onNavigate(Routes.BOOKMARKS) },
				)
			}
			item {
				SettingsNavRow(
					title = stringResource(R.string.suggestions),
					icon = { NavIconCircle(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Filled.Layers) },
					onClick = { onNavigate(Routes.SUGGESTIONS) },
				)
			}
			item {
				SettingsNavRow(
					title = stringResource(R.string.search),
					icon = { NavIconCircle(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Icons.Filled.Search) },
					onClick = { onNavigate(Routes.SEARCH_HUB) },
				)
			}
			item {
				SettingsNavRow(
					title = stringResource(R.string.settings),
					icon = { NavIconCircle(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.Filled.Settings) },
					onClick = { onNavigate(Routes.SETTINGS) },
				)
			}
			item {
				Row(
					modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically,
				) {
					Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
					Text(
						"Incognito hides reading history for this session.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}
			item {
				Text(
					"${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME} · Compose / Material 3 Expressive",
					style = MaterialTheme.typography.labelMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.padding(top = 12.dp),
				)
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
	onBack: () -> Unit,
	dynamicColor: Boolean,
	onDynamicColorChange: (Boolean) -> Unit,
	darkMode: String = "dark",
	onDarkModeChange: (String) -> Unit = {},
) {
	val settings = LocalComposeAppSettings.current
	var tick by remember { mutableIntStateOf(0) }
	tick.let { }
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.settings)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(android.R.string.cancel))
					}
				},
			)
		},
	) { padding ->
		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(padding),
			contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			item { SectionTitle(stringResource(R.string.appearance)) }
			item {
				Card(
					shape = RoundedCornerShape(24.dp),
					colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
					modifier = Modifier.fillMaxWidth(),
				) {
					Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
						androidx.compose.foundation.layout.FlowRow(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(androidx.compose.material3.ButtonGroupDefaults.ConnectedSpaceBetween),
							verticalArrangement = Arrangement.spacedBy(2.dp),
						) {
							ToggleButton(
								checked = darkMode == "dark",
								onCheckedChange = { onDarkModeChange("dark") },
								shapes = androidx.compose.material3.ButtonGroupDefaults.connectedLeadingButtonShapes(),
								modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
							) { Text("Dark") }
							ToggleButton(
								checked = darkMode == "light",
								onCheckedChange = { onDarkModeChange("light") },
								shapes = androidx.compose.material3.ButtonGroupDefaults.connectedMiddleButtonShapes(),
								modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
							) { Text("Light") }
							ToggleButton(
								checked = darkMode == "auto",
								onCheckedChange = { onDarkModeChange("auto") },
								shapes = androidx.compose.material3.ButtonGroupDefaults.connectedTrailingButtonShapes(),
								modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
							) { Text("Auto") }
						}
					}
				}
			}
			item {
				SettingsToggleRow(
					title = stringResource(R.string.dynamic_color),
					checked = dynamicColor,
					onCheckedChange = onDynamicColorChange,
				)
			}
			item { SectionTitle(stringResource(R.string.list_view)) }
			item {
				Card(
					shape = RoundedCornerShape(24.dp),
					colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
					modifier = Modifier.fillMaxWidth(),
				) {
					Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
						// Expressive connected toggle group for list mode.
						androidx.compose.foundation.layout.FlowRow(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(androidx.compose.material3.ButtonGroupDefaults.ConnectedSpaceBetween),
							verticalArrangement = Arrangement.spacedBy(2.dp),
						) {
							ToggleButton(
								checked = settings.listMode == ListMode.LIST,
								onCheckedChange = { settings.listMode = ListMode.LIST; tick++ },
								shapes = androidx.compose.material3.ButtonGroupDefaults.connectedLeadingButtonShapes(),
								modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
							) { Text("List") }
							ToggleButton(
								checked = settings.listMode == ListMode.DETAILED_LIST,
								onCheckedChange = { settings.listMode = ListMode.DETAILED_LIST; tick++ },
								shapes = androidx.compose.material3.ButtonGroupDefaults.connectedMiddleButtonShapes(),
								modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
							) { Text("Detailed") }
							ToggleButton(
								checked = settings.listMode == ListMode.GRID,
								onCheckedChange = { settings.listMode = ListMode.GRID; tick++ },
								shapes = androidx.compose.material3.ButtonGroupDefaults.connectedTrailingButtonShapes(),
								modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
							) { Text("Grid") }
						}
						Text(stringResource(R.string.grid_size), style = MaterialTheme.typography.titleSmall)
						var size by remember(settings.gridSize) { mutableStateOf(settings.gridSize.toFloat()) }
						Slider(
							value = size,
							onValueChange = { size = it },
							onValueChangeFinished = {
								settings.gridSize = size.toInt()
								tick++
							},
							valueRange = 50f..200f,
						)
						Text("${size.toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
					}
				}
			}
			item { SectionTitle(stringResource(R.string.content)) }
			item {
				SettingsToggleRow(
					title = stringResource(R.string.disable_nsfw),
					checked = settings.isNsfwContentDisabled,
					onCheckedChange = {
						settings.isNsfwContentDisabled = it
						tick++
					},
				)
			}
			item {
				SettingsToggleRow(
					title = stringResource(R.string.suggestions),
					checked = settings.isSuggestionsEnabled,
					onCheckedChange = {
						settings.isSuggestionsEnabled = it
						tick++
					},
				)
			}
			item {
				SettingsToggleRow(
					title = stringResource(R.string.all_favourites_visible),
					checked = settings.isAllFavouritesVisible,
					onCheckedChange = {
						settings.isAllFavouritesVisible = it
						tick++
					},
				)
			}
			item {
				Row(
					modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically,
				) {
					Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
					Text(
						stringResource(R.string.settings_apply_restart_required),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
	onBack: () -> Unit,
	onOpenManga: (org.koitharu.kotatsu.parsers.model.Manga) -> Unit,
	viewModel: AllBookmarksViewModel = hiltViewModel(),
) {
	val models by viewModel.content.collectAsStateWithLifecycle()
	val settings = LocalComposeAppSettings.current
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.bookmarks)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(android.R.string.cancel))
					}
				},
			)
		},
	) { padding ->
		MangaListContent(
			models = models,
			listMode = settings.listMode,
			modifier = Modifier.padding(padding),
			onMangaClick = { onOpenManga(it) },
		)
	}
}

@Composable
private fun SectionTitle(text: String) {
	Row(
		modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		androidx.compose.material3.Surface(
			color = MaterialTheme.colorScheme.primary,
			shape = RoundedCornerShape(4.dp),
			modifier = Modifier.size(width = 5.dp, height = 24.dp),
		) {}
		Text(text, style = MaterialTheme.typography.titleLarge)
	}
}

@Composable
fun SettingsToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
	Card(
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
			Switch(checked = checked, onCheckedChange = onCheckedChange)
		}
	}
}

@Composable
private fun NavIconCircle(
	container: androidx.compose.ui.graphics.Color,
	content: androidx.compose.ui.graphics.Color,
	icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
	androidx.compose.material3.Surface(
		color = container,
		contentColor = content,
		shape = androidx.compose.foundation.shape.CircleShape,
		modifier = Modifier.size(44.dp),
	) {
		androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
			Icon(icon, contentDescription = null)
		}
	}
}

@Composable
fun SettingsNavRow(title: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
	Card(
		onClick = onClick,
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
			horizontalArrangement = Arrangement.spacedBy(16.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			icon()
			Text(title, style = MaterialTheme.typography.titleSmall)
		}
	}
}


