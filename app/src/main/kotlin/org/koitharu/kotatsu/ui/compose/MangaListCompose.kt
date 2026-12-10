package org.koitharu.kotatsu.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GetApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.model.getTitle
import org.koitharu.kotatsu.core.prefs.ListMode
import org.koitharu.kotatsu.core.ui.widgets.ChipsView
import org.koitharu.kotatsu.discover.ui.DiscoverPlaceholder
import org.koitharu.kotatsu.discover.ui.DiscoverRankedManga
import org.koitharu.kotatsu.discover.ui.DiscoverRowItem
import org.koitharu.kotatsu.explore.ui.model.ExploreButtons
import org.koitharu.kotatsu.explore.ui.model.MangaSourceItem
import org.koitharu.kotatsu.explore.ui.model.RecommendationsItem
import org.koitharu.kotatsu.list.domain.ListFilterOption
import org.koitharu.kotatsu.list.ui.model.ButtonFooter
import org.koitharu.kotatsu.list.ui.model.EmptyHint
import org.koitharu.kotatsu.list.ui.model.EmptyState
import org.koitharu.kotatsu.list.ui.model.ErrorFooter
import org.koitharu.kotatsu.list.ui.model.ErrorState
import org.koitharu.kotatsu.list.ui.model.TipModel
import org.koitharu.kotatsu.list.ui.model.ListHeader
import org.koitharu.kotatsu.list.ui.model.ListModel
import org.koitharu.kotatsu.list.ui.model.LoadingFooter
import org.koitharu.kotatsu.list.ui.model.LoadingState
import org.koitharu.kotatsu.list.ui.model.MangaDetailedListModel
import org.koitharu.kotatsu.list.ui.model.MangaGridModel
import org.koitharu.kotatsu.list.ui.model.MangaListModel
import org.koitharu.kotatsu.list.ui.model.QuickFilter
import org.koitharu.kotatsu.parsers.model.Manga

/**
 * Shared renderer for every manga list in the app. The data layer still produces
 * the original ListModel stream (see MangaListViewModel.content); only the
 * rendering is new Compose. Expressive choices: 20dp card corners, nested 12dp
 * image corners inside 8dp card padding, emphasized selected chips, wavy
 * progress for loading feet.
 */

@Composable
fun MangaCover(
	model: Any?,
	contentDescription: String?,
	modifier: Modifier = Modifier,
	contentScale: ContentScale = ContentScale.Crop,
) {
	val loader = LocalComposeImageLoader.current
	AsyncImage(
		model = model,
		imageLoader = loader,
		contentDescription = contentDescription,
		contentScale = contentScale,
		placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHigh),
		error = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHigh),
		modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
	)
}

fun listModelKey(model: ListModel, index: Int): Any = when (model) {
	is MangaListModel -> "${model.javaClass.simpleName}:${model.id}"
	is ListHeader -> "header:$index:${model.getTextHash()}"
	is EmptyState -> "empty"
	is ErrorState -> "error"
	is LoadingState -> "loading"
	is LoadingFooter -> "loading-footer"
	is MangaSourceItem -> "source:${model.source.name}"
	is RecommendationsItem -> "recs"
	is QuickFilter -> "quick-filter"
	else -> "${model.javaClass.simpleName}:$index"
}

