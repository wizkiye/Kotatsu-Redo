package org.koitharu.kotatsu.ui.compose

import android.app.Activity
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.bookmarks.ui.AllBookmarksViewModel
import org.koitharu.kotatsu.favourites.ui.list.FavouritesListViewModel
import org.koitharu.kotatsu.history.ui.HistoryListViewModel
import org.koitharu.kotatsu.local.ui.LocalListViewModel
import org.koitharu.kotatsu.main.ui.MainViewModel
import org.koitharu.kotatsu.suggestions.ui.SuggestionsViewModel
import org.koitharu.kotatsu.tracker.ui.updates.UpdatesViewModel

object Routes {
	const val HISTORY = "history"
	const val FAVOURITES = "favourites"
	const val DISCOVER = "discover"
	const val SOURCES = "sources"
	const val MORE = "more"
	const val UPDATES = "updates"
	const val LOCAL = "local"
	const val BOOKMARKS = "bookmarks"
	const val SUGGESTIONS = "suggestions"
	const val SETTINGS = "settings"
	const val SEARCH_HUB = "search_hub"
	const val DETAILS = "details/{id}"
	const val READER = "reader/{id}/{chapter_id}"
	const val REMOTE = "remote/{provider}"
	const val SEARCH = "search/{query}"

	fun details(id: Long) = "details/$id"
	fun reader(id: Long, chapterId: Long) = "reader/$id/$chapterId"
	fun remote(sourceName: String) = "remote/${Uri.encode(sourceName)}"
	fun search(query: String) = "search/${Uri.encode(query)}"

	val topLevel = listOf(HISTORY, FAVOURITES, DISCOVER, SOURCES, MORE)
}

private data class TopDestination(
	val route: String,
	val label: String,
	val icon: ImageVector,
)

@Composable
private fun topDestinations(): List<TopDestination> = listOf(
	TopDestination(Routes.HISTORY, stringResource(R.string.history), Icons.Filled.History),
	TopDestination(Routes.FAVOURITES, stringResource(R.string.favourites), Icons.Filled.Favorite),
	TopDestination(Routes.DISCOVER, "Discover", Icons.Filled.Explore),
	TopDestination(Routes.SOURCES, "Sources", Icons.Filled.LibraryBooks),
	TopDestination(Routes.MORE, stringResource(R.string.more), Icons.Filled.MoreHoriz),
)

