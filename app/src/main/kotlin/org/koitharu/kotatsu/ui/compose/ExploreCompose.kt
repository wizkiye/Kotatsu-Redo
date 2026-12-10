package org.koitharu.kotatsu.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.model.getTitle
import org.koitharu.kotatsu.core.prefs.ListMode
import org.koitharu.kotatsu.discover.domain.DiscoverWindow
import org.koitharu.kotatsu.discover.ui.DiscoverTab
import org.koitharu.kotatsu.discover.ui.DiscoverViewModel
import org.koitharu.kotatsu.explore.ui.ExploreViewModel
import org.koitharu.kotatsu.explore.ui.model.MangaSourceItem
import org.koitharu.kotatsu.list.ui.MangaListViewModel
import org.koitharu.kotatsu.list.ui.model.MangaListModel
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.search.ui.multi.SearchResultsListModel
import org.koitharu.kotatsu.search.ui.multi.SearchViewModel

/**
 * Discover (For you / Top charts), Sources (explore), multi-source search.
 * All three render the original ViewModels' ListModel streams.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
	onOpenManga: (Manga) -> Unit,
	onOpenSearch: () -> Unit,
	viewModel: DiscoverViewModel = hiltViewModel(),
) {
	val tab by viewModel.tab.collectAsStateWithLifecycle()
	val window by viewModel.window.collectAsStateWithLifecycle()
	val chips by viewModel.chips.collectAsStateWithLifecycle()
	val filter by viewModel.filter.collectAsStateWithLifecycle()
	val forYou by viewModel.forYouContent.collectAsStateWithLifecycle()
	val top by viewModel.topContent.collectAsStateWithLifecycle()
	val context = LocalContext.current
	val currentModels = if (tab == DiscoverTab.TOP) top else forYou
	val heroModels = remember(currentModels) {
		val all = mutableListOf<MangaListModel>()
		for (m in currentModels) {
			when (m) {
				is MangaListModel -> all += m
				is org.koitharu.kotatsu.discover.ui.DiscoverRowItem -> all += m.items.filterIsInstance<MangaListModel>()
				else -> {}
			}
		}
		all.distinctBy { it.id }.take(5)
	}
	val hero: MangaListModel? = heroModels.firstOrNull()

	Column(Modifier.fillMaxSize()) {
		Surface(
			color = MaterialTheme.colorScheme.primaryContainer,
			shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
			modifier = Modifier.fillMaxWidth(),
		) {
			Row(
				modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 20.dp),
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = "Discover",
					style = MaterialTheme.typography.displaySmall,
					color = MaterialTheme.colorScheme.onPrimaryContainer,
					modifier = Modifier.weight(1f),
				)
				Surface(
					color = MaterialTheme.colorScheme.surfaceContainerLowest,
					shape = androidx.compose.foundation.shape.CircleShape,
					shadowElevation = 3.dp,
					modifier = Modifier.size(48.dp).clickable { onOpenSearch() },
				) {
					Box(contentAlignment = Alignment.Center) {
						Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search), tint = MaterialTheme.colorScheme.primary)
					}
				}
			}
		}
		// Expressive connected button group: toggle buttons morph shape on selection (material3 1.5).
		androidx.compose.foundation.layout.FlowRow(
			modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
			horizontalArrangement = Arrangement.spacedBy(androidx.compose.material3.ButtonGroupDefaults.ConnectedSpaceBetween),
			verticalArrangement = Arrangement.spacedBy(2.dp),
		) {
			ToggleButton(
				checked = tab == DiscoverTab.FOR_YOU,
				onCheckedChange = { viewModel.setTab(DiscoverTab.FOR_YOU) },
				shapes = androidx.compose.material3.ButtonGroupDefaults.connectedLeadingButtonShapes(),
				modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
			) {
				Text(stringResource(DiscoverTab.FOR_YOU.titleRes))
			}
			ToggleButton(
				checked = tab == DiscoverTab.TOP,
				onCheckedChange = { viewModel.setTab(DiscoverTab.TOP) },
				shapes = androidx.compose.material3.ButtonGroupDefaults.connectedTrailingButtonShapes(),
				modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
			) {
				Text(stringResource(DiscoverTab.TOP.titleRes))
			}
		}
		if (tab == DiscoverTab.TOP) {
			LazyRow(
				contentPadding = PaddingValues(horizontal = 16.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
			) {
				items(DiscoverWindow.entries) { w ->
					FilterChip(
						selected = window == w,
						onClick = { viewModel.setWindow(w) },
						label = { Text(stringResource(w.titleRes)) },
					)
				}
			}
		}
		if (chips.genres.isNotEmpty()) {
			LazyRow(
				contentPadding = PaddingValues(horizontal = 16.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
			) {
				items(chips.genres) { genre ->
					FilterChip(
						selected = filter.genre == genre,
						onClick = { viewModel.toggleGenre(genre) },
						label = { Text(genre) },
					)
				}
			}
		}
		if (heroModels.size > 1) {
			// Expressive hero carousel (material3 1.5): centered hero item with flanking peeks.
			val carouselState = androidx.compose.material3.carousel.rememberCarouselState { heroModels.size }
			androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel(
				state = carouselState,
				modifier = Modifier.fillMaxWidth().height(240.dp).padding(vertical = 10.dp),
				contentPadding = PaddingValues(horizontal = 16.dp),
			) { index ->
				val item = heroModels[index]
				Box(
					modifier = Modifier
						.fillMaxSize()
						.clip(RoundedCornerShape(32.dp))
						.clickable { onOpenManga(item.manga) },
				) {
					MangaCover(item.coverUrl, item.title, Modifier.fillMaxSize())
					Box(
						Modifier.fillMaxSize().background(
							Brush.verticalGradient(
								colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)),
								startY = 300f,
							),
						),
					)
					Column(
						modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
						verticalArrangement = Arrangement.spacedBy(8.dp),
					) {
						Surface(
							color = MaterialTheme.colorScheme.tertiaryContainer,
							contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
							shape = androidx.compose.foundation.shape.CircleShape,
						) {
							Text(
								if (index == 0) "FEATURED" else item.source.getTitle(context).uppercase(),
								style = MaterialTheme.typography.labelSmall,
								modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
							)
						}
						Text(
							item.title,
							style = MaterialTheme.typography.headlineSmall,
							color = Color.White,
							maxLines = 2,
							overflow = TextOverflow.Ellipsis,
						)
					}
				}
			}
		} else if (hero != null) {
			FeaturedMangaCard(
				model = hero,
				sourceLabel = hero.source.getTitle(context),
				onClick = { onOpenManga(hero.manga) },
				modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
			)
		}
		MangaListContent(
			models = currentModels,
			listMode = ListMode.GRID,
			onMangaClick = onOpenManga,
		)
	}
}

/** Hero moment #1: full-bleed featured cover with scrim, tertiary badge, emphasized title. */
@Composable
private fun FeaturedMangaCard(
	model: MangaListModel,
	sourceLabel: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	Box(
		modifier = modifier
			.fillMaxWidth()
			.height(216.dp)
			.clip(RoundedCornerShape(32.dp))
			.clickable { onClick() },
	) {
		MangaCover(
			model = model.coverUrl,
			contentDescription = model.title,
			modifier = Modifier.fillMaxSize(),
		)
		Box(
			Modifier.fillMaxSize().background(
				Brush.verticalGradient(
					colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)),
					startY = 260f,
				),
			),
		)
		Column(
			modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			Surface(
				color = MaterialTheme.colorScheme.tertiaryContainer,
				contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
				shape = androidx.compose.foundation.shape.CircleShape,
			) {
				Text(
					"FEATURED",
					style = MaterialTheme.typography.labelSmall,
					modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
				)
			}
			Text(
				model.title,
				style = MaterialTheme.typography.headlineSmall,
				color = Color.White,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis,
			)
			Text(
				if (model.counter > 0) "$sourceLabel · ${model.counter}" else sourceLabel,
				style = MaterialTheme.typography.bodyMedium,
				color = Color.White.copy(alpha = 0.85f),
			)
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesScreen(
	onOpenSource: (MangaSourceItem) -> Unit,
	onOpenManga: (Manga) -> Unit,
	viewModel: ExploreViewModel = hiltViewModel(),
) {
	val models by viewModel.content.collectAsStateWithLifecycle()
	LaunchedEffect(viewModel) {
		viewModel.onOpenManga.collect { event ->
			event?.consume(object : kotlinx.coroutines.flow.FlowCollector<Manga> {
				override suspend fun emit(value: Manga) = onOpenManga(value)
			})
		}
	}
	Column(Modifier.fillMaxSize()) {
		Surface(
			color = MaterialTheme.colorScheme.primaryContainer,
			shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
			modifier = Modifier.fillMaxWidth(),
		) {
			Row(
				modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 20.dp),
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = stringResource(R.string.manga_sources),
					style = MaterialTheme.typography.displaySmall,
					color = MaterialTheme.colorScheme.onPrimaryContainer,
					modifier = Modifier.weight(1f),
				)
				Surface(
					color = MaterialTheme.colorScheme.tertiaryContainer,
					contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
					shape = androidx.compose.foundation.shape.CircleShape,
					shadowElevation = 3.dp,
					modifier = Modifier.size(48.dp).clickable { viewModel.openRandom() },
				) {
					Box(contentAlignment = Alignment.Center) {
						Icon(Icons.Filled.Shuffle, contentDescription = stringResource(R.string.random_manga))
					}
				}
			}
		}
		MangaListContent(
			models = models,
			listMode = ListMode.LIST,
			modifier = Modifier.fillMaxSize(),
			onMangaClick = onOpenManga,
			onSourceClick = onOpenSource,
			onRandomClick = { viewModel.openRandom() },
		)
	}
}