private fun ListHeader.getTextHash(): Int = payload?.hashCode() ?: badge?.hashCode() ?: 0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaListContent(
	models: List<ListModel>,
	listMode: ListMode,
	modifier: Modifier = Modifier,
	isRefreshing: Boolean = false,
	onRefresh: (() -> Unit)? = null,
	onRetry: () -> Unit = {},
	onMangaClick: (Manga) -> Unit,
	onSourceClick: (MangaSourceItem) -> Unit = {},
	onQuickFilterClick: (ChipsView.ChipModel) -> Unit = {},
	onLoadMore: (() -> Unit)? = null,
	onRandomClick: () -> Unit = {},
) {
	val content: @Composable () -> Unit = {
		if (listMode == ListMode.GRID) {
			LazyVerticalGrid(
				columns = GridCells.Adaptive(minSize = 132.dp),
				contentPadding = PaddingValues(16.dp),
				horizontalArrangement = Arrangement.spacedBy(12.dp),
				verticalArrangement = Arrangement.spacedBy(16.dp),
				modifier = Modifier.fillMaxSize(),
			) {
				models.forEachIndexed { index, model ->
					val fullSpan = model !is MangaListModel && model !is MangaSourceItem
					item(
						key = listModelKey(model, index),
						span = { if (fullSpan) GridItemSpan(maxLineSpan) else GridItemSpan(1) },
					) {
						MangaListModelItem(
							model = model,
							listMode = listMode,
							onMangaClick = onMangaClick,
							onSourceClick = onSourceClick,
							onRetry = onRetry,
							onQuickFilterClick = onQuickFilterClick,
							onLoadMore = onLoadMore,
							onRandomClick = onRandomClick,
						)
					}
				}
			}
		} else {
			LazyColumn(
				contentPadding = PaddingValues(16.dp),
				verticalArrangement = Arrangement.spacedBy(10.dp),
				modifier = Modifier.fillMaxSize(),
			) {
				models.forEachIndexed { index, model ->
					item(key = listModelKey(model, index)) {
						MangaListModelItem(
							model = model,
							listMode = listMode,
							onMangaClick = onMangaClick,
							onSourceClick = onSourceClick,
							onRetry = onRetry,
							onQuickFilterClick = onQuickFilterClick,
							onLoadMore = onLoadMore,
							onRandomClick = onRandomClick,
						)
					}
				}
				if (onLoadMore != null) {
					item {
						Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
							Button(onClick = onLoadMore) { Text(stringResource(R.string.read_more)) }
						}
					}
				}
			}
		}
	}
	if (onRefresh != null) {
		PullToRefreshBox(
			isRefreshing = isRefreshing,
			onRefresh = onRefresh,
			modifier = modifier.fillMaxSize(),
		) { content() }
	} else {
		Box(modifier.fillMaxSize()) { content() }
	}
}

@Composable
private fun MangaListModelItem(
	model: ListModel,
	listMode: ListMode,
	onMangaClick: (Manga) -> Unit,
	onSourceClick: (MangaSourceItem) -> Unit,
	onRetry: () -> Unit,
	onQuickFilterClick: (ChipsView.ChipModel) -> Unit,
	onLoadMore: (() -> Unit)?,
	onRandomClick: () -> Unit,
) {
	when (model) {
		is MangaGridModel -> if (listMode == ListMode.GRID) {
			MangaGridCard(model, onClick = { onMangaClick(model.manga) })
		} else {
			MangaRow(model = model, subtitle = null, onClick = { onMangaClick(model.manga) })
		}
		is MangaDetailedListModel -> MangaRow(
			model = model,
			subtitle = model.subtitle,
			onClick = { onMangaClick(model.manga) },
		)
		is MangaListModel -> MangaRow(model = model, subtitle = null, onClick = { onMangaClick(model.manga) })
		is MangaSourceItem -> SourceRow(model, onClick = { onSourceClick(model) })
		is ListHeader -> ListHeaderRow(model)
		is EmptyState -> EmptyStateBox(model)
		is ErrorState -> ErrorStateBox(model, onRetry)
		is LoadingState, is LoadingFooter -> LoadingBox(model)
		is QuickFilter -> QuickFilterRow(model, onQuickFilterClick)
		is RecommendationsItem -> RecommendationsRow(model, onMangaClick)
		is DiscoverRowItem -> DiscoverSectionRow(model, onMangaClick)
		is DiscoverRankedManga -> RankedMangaTile(model, onClick = { onMangaClick(model.manga) })
		is DiscoverPlaceholder -> Box(
			Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(20.dp))
				.background(MaterialTheme.colorScheme.surfaceContainerHigh),
		)
		is EmptyHint -> EmptyStateBox(model.toState())
		is ExploreButtons -> ExploreButtonsRow(model, onRandomClick)
		is TipModel -> TipRow(model)
		is ButtonFooter -> ButtonFooterRow(model, onClick = onLoadMore ?: onRetry)
		is ErrorFooter -> ErrorFooterRow(model, onRetry)
		else -> InfoPlaceholder(model)
	}
}

