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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.util.ext.mangaSourceExtra
import org.koitharu.kotatsu.parsers.model.MangaSource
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
	source: MangaSource? = null,
) {
	val loader = LocalComposeImageLoader.current
	val context = LocalContext.current
	// Original app tags every cover request with its source (mangaSourceExtra):
	// without it the header interceptor cannot attach parser headers/cookies.
	val request = remember(model, source, context) {
		if (model == null) {
			null
		} else {
			ImageRequest.Builder(context)
				.data(model)
				.apply { if (source != null) mangaSourceExtra(source) }
				.build()
		}
	}
	AsyncImage(
		model = request,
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
				columns = GridCells.Adaptive(minSize = 140.dp),
				contentPadding = PaddingValues(6.dp),
				horizontalArrangement = Arrangement.spacedBy(4.dp),
				verticalArrangement = Arrangement.spacedBy(8.dp),
				modifier = Modifier.fillMaxSize(),
			) {
				models.forEachIndexed { index, model ->
					val fullSpan = model !is MangaListModel && model !is MangaSourceItem &&
						model !is DiscoverRankedManga && model !is DiscoverPlaceholder
					item(
						key = listModelKey(model, index),
						span = { if (fullSpan) GridItemSpan(maxLineSpan) else GridItemSpan(1) },
					) {
						Box(Modifier.animateItem()) {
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
			}
		} else {
			LazyColumn(
				contentPadding = PaddingValues(16.dp),
				verticalArrangement = Arrangement.spacedBy(10.dp),
				modifier = Modifier.fillMaxSize(),
			) {
				models.forEachIndexed { index, model ->
					item(key = listModelKey(model, index)) {
						Box(Modifier.animateItem()) {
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
fun MangaCoverTile(
	model: MangaListModel,
	progress: org.koitharu.kotatsu.list.domain.ReadingProgress?,
	isFavorite: Boolean,
	modifier: Modifier = Modifier,
	onClick: () -> Unit,
) {
	Column(
		modifier = modifier.clickable(onClick = onClick).padding(3.dp),
		verticalArrangement = Arrangement.spacedBy(3.dp),
	) {
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.aspectRatio(3f / 4f)
				.clip(RoundedCornerShape(16.dp))
				.background(MaterialTheme.colorScheme.surfaceContainer),
		) {
			MangaCover(
				model = model.coverUrl,
				contentDescription = model.title,
				source = model.source,
				modifier = Modifier.fillMaxSize(),
			)
			// Expressive scrim (original MangaGridItemAD): 72dp bottom fade, white title over artwork.
			Box(
				Modifier.fillMaxWidth().height(72.dp).align(Alignment.BottomCenter)
					.background(
						Brush.verticalGradient(
							colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
						),
					),
			)
			Row(
				modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
				horizontalArrangement = Arrangement.spacedBy(4.dp),
				verticalAlignment = Alignment.CenterVertically,
			) {
				if (model.counter > 0) {
					Surface(
						color = MaterialTheme.colorScheme.error,
						contentColor = MaterialTheme.colorScheme.onError,
						shape = androidx.compose.foundation.shape.CircleShape,
					) {
						Text(
							text = model.counter.toString(),
							style = MaterialTheme.typography.labelSmall,
							modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
						)
					}
				}
				if (isFavorite) {
					Surface(
						color = MaterialTheme.colorScheme.tertiaryContainer,
						contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
						shape = androidx.compose.foundation.shape.CircleShape,
						modifier = Modifier.size(22.dp),
					) {
						Box(contentAlignment = Alignment.Center) {
							Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(13.dp))
						}
					}
				}
			}
			if (progress != null && progress.isValid()) {
				Box(
					modifier = Modifier
						.align(Alignment.TopEnd)
						.padding(8.dp)
						.size(32.dp)
						.clip(androidx.compose.foundation.shape.CircleShape)
						.background(Color.Black.copy(alpha = 0.35f)),
					contentAlignment = Alignment.Center,
				) {
					androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
						val stroke = 3.dp.toPx()
						drawArc(
							color = Color.White.copy(alpha = 0.45f),
							startAngle = -90f,
							sweepAngle = 360f,
							useCenter = false,
							style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
						)
						drawArc(
							color = Color.White,
							startAngle = -90f,
							sweepAngle = 360f * progress.percent.coerceIn(0f, 1f),
							useCenter = false,
							style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
						)
					}
				}
			}
			Text(
				text = model.title,
				style = MaterialTheme.typography.titleMedium.copy(
					color = Color.White,
					shadow = androidx.compose.ui.graphics.Shadow(
						color = Color(0xB3000000),
						offset = androidx.compose.ui.geometry.Offset(0f, 1f),
						blurRadius = 3f,
					),
				),
				maxLines = 2,
				overflow = TextOverflow.Ellipsis,
				modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
			)
		}
	}
}

@Composable
fun MangaGridCard(model: MangaGridModel, onClick: () -> Unit) {
	MangaCoverTile(
		model = model,
		progress = model.progress,
		isFavorite = model.isFavorite || model.isSaved,
		onClick = onClick,
	)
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
				source = model.source,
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
			Box(
				modifier = Modifier
					.size(96.dp)
					.graphicsLayer(rotationZ = 8f)
					.clip(RoundedCornerShape(28.dp))
					.background(MaterialTheme.colorScheme.tertiaryContainer),
				contentAlignment = Alignment.Center,
			) {
				ResIcon(
					state.icon,
					Modifier.size(44.dp).graphicsLayer(rotationZ = -8f),
					tint = MaterialTheme.colorScheme.onTertiaryContainer,
				)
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
				MangaCover(model = m.coverUrl, contentDescription = m.title, source = m.source, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)))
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
					is MangaListModel -> MangaCoverTile(
						model = child,
						progress = (child as? MangaGridModel)?.progress,
						isFavorite = (child as? MangaGridModel)?.isFavorite
							?: (child as? MangaDetailedListModel)?.isFavorite ?: false,
						modifier = Modifier.width(118.dp),
						onClick = { onMangaClick(child.manga) },
					)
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
		modifier = Modifier.clickable(onClick = onClick).padding(3.dp),
		verticalArrangement = Arrangement.spacedBy(3.dp),
	) {
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.aspectRatio(3f / 4f)
				.clip(RoundedCornerShape(8.dp))
				.background(MaterialTheme.colorScheme.surfaceContainer),
		) {
			MangaCover(
				model = item.manga.coverUrl,
				contentDescription = item.manga.title,
				source = item.manga.source,
				modifier = Modifier.fillMaxSize(),
			)
			Text(
				text = item.rank.toString(),
				style = MaterialTheme.typography.titleLarge.copy(
					color = Color.White,
					shadow = androidx.compose.ui.graphics.Shadow(
						color = Color(0xCC000000),
						offset = androidx.compose.ui.geometry.Offset(0f, 1f),
						blurRadius = 6f,
					),
				),
				modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 6.dp),
			)
		}
		Text(
			item.manga.title,
			style = MaterialTheme.typography.bodySmall,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
		)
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


