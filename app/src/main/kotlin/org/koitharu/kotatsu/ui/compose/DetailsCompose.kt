package org.koitharu.kotatsu.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.model.getTitle
import org.koitharu.kotatsu.core.model.titleResId
import org.koitharu.kotatsu.details.ui.DetailsViewModel
import org.koitharu.kotatsu.details.ui.model.ChapterListItem
import org.koitharu.kotatsu.parsers.model.ContentRating
import org.koitharu.kotatsu.parsers.model.Manga

/**
 * Manga details: hero header (28dp cover, emphasized title), tag chips,
 * description, branch selector, chapter list and related titles.
 * All data flows from the original [DetailsViewModel].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
	onBack: () -> Unit,
	onOpenReader: (mangaId: Long, chapterId: Long) -> Unit,
	onOpenManga: (Long) -> Unit,
	viewModel: DetailsViewModel = hiltViewModel(),
) {
	val manga by viewModel.manga.collectAsStateWithLifecycle()
	val details by viewModel.mangaDetails.collectAsStateWithLifecycle()
	val chapters by viewModel.chapters.collectAsStateWithLifecycle()
	val branches by viewModel.branches.collectAsStateWithLifecycle()
	val tags by viewModel.tags.collectAsStateWithLifecycle()
	val related by viewModel.relatedManga.collectAsStateWithLifecycle()
	val isReversed by viewModel.isChaptersReversed.collectAsStateWithLifecycle()
	val resources = LocalContext.current.resources
	val context = LocalContext.current

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(manga?.title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(android.R.string.cancel))
					}
				},
				actions = {
					IconButton(onClick = { viewModel.reload() }) {
						Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.retry))
					}
				},
			)
		},
	) { padding ->
		val current = manga
		if (current == null) {
			Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
				androidx.compose.material3.LinearWavyProgressIndicator(Modifier.padding(horizontal = 48.dp))
			}
			return@Scaffold
		}
		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(padding),
			contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
			verticalArrangement = Arrangement.spacedBy(14.dp),
		) {
			item {
				Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
					MangaCover(
						model = details?.coverUrl ?: current.coverUrl,
						contentDescription = current.title,
						modifier = Modifier.width(118.dp).height(164.dp).clip(RoundedCornerShape(28.dp)),
					)
					Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
						Text(current.title, style = MaterialTheme.typography.headlineSmall)
						val authors = current.authors.joinToString()
						if (authors.isNotBlank()) {
							Text(authors, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
						}
						Text(
							text = current.source.getTitle(context),
							style = MaterialTheme.typography.labelLarge,
							color = MaterialTheme.colorScheme.primary,
						)
						if (current.rating > 0f) {
							Text(
								text = "★ " + String.format("%.2f", current.rating),
								style = MaterialTheme.typography.labelLarge,
								color = MaterialTheme.colorScheme.tertiary,
							)
						}
					}
				}
			}
			item {
				// Hero action row: one primary Read action, one tonal download.
				Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
					Button(
						onClick = { onOpenReader(current.id, 0L) },
						shape = RoundedCornerShape(20.dp),
						modifier = Modifier.weight(1f),
					) {
						Icon(Icons.Filled.PlayArrow, contentDescription = null)
						Text(stringResource(R.string.read), modifier = Modifier.padding(start = 8.dp))
					}
					FilledTonalButton(
						onClick = { viewModel.download(null, allowMeteredNetwork = true) },
						shape = RoundedCornerShape(20.dp),
					) {
						Icon(Icons.Filled.Download, contentDescription = null)
						Text(stringResource(R.string.download), modifier = Modifier.padding(start = 8.dp))
					}
				}
			}
			if (tags.isNotEmpty()) {
				item {
					LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
						items(tags) { chip ->
							val label = chip.title?.toString() ?: stringResource(chip.titleResId)
							AssistChip(onClick = {}, label = { Text(label) })
						}
					}
				}
			}
			val description = details?.description?.toString()
			if (!description.isNullOrBlank()) {
				item {
					Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
				}
			}
			if (branches.size > 1) {
				item {
					LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
						items(branches) { branch ->
							FilterChip(
								selected = branch.isSelected,
								onClick = { viewModel.setSelectedBranch(branch.name) },
								label = { Text("${branch.name} · ${branch.count}") },
							)
						}
					}
				}
			}
			item {
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
				) {
					Text(stringResource(R.string.chapters), style = MaterialTheme.typography.titleLarge)
					FilterChip(
						selected = isReversed,
						onClick = { viewModel.setChaptersReversed(!isReversed) },
						label = { Text(stringResource(R.string.reverse_chapters)) },
					)
				}
			}
			items(chapters, key = { "ch:${it.chapter.id}" }) { item ->
				ChapterRow(item = item, onClick = { onOpenReader(current.id, item.chapter.id) })
			}
			if (related.isNotEmpty()) {
				item {
					Text(stringResource(R.string.related_manga), style = MaterialTheme.typography.titleLarge)
				}
				item {
					LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
						items(related) { model ->
							Column(
								modifier = Modifier.width(110.dp).clickable { onOpenManga(model.id) },
								verticalArrangement = Arrangement.spacedBy(6.dp),
							) {
								MangaCover(
									model = model.coverUrl,
									contentDescription = model.title,
									modifier = Modifier.size(width = 110.dp, height = 146.dp).clip(RoundedCornerShape(20.dp)),
								)
								Text(model.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun ChapterRow(item: ChapterListItem, onClick: () -> Unit) {
	val resources = LocalContext.current.resources
	Card(
		onClick = onClick,
		shape = RoundedCornerShape(20.dp),
		colors = CardDefaults.cardColors(
			containerColor = if (item.isCurrent) {
				MaterialTheme.colorScheme.secondaryContainer
			} else {
				MaterialTheme.colorScheme.surfaceContainerLow
			},
		),
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(14.dp),
			verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
		) {
			Column(Modifier.weight(1f)) {
				Text(
					text = item.getTitle(resources),
					style = MaterialTheme.typography.titleSmall,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
				)
				val desc = item.description
				if (!desc.isNullOrBlank()) {
					Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
				}
			}
			if (item.isNew) {
				AssistChip(onClick = onClick, label = { Text(stringResource(R.string.new_)) })
			}
			if (item.isDownloaded) {
				Icon(Icons.Filled.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 8.dp))
			}
		}
	}
}