@Composable
fun MangaGridCard(model: MangaGridModel, onClick: () -> Unit) {
	val context = LocalContext.current
	Card(
		onClick = onClick,
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
		elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
		modifier = Modifier.fillMaxWidth(),
	) {
		Column(
			modifier = Modifier.padding(8.dp),
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			Box {
				MangaCover(
					model = model.coverUrl,
					contentDescription = model.title,
					modifier = Modifier
						.fillMaxWidth()
						.aspectRatio(3f / 4f)
						.clip(RoundedCornerShape(16.dp)),
				)
				if (model.counter > 0) {
					Surface(
						color = MaterialTheme.colorScheme.tertiaryContainer,
						contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
						shape = androidx.compose.foundation.shape.CircleShape,
						modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
					) {
						Text(
							text = model.counter.toString(),
							style = MaterialTheme.typography.labelMedium,
							modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
						)
					}
				}
				if (model.isFavorite || model.isSaved) {
					Surface(
						color = MaterialTheme.colorScheme.primaryContainer,
						contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
						shape = androidx.compose.foundation.shape.CircleShape,
						modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp),
					) {
						Box(contentAlignment = Alignment.Center) {
							Icon(
								imageVector = if (model.isFavorite) Icons.Filled.Favorite else Icons.Filled.GetApp,
								contentDescription = null,
								modifier = Modifier.size(18.dp),
							)
						}
					}
				}
			}
			Column(
				modifier = Modifier.padding(horizontal = 6.dp),
				verticalArrangement = Arrangement.spacedBy(2.dp),
			) {
				Text(
					text = model.title,
					style = MaterialTheme.typography.titleSmall,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
				)
				Text(
					text = model.source.getTitle(context),
					style = MaterialTheme.typography.labelMedium,
					color = MaterialTheme.colorScheme.primary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
			val progress = model.progress
			if (progress != null && progress.isValid()) {
				androidx.compose.material3.LinearWavyProgressIndicator(
					progress = { progress.percent.coerceIn(0f, 1f) },
					modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
				)
			}
		}
	}
}

@Composable
fun MangaRow(model: MangaListModel, subtitle: String?, onClick: () -> Unit) {
	val context = LocalContext.current
	val detailed = model as? MangaDetailedListModel
	val isFavorite = detailed?.isFavorite ?: (model as? MangaGridModel)?.isFavorite ?: false
	Card(
		onClick = onClick,
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(12.dp),
			horizontalArrangement = Arrangement.spacedBy(14.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			MangaCover(
				model = model.coverUrl,
				contentDescription = model.title,
				modifier = Modifier.size(width = 62.dp, height = 84.dp)
					.clip(RoundedCornerShape(12.dp)),
			)
			Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
				Text(
					text = model.title,
					style = MaterialTheme.typography.titleMedium,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
				)
				val sub = subtitle ?: model.manga.tags.take(3).joinToString { it.title }
				if (sub.isNotBlank()) {
					Text(
						text = sub,
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
					)
				}
				Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
					Surface(
						color = MaterialTheme.colorScheme.secondaryContainer,
						contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
						shape = androidx.compose.foundation.shape.CircleShape,
					) {
						Text(
							text = model.source.getTitle(context),
							style = MaterialTheme.typography.labelSmall,
							modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
						)
					}
					if (model.counter > 0) {
						Surface(
							color = MaterialTheme.colorScheme.tertiaryContainer,
							contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
							shape = androidx.compose.foundation.shape.CircleShape,
						) {
							Text(
								text = model.counter.toString(),
								style = MaterialTheme.typography.labelSmall,
								modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
							)
						}
					}
				}
				val progress = detailed?.progress ?: (model as? MangaGridModel)?.progress
				if (progress != null && progress.isValid()) {
					androidx.compose.material3.LinearWavyProgressIndicator(
						progress = { progress.percent.coerceIn(0f, 1f) },
						modifier = Modifier.fillMaxWidth(),
					)
				}
			}
			if (isFavorite) {
				Surface(
					color = MaterialTheme.colorScheme.primaryContainer,
					contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
					shape = androidx.compose.foundation.shape.CircleShape,
					modifier = Modifier.size(38.dp),
				) {
					Box(contentAlignment = Alignment.Center) {
						Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(20.dp))
					}
				}
			}
		}
	}
}