@Composable
fun SearchHubScreen(
	onSubmitQuery: (String) -> Unit,
) {
	var query by remember { mutableStateOf("") }
	Scaffold(
		topBar = {
			TopAppBar(title = { Text(stringResource(R.string.search_manga)) })
		},
	) { padding ->
		Column(
			modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			OutlinedTextField(
				value = query,
				onValueChange = { query = it },
				label = { Text(stringResource(R.string.search_manga)) },
				leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
				shape = RoundedCornerShape(20.dp),
				modifier = Modifier.fillMaxWidth(),
				singleLine = true,
			)
			Button(
				onClick = { onSubmitQuery(query.trim()) },
				enabled = query.isNotBlank(),
				shape = RoundedCornerShape(20.dp),
				modifier = Modifier.fillMaxWidth(),
			) {
				Text(stringResource(R.string.search))
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
	onBack: () -> Unit,
	onOpenManga: (Long) -> Unit,
	viewModel: SearchViewModel = hiltViewModel(),
) {
	val models by viewModel.list.collectAsStateWithLifecycle()
	val context = LocalContext.current
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.search_results)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.Filled.Search, contentDescription = stringResource(android.R.string.cancel))
					}
				},
			)
		},
	) { padding ->
		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(padding),
			contentPadding = PaddingValues(16.dp),
			verticalArrangement = Arrangement.spacedBy(18.dp),
		) {
			val sections = models.filterIsInstance<SearchResultsListModel>()
			if (sections.isEmpty()) {
				item {
					androidx.compose.material3.LinearWavyProgressIndicator(Modifier.fillMaxWidth().padding(24.dp))
				}
			}
			items(sections, key = { "sec:${it.source.name}:${it.titleResId}" }) { section ->
				Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
					Text(
						text = section.getTitle(context),
						style = MaterialTheme.typography.titleLarge,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
					)
					val message = section.error?.message
					if (!message.isNullOrBlank()) {
						Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
					}
					if (section.list.isNotEmpty()) {
						LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
							items(section.list) { m: MangaListModel ->
								Column(
									modifier = Modifier.width(110.dp).clickable { onOpenManga(m.id) },
									verticalArrangement = Arrangement.spacedBy(6.dp),
								) {
									MangaCover(m.coverUrl, m.title, Modifier.size(width = 110.dp, height = 146.dp).clip(RoundedCornerShape(20.dp)))
									Text(m.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
								}
							}
						}
					}
				}
			}
			item {
				Button(
					onClick = { viewModel.continueSearch() },
					shape = RoundedCornerShape(20.dp),
					modifier = Modifier.fillMaxWidth(),
				) { Text(stringResource(R.string.read_more)) }
			}
		}
	}
}