/**
 * Single-activity Compose shell. Navigation is adaptive per M3 canonical
 * layouts: NavigationBar (compact), NavigationRail (medium),
 * PermanentNavigationDrawer (expanded) — see [calculateWindowSizeClass].
 * Secondary destinations (Updates, Local, Bookmarks, Suggestions, Search,
 * Settings) live behind "More" on compact screens and in the drawer on
 * expanded ones, mirroring the original bottom-tab destinations.
 * Route argument names intentionally match the legacy SavedStateHandle keys
 * ("id", "provider", "query") so the original Hilt ViewModels work unchanged.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun KotatsuApp(
	initialMangaId: Long? = null,
	dynamicColor: Boolean = true,
	onDynamicColorChange: (Boolean) -> Unit = {},
	darkMode: String = "dark",
	onDarkModeChange: (String) -> Unit = {},
) {
	val activity = LocalContext.current as? Activity
	val navController = rememberNavController()
	val destinations = topDestinations()
	val backStack by navController.currentBackStackEntryAsState()
	val currentRoute = backStack?.destination?.route
	val isTopLevel = currentRoute in Routes.topLevel
	val widthClass = if (activity != null) {
		calculateWindowSizeClass(activity).widthSizeClass
	} else {
		WindowWidthSizeClass.Compact
	}

	val mainViewModel: MainViewModel = hiltViewModel()
	val isResumeEnabled by mainViewModel.isResumeEnabled.collectAsStateWithLifecycle()
	LaunchedEffect(mainViewModel) {
		mainViewModel.onOpenReader.collect { event ->
			event?.consume(object : kotlinx.coroutines.flow.FlowCollector<org.koitharu.kotatsu.parsers.model.Manga> {
				override suspend fun emit(value: org.koitharu.kotatsu.parsers.model.Manga) {
					MangaHandoff.put(value)
					navController.navigate(Routes.reader(value.id, 0L))
				}
			})
		}
	}
	LaunchedEffect(initialMangaId) {
		if (initialMangaId != null && initialMangaId > 0L) {
			navController.navigate(Routes.details(initialMangaId))
		}
	}

	fun navigateTop(route: String) {
		navController.navigate(route) {
			popUpTo(navController.graph.startDestinationId) { saveState = true }
			launchSingleTop = true
			restoreState = true
		}
	}

	val navHost: @Composable () -> Unit = {
		NavHost(
			navController = navController,
			startDestination = Routes.HISTORY,
			modifier = Modifier.fillMaxSize(),
			// Expressive springs (tokens.md): spatial default 0.8/380 for slides,
			// effects default 1.0/1600 (no overshoot) for fades.
			enterTransition = {
				fadeIn(spring(dampingRatio = 1f, stiffness = 1600f)) +
					slideInHorizontally(spring(dampingRatio = 0.8f, stiffness = 380f)) { it / 3 }
			},
			exitTransition = {
				fadeOut(spring(dampingRatio = 1f, stiffness = 1600f)) +
					slideOutHorizontally(spring(dampingRatio = 0.8f, stiffness = 380f)) { -it / 3 }
			},
			popEnterTransition = {
				fadeIn(spring(dampingRatio = 1f, stiffness = 1600f)) +
					slideInHorizontally(spring(dampingRatio = 0.8f, stiffness = 380f)) { -it / 3 }
			},
			popExitTransition = {
				fadeOut(spring(dampingRatio = 1f, stiffness = 1600f)) +
					slideOutHorizontally(spring(dampingRatio = 0.8f, stiffness = 380f)) { it / 3 }
			},
		) {
			composable(Routes.HISTORY) {
				val vm: HistoryListViewModel = hiltViewModel()
				ViewModelListScreen(
					title = stringResource(R.string.history),
					viewModel = vm,
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					onOpenSearch = { navController.navigate(Routes.SEARCH_HUB) },
				)
			}
			composable(Routes.FAVOURITES) {
				val vm: FavouritesListViewModel = hiltViewModel()
				ViewModelListScreen(
					title = stringResource(R.string.favourites),
					viewModel = vm,
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					onOpenSearch = { navController.navigate(Routes.SEARCH_HUB) },
				)
			}
			composable(Routes.DISCOVER) {
				DiscoverScreen(
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					onOpenSearch = { navController.navigate(Routes.SEARCH_HUB) },
				)
			}
			composable(Routes.SOURCES) {
				SourcesScreen(
					onOpenSource = { navController.navigate(Routes.remote(it.source.name)) },
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
				)
			}
			composable(Routes.MORE) {
				MoreHubScreen(onNavigate = { navController.navigate(it) })
			}
			composable(Routes.UPDATES) {
				val vm: UpdatesViewModel = hiltViewModel()
				ViewModelListScreen(
					title = stringResource(R.string.updates),
					viewModel = vm,
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					onOpenSearch = { navController.navigate(Routes.SEARCH_HUB) },
				)
			}
			composable(Routes.LOCAL) {
				val vm: LocalListViewModel = hiltViewModel()
				ViewModelListScreen(
					title = stringResource(R.string.local_manga),
					viewModel = vm,
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					onOpenSearch = { navController.navigate(Routes.SEARCH_HUB) },
				)
			}
			composable(Routes.SUGGESTIONS) {
				val vm: SuggestionsViewModel = hiltViewModel()
				ViewModelListScreen(
					title = stringResource(R.string.suggestions),
					viewModel = vm,
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					onOpenSearch = { navController.navigate(Routes.SEARCH_HUB) },
				)
			}
			composable(Routes.BOOKMARKS) {
				val vm: AllBookmarksViewModel = hiltViewModel()
				BookmarksScreen(
					onBack = { navController.popBackStack() },
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
					viewModel = vm,
				)
			}
			composable(
				Routes.DETAILS,
				arguments = listOf(navArgument("id") { type = NavType.LongType }),
			) {
				DetailsScreen(
					onBack = { navController.popBackStack() },
					onOpenReader = { mangaId, chapterId -> navController.navigate(Routes.reader(mangaId, chapterId)) },
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
				)
			}
			composable(
				Routes.READER,
				arguments = listOf(
					navArgument("id") { type = NavType.LongType },
					navArgument("chapter_id") { type = NavType.LongType },
				),
			) {
				ReaderScreen(onBack = { navController.popBackStack() })
			}
			composable(
				Routes.REMOTE,
				arguments = listOf(navArgument("provider") { type = NavType.StringType }),
			) {
				RemoteListScreen(
					onBack = { navController.popBackStack() },
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
				)
			}
			composable(Routes.SEARCH_HUB) {
				SearchHubScreen(onSubmitQuery = { query -> navController.navigate(Routes.search(query)) })
			}
			composable(
				Routes.SEARCH,
				arguments = listOf(navArgument("query") { type = NavType.StringType }),
			) {
				SearchResultsScreen(
					onBack = { navController.popBackStack() },
					onOpenManga = { manga -> MangaHandoff.put(manga); navController.navigate(Routes.details(manga.id)) },
				)
			}
			composable(Routes.SETTINGS) {
				SettingsScreen(
					onBack = { navController.popBackStack() },
					dynamicColor = dynamicColor,
					onDynamicColorChange = onDynamicColorChange,
					darkMode = darkMode,
					onDarkModeChange = onDarkModeChange,
				)
			}
		}
	}

	val resumeFab: @Composable () -> Unit = {
		if (isResumeEnabled && currentRoute == Routes.HISTORY) {
			val expanded = widthClass != WindowWidthSizeClass.Compact
			if (expanded) {
				ExtendedFloatingActionButton(
					onClick = { mainViewModel.openLastReader() },
					icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
					text = { Text(stringResource(R.string.continue_reading)) },
				)
			} else {
				ExtendedFloatingActionButton(
					onClick = { mainViewModel.openLastReader() },
					icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
					text = { Text(stringResource(R.string.continue_reading)) },
				)
			}
		}
	}

	when (widthClass) {
		WindowWidthSizeClass.Expanded -> {
			PermanentNavigationDrawer(
				drawerContent = {
					Box(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
						Text(
							stringResource(R.string.app_name),
							style = MaterialTheme.typography.titleLarge,
							modifier = Modifier.padding(bottom = 12.dp),
						)
					}
					destinations.forEach { dest ->
						NavigationDrawerItem(
							label = {
								Text(
									dest.label,
									fontWeight = if (currentRoute == dest.route) FontWeight.SemiBold else FontWeight.Normal,
								)
							},
							icon = { Icon(dest.icon, contentDescription = null) },
							selected = currentRoute == dest.route,
							onClick = { navigateTop(dest.route) },
							modifier = Modifier.padding(horizontal = 12.dp),
						)
					}
					SecondaryDrawerItems(
						onNavigate = { navController.navigate(it) },
					)
					Box(Modifier.padding(16.dp)) { resumeFab() }
				},
				modifier = Modifier.fillMaxSize(),
			) {
				navHost()
			}
		}
		WindowWidthSizeClass.Medium -> {
			Row(Modifier.fillMaxSize()) {
				if (isTopLevel) {
					NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
						destinations.forEach { dest ->
							NavigationRailItem(
								selected = currentRoute == dest.route,
								onClick = { navigateTop(dest.route) },
								icon = { Icon(dest.icon, contentDescription = null) },
								label = {
									Text(
										dest.label,
										fontWeight = if (currentRoute == dest.route) FontWeight.SemiBold else FontWeight.Normal,
									)
								},
							)
						}
						Box(Modifier.weight(1f))
						resumeFab()
					}
				}
				Box(Modifier.weight(1f)) { navHost() }
			}
		}
		else -> {
			androidx.compose.material3.Scaffold(
				bottomBar = {
					if (isTopLevel) {
						FloatingNavBar(
							destinations = destinations,
							currentRoute = currentRoute,
							onSelect = { navigateTop(it) },
						)
					}
				},
				floatingActionButton = { resumeFab() },
			) { padding ->
				Box(Modifier.fillMaxSize().padding(padding)) { navHost() }
			}
		}
	}
}

/**
 * Compact floating expressive navigation pill: wrap-content width, ~64dp tall,
 * detached primary-container surface. The selected indicator morphs width with
 * the fast spatial spring (0.6 / 800) while colour takes the effects spring
 * (1.0 / 1600) — expressive tokens, not the stock 80dp bar in a padded shell.
 */