@Composable
fun SourceRow(item: MangaSourceItem, onClick: () -> Unit) {
	val context = LocalContext.current
	Card(
		onClick = onClick,
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(14.dp),
			horizontalArrangement = Arrangement.spacedBy(14.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Surface(
				color = MaterialTheme.colorScheme.secondaryContainer,
				contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
				shape = RoundedCornerShape(16.dp),
				modifier = Modifier.size(52.dp),
			) {
				Box(contentAlignment = Alignment.Center) {
					Text(
						text = item.source.name.take(1).uppercase(),
						style = MaterialTheme.typography.titleLarge,
					)
				}
			}
			Column(Modifier.weight(1f)) {
				Text(item.source.getTitle(context), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
				Text(
					text = when {
						!item.source.isEnabled -> stringResource(R.string.source_disabled)
						item.source.isPinned -> stringResource(R.string.source_pinned)
						else -> item.source.name
					},
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}
		}
	}
}

@Composable
private fun ListHeaderRow(header: ListHeader) {
	val context = LocalContext.current
	val text = header.getText(context)?.toString().orEmpty()
	if (text.isBlank()) return
	Row(
		modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Surface(
			color = MaterialTheme.colorScheme.primary,
			shape = RoundedCornerShape(4.dp),
			modifier = Modifier.size(width = 5.dp, height = 26.dp),
		) {}
		Text(text, style = MaterialTheme.typography.titleLarge)
		header.badge?.let { badge ->
			Surface(
				color = MaterialTheme.colorScheme.tertiaryContainer,
				contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
				shape = androidx.compose.foundation.shape.CircleShape,
			) {
				Text(badge, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
			}
		}
	}
}

@Composable
private fun EmptyStateBox(state: EmptyState) {
	Surface(
		color = MaterialTheme.colorScheme.surfaceContainerHigh,
		shape = RoundedCornerShape(32.dp),
		modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
	) {
		Column(
			modifier = Modifier.padding(horizontal = 28.dp, vertical = 36.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			Surface(
				color = MaterialTheme.colorScheme.tertiaryContainer,
				contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
				shape = androidx.compose.foundation.shape.CircleShape,
				modifier = Modifier.size(80.dp),
			) {
				Box(contentAlignment = Alignment.Center) {
					ResIcon(state.icon, Modifier.size(40.dp))
				}
			}
			if (state.textPrimary != 0) {
				Text(
					stringResource(state.textPrimary),
					style = MaterialTheme.typography.headlineSmall,
					textAlign = androidx.compose.ui.text.style.TextAlign.Center,
				)
			}
			if (state.textSecondary != 0) {
				Text(
					stringResource(state.textSecondary),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					textAlign = androidx.compose.ui.text.style.TextAlign.Center,
				)
			}
		}
	}
}

@Composable
private fun ErrorStateBox(state: ErrorState, onRetry: () -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(10.dp),
	) {
		ResIcon(state.icon, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.error)
		Text(stringResource(R.string.error_occurred), style = MaterialTheme.typography.headlineSmall)
		val message = state.exception.message
		if (!message.isNullOrBlank()) {
			Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
		if (state.canRetry) {
			Button(onClick = onRetry) {
				Text(stringResource(if (state.buttonText != 0) state.buttonText else R.string.retry))
			}
		}
	}
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingBox(model: ListModel) {
	Column(
		modifier = Modifier.fillMaxWidth().padding(24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		// Morphing-shape expressive loading indicator (material3 1.5, still experimental API).
		androidx.compose.material3.ContainedLoadingIndicator(Modifier.size(64.dp))
		val res = (model as? LoadingState)?.textResId ?: 0
		if (res != 0) {
			Text(stringResource(res), color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
	}
}

@Composable
private fun QuickFilterRow(filter: QuickFilter, onClick: (ChipsView.ChipModel) -> Unit) {
	LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
		items(filter.items) { chip ->
			val label = chip.title?.toString() ?: stringResource(chip.titleResId)
			FilterChip(
				selected = chip.isChecked,
				onClick = { onClick(chip) },
				label = {
					Text(
						label,
						fontWeight = if (chip.isChecked) {
							androidx.compose.ui.text.font.FontWeight.Bold
						} else {
							androidx.compose.ui.text.font.FontWeight.Normal
						},
					)
				},
			)
		}
	}
}

@Composable
private fun RecommendationsRow(item: RecommendationsItem, onMangaClick: (Manga) -> Unit) {
	LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
		items(item.manga) { m ->
			Box(Modifier.size(width = 110.dp, height = 150.dp).clickable { onMangaClick(m.manga) }) {
				MangaCover(m.coverUrl, m.title, Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)))
			}
		}
	}
}

@Composable
private fun DiscoverSectionRow(item: DiscoverRowItem, onMangaClick: (Manga) -> Unit) {
	val context = LocalContext.current
	Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
		val title = item.titleText ?: if (item.title != 0) {
			if (item.titleArgument != null) context.getString(item.title, item.titleArgument) else context.getString(item.title)
		} else {
			""
		}
		if (title.isNotBlank()) {
			Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
		}
		if (item.isLoading) {
			androidx.compose.material3.LinearWavyProgressIndicator(Modifier.fillMaxWidth())
		}
		LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
			items(item.items) { child ->
				when (child) {
					is MangaListModel -> Column(
						modifier = Modifier.size(width = 118.dp, height = 190.dp).clickable { onMangaClick(child.manga) },
						verticalArrangement = Arrangement.spacedBy(6.dp),
					) {
						MangaCover(child.coverUrl, child.title, Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(20.dp)))
						Text(child.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
					}
					is DiscoverRankedManga -> RankedMangaTile(child, onClick = { onMangaClick(child.manga) })
					else -> Box(Modifier.size(48.dp))
				}
			}
		}
	}
}

@Composable
private fun RankedMangaTile(item: DiscoverRankedManga, onClick: () -> Unit) {
	Column(
		modifier = Modifier.size(width = 118.dp, height = 190.dp).clickable(onClick = onClick),
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		Box {
			MangaCover(item.manga.coverUrl, item.manga.title, Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(20.dp)))
			Surface(
				color = MaterialTheme.colorScheme.tertiaryContainer,
				contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
				shape = RoundedCornerShape(12.dp),
				modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
			) {
				Text("#${item.rank}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
			}
		}
		Text(item.manga.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
	}
}

@Composable
private fun ExploreButtonsRow(model: ExploreButtons, onRandomClick: () -> Unit) {
	Card(
		shape = RoundedCornerShape(20.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(14.dp),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(
				text = model.activePresetName ?: stringResource(R.string.manga_sources),
				style = MaterialTheme.typography.titleSmall,
				modifier = Modifier.weight(1f),
			)
			Button(onClick = onRandomClick, enabled = !model.isRandomLoading, shape = RoundedCornerShape(16.dp)) {
				Text(stringResource(R.string.random_manga))
			}
		}
	}
}

@Composable
private fun TipRow(model: TipModel) {
	Card(
		shape = RoundedCornerShape(20.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
			ResIcon(model.icon, Modifier.size(28.dp))
			Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
				if (model.title != 0) {
					Text(stringResource(model.title), style = MaterialTheme.typography.titleSmall)
				}
				if (model.text != 0) {
					Text(
						stringResource(model.text),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}
		}
	}
}

@Composable
private fun ButtonFooterRow(model: ButtonFooter, onClick: () -> Unit) {
	Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
		Button(onClick = onClick, shape = RoundedCornerShape(20.dp)) {
			Text(stringResource(if (model.textResId != 0) model.textResId else R.string.read_more))
		}
	}
}

@Composable
private fun ErrorFooterRow(model: ErrorFooter, onRetry: () -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth().padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		val message = model.exception.message
		if (!message.isNullOrBlank()) {
			Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
		}
		Button(onClick = onRetry, shape = RoundedCornerShape(20.dp)) {
			Text(stringResource(R.string.retry))
		}
	}
}

@Composable
private fun InfoPlaceholder(model: ListModel) {
	// Model kinds without a dedicated renderer (tips, buttons, footers) degrade to a
	// neutral row instead of crashing the whole list.
	AssistChip(onClick = {}, label = { Text(model.javaClass.simpleName) })
}

@Composable
fun ResIcon(@DrawableRes resId: Int, modifier: Modifier = Modifier, tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
	if (resId != 0) {
		Icon(painter = painterResource(resId), contentDescription = null, modifier = modifier, tint = tint)
	}
}

/** Helper for screens: pass ListFilterOption out of a chip. */
fun quickFilterOption(chip: ChipsView.ChipModel): ListFilterOption? = chip.data as? ListFilterOption