/** Common top-level list screen backed by any [MangaListViewModel] (history, favourites, updates, local, …). */
/**
 * Expressive colour-block header: primary-container sheet with 32dp bottom
 * corners, display-size title, and a search pill floating over its edge.
 */
@Composable
fun ExpressiveScreenHeader(
	title: String,
	onOpenSearch: (() -> Unit)? = null,
) {
	Column(Modifier.fillMaxWidth()) {
		Box(Modifier.fillMaxWidth()) {
			Surface(
				color = MaterialTheme.colorScheme.primaryContainer,
				shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
				modifier = Modifier.fillMaxWidth(),
			) {
				Text(
					title,
					style = MaterialTheme.typography.displaySmall,
					color = MaterialTheme.colorScheme.onPrimaryContainer,
					modifier = Modifier.padding(
						start = 20.dp,
						end = 20.dp,
						top = 20.dp,
						bottom = if (onOpenSearch != null) 80.dp else 20.dp,
					),
				)
			}
			if (onOpenSearch != null) {
				Surface(
					color = MaterialTheme.colorScheme.surfaceContainerLowest,
					shape = androidx.compose.foundation.shape.CircleShape,
					shadowElevation = 3.dp,
					modifier = Modifier
						.align(Alignment.BottomCenter)
						.padding(start = 20.dp, end = 20.dp, bottom = 14.dp)
						.fillMaxWidth()
						.clickable { onOpenSearch() },
				) {
					Row(
						modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
						horizontalArrangement = Arrangement.spacedBy(12.dp),
						verticalAlignment = Alignment.CenterVertically,
					) {
						Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
						Text(
							stringResource(R.string.search_manga),
							style = MaterialTheme.typography.bodyLarge,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
						)
					}
				}
			}
		}
		if (onOpenSearch != null) {
			androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
		} else {
			androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
		}
	}
}