@Composable
private fun FloatingNavBar(
	destinations: List<TopDestination>,
	currentRoute: String?,
	onSelect: (String) -> Unit,
) {
	Box(
		modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
		contentAlignment = androidx.compose.ui.Alignment.Center,
	) {
		androidx.compose.material3.Surface(
			color = MaterialTheme.colorScheme.primaryContainer,
			shape = CircleShape,
			shadowElevation = 3.dp,
		) {
			Row(
				modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
				horizontalArrangement = Arrangement.spacedBy(4.dp),
				verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
			) {
				destinations.forEach { dest ->
					val selected = currentRoute == dest.route
					val pillWidth by animateFloatAsState(
						targetValue = if (selected) 52f else 36f,
						animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
						label = "navPillWidth",
					)
					val pillColor by animateColorAsState(
						targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
						animationSpec = spring(dampingRatio = 1f, stiffness = 1600f),
						label = "navPillColor",
					)
					val iconTint by animateColorAsState(
						targetValue = if (selected) {
							MaterialTheme.colorScheme.onPrimary
						} else {
							MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
						},
						animationSpec = spring(dampingRatio = 1f, stiffness = 1600f),
						label = "navIconTint",
					)
					Column(
						modifier = Modifier
							.width(60.dp)
							.clickable { onSelect(dest.route) }
							.padding(vertical = 2.dp),
						horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
						verticalArrangement = Arrangement.spacedBy(2.dp),
					) {
						Box(
							modifier = Modifier
								.size(width = pillWidth.dp, height = 30.dp)
								.clip(CircleShape)
								.background(pillColor),
							contentAlignment = androidx.compose.ui.Alignment.Center,
						) {
							Icon(dest.icon, contentDescription = dest.label, tint = iconTint, modifier = Modifier.size(20.dp))
						}
						Text(
							text = dest.label,
							style = MaterialTheme.typography.labelSmall,
							fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
							color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = if (selected) 1f else 0.78f),
							maxLines = 1,
						)
					}
				}
			}
		}
	}
}

@Composable
private fun SecondaryDrawerItems(onNavigate: (String) -> Unit) {
	val items = listOf(
		Routes.UPDATES to stringResource(R.string.updates),
		Routes.LOCAL to stringResource(R.string.local_manga),
		Routes.BOOKMARKS to stringResource(R.string.bookmarks),
		Routes.SUGGESTIONS to stringResource(R.string.suggestions),
		Routes.SEARCH_HUB to stringResource(R.string.search),
		Routes.SETTINGS to stringResource(R.string.settings),
	)
	items.forEach { (route, label) ->
		NavigationDrawerItem(
			label = { Text(label) },
			selected = false,
			onClick = { onNavigate(route) },
			modifier = Modifier.padding(horizontal = 12.dp),
		)
	}
}

