package org.koitharu.kotatsu.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koitharu.kotatsu.R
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

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text("Discover") },
				actions = {
					IconButton(onClick = onOpenSearch) {
						Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search))
					}
				},
			)
		},
	) { padding ->
		Column(Modifier.fillMaxSize().padding(padding)) {
			SingleChoiceSegmentedButtonRow(
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
			) {
				DiscoverTab.entries.forEachIndexed { index, t ->
					SegmentedButton(
						shape = SegmentedButtonDefaults.itemShape(index = index, count = DiscoverTab.entries.size),
						selected = tab == t,
						onClick = { viewModel.setTab(t) },
						icon = {},
					) { Text(stringResource(t.titleRes)) }
				}
			}
			if (tab == DiscoverTab.TOP) {
				LazyRow(
					contentPadding = PaddingValues(horizontal = 16.dp),
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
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
					modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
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
			MangaListContent(
				models = if (tab == DiscoverTab.TOP) top else forYou,
				listMode = ListMode.GRID,
				onMangaClick = onOpenManga,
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
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.manga_sources)) },
				actions = {
					IconButton(onClick = { viewModel.openRandom() }) {
						Icon(Icons.Filled.Shuffle, contentDescription = stringResource(R.string.random_manga))
					}
				},
			)
		},
	) { padding ->
		MangaListContent(
			models = models,
			listMode = ListMode.LIST,
			modifier = Modifier.padding(padding),
			onMangaClick = onOpenManga,
			onSourceClick = onOpenSource,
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
			Text(
				text = stringResource(R.string.searching_sources_progress, 0),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewModelListScreen(
	title: String,
	viewModel: MangaListViewModel,
	onOpenManga: (Long) -> Unit,
	modifier: Modifier = Modifier,
) {
	val models by viewModel.content.collectAsStateWithLifecycle()
	val mode by viewModel.listMode.collectAsStateWithLifecycle()
	Scaffold(
		topBar = { TopAppBar(title = { Text(title) }) },
		modifier = modifier,
	) { padding ->
		MangaListContent(
			models = models,
			listMode = mode,
			modifier = Modifier.padding(padding),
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