/** Common top-level list screen backed by any [MangaListViewModel] (history, favourites, updates, local, …). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewModelListScreen(
	title: String,
	viewModel: MangaListViewModel,
	onOpenManga: (Long) -> Unit,
	modifier: Modifier = Modifier,
	onOpenSearch: (() -> Unit)? = null,
) {
	val models by viewModel.content.collectAsStateWithLifecycle()
	val mode by viewModel.listMode.collectAsStateWithLifecycle()
	Column(modifier.fillMaxSize()) {
		ExpressiveScreenHeader(title = title, onOpenSearch = onOpenSearch)
		MangaListContent(
			models = models,
			listMode = mode,
			onRefresh = { viewModel.onRefresh() },
			onRetry = { viewModel.onRetry() },
			onMangaClick = { onOpenManga(it.id) },
			onQuickFilterClick = { chip ->
				(viewModel as? org.koitharu.kotatsu.list.domain.QuickFilterListener)?.let { listener ->
					quickFilterOption(chip)?.let { option -> listener.setFilterOption(option, !chip.isChecked) }
				}
			},
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteListScreen(
	onBack: () -> Unit,
	onOpenManga: (Long) -> Unit,
	viewModel: org.koitharu.kotatsu.remotelist.ui.RemoteListViewModel = hiltViewModel(),
) {
	val models by viewModel.content.collectAsStateWithLifecycle()
	val mode by viewModel.listMode.collectAsStateWithLifecycle()
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(viewModel.source.name) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.Filled.Search, contentDescription = stringResource(android.R.string.cancel))
					}
				},
			)
		},
	) { padding ->
		MangaListContent(
			models = models,
			listMode = mode,
			modifier = Modifier.padding(padding),
			onRefresh = { viewModel.onRefresh() },
			onRetry = { viewModel.onRetry() },
			onMangaClick = { onOpenManga(it.id) },
			onLoadMore = { viewModel.loadNextPage() },
		)
	}
}


