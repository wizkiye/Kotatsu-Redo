package org.koitharu.kotatsu.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FiberNew
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailsScreen(
	onBack: () -> Unit,
	onOpenReader: (mangaId: Long, chapterId: Long) -> Unit,
	onOpenManga: (Manga) -> Unit,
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
			val emptyReason by viewModel.emptyReason.collectAsStateWithLifecycle()
			Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
				if (emptyReason == null) {
					androidx.compose.material3.ContainedLoadingIndicator(Modifier.size(64.dp))
				} else {
					Column(
						horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
						verticalArrangement = Arrangement.spacedBy(14.dp),
						modifier = Modifier.padding(24.dp),
					) {
						Text(
							stringResource(R.string.error_occurred),
							style = MaterialTheme.typography.headlineSmall,
						)
						Button(onClick = { viewModel.reload() }, shape = androidx.compose.foundation.shape.CircleShape) {
							Text(stringResource(R.string.retry))
						}
					}
				}
			}
			return@Scaffold
		}
		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(padding),
			contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
			verticalArrangement = Arrangement.spacedBy(14.dp),
		) {
			item {
				Box(
					modifier = Modifier
						.fillMaxWidth()
						.height(330.dp)
						.clip(RoundedCornerShape(32.dp)),
				) {
					MangaCover(
						model = details?.coverUrl ?: current.coverUrl,
						contentDescription = null,
						source = current.source,
						modifier = Modifier.fillMaxSize(),
					)
					Box(
						Modifier.fillMaxSize().background(
							Brush.verticalGradient(
								colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
								startY = 360f,
							),
						),
					)
					Row(
						modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
						horizontalArrangement = Arrangement.spacedBy(14.dp),
						verticalAlignment = Alignment.Bottom,
					) {
						MangaCover(
							model = details?.coverUrl ?: current.coverUrl,
							contentDescription = current.title,
							source = current.source,
							modifier = Modifier
								.size(width = 86.dp, height = 118.dp)
								.clip(RoundedCornerShape(16.dp))
								.border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(16.dp)),
						)
						Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
							Text(
								current.title,
								style = MaterialTheme.typography.headlineMedium,
								color = Color.White,
								maxLines = 3,
								overflow = TextOverflow.Ellipsis,
							)
							val authors = current.authors.joinToString()
							if (authors.isNotBlank()) {
								Text(authors, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
							}
						}
					}
				}
			}
			item {
				// Expressive SplitButton (material3 1.5): primary action + trailing menu trigger.
				var splitMenuExpanded by remember { mutableStateOf(false) }
				Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
					androidx.compose.material3.SplitButtonLayout(
						leadingButton = {
							Button(
								onClick = { MangaHandoff.put(current); onOpenReader(current.id, 0L) },
								shape = androidx.compose.foundation.shape.CircleShape,
								modifier = Modifier.weight(1f).height(56.dp),
							) {
								Icon(Icons.Filled.PlayArrow, contentDescription = null)
								Text(stringResource(R.string.read), modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
							}
						},
						trailingButton = {
							Box {
								IconButton(
									onClick = { splitMenuExpanded = true },
									modifier = Modifier.size(56.dp),
								) {
									Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
								}
								androidx.compose.material3.DropdownMenu(
									expanded = splitMenuExpanded,
									onDismissRequest = { splitMenuExpanded = false },
								) {
									androidx.compose.material3.DropdownMenuItem(
										text = { Text(stringResource(R.string.download)) },
										leadingIcon = { Icon(Icons.Filled.Download, contentDescription = null) },
										onClick = {
											viewModel.download(null, allowMeteredNetwork = true)
											splitMenuExpanded = false
										},
									)
									androidx.compose.material3.DropdownMenuItem(
										text = { Text(stringResource(R.string.retry)) },
										leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
										onClick = {
											viewModel.reload()
											splitMenuExpanded = false
										},
									)
								}
							}
						},
						modifier = Modifier.weight(1f),
					)
				}
			}
			item {
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					Surface(
						color = MaterialTheme.colorScheme.primaryContainer,
						contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
						shape = androidx.compose.foundation.shape.CircleShape,
					) {
						Text(current.source.getTitle(context), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
					}
					current.state?.let { state ->
						Surface(
							color = MaterialTheme.colorScheme.tertiaryContainer,
							contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
							shape = androidx.compose.foundation.shape.CircleShape,
						) {
							Text(stringResource(state.titleResId), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
						}
					}
					if (current.rating > 0f) {
						Surface(
							color = MaterialTheme.colorScheme.secondaryContainer,
							contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
							shape = androidx.compose.foundation.shape.CircleShape,
						) {
							Text("★ " + String.format("%.2f", current.rating), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
						}
					}
					Surface(
						color = MaterialTheme.colorScheme.surfaceContainerHigh,
						contentColor = MaterialTheme.colorScheme.onSurface,
						shape = androidx.compose.foundation.shape.CircleShape,
					) {
						Text("${chapters.size} " + stringResource(R.string.chapters), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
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
					Surface(
						color = MaterialTheme.colorScheme.surfaceContainerLow,
						shape = RoundedCornerShape(28.dp),
						modifier = Modifier.fillMaxWidth(),
					) {
						Text(
							description,
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							modifier = Modifier.padding(18.dp),
						)
					}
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
				ChapterRow(item = item, onClick = { MangaHandoff.put(current); onOpenReader(current.id, item.chapter.id) })
			}
			if (related.isNotEmpty()) {
				item {
					Text(stringResource(R.string.related_manga), style = MaterialTheme.typography.titleLarge)
				}
				item {
					LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
						items(related) { model ->
							Column(
								modifier = Modifier.width(110.dp).clickable { onOpenManga(model.manga) },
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
private fun StatusDisc(
	container: androidx.compose.ui.graphics.Color,
	content: androidx.compose.ui.graphics.Color,
	icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
	Surface(
		color = container,
		contentColor = content,
		shape = androidx.compose.foundation.shape.CircleShape,
		modifier = Modifier.padding(start = 8.dp).size(36.dp),
	) {
		Box(contentAlignment = Alignment.Center) {
			Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
		}
	}
}

@Composable
private fun ChapterRow(item: ChapterListItem, onClick: () -> Unit) {
	val resources = LocalContext.current.resources
	Card(
		onClick = onClick,
		shape = RoundedCornerShape(24.dp),
		colors = CardDefaults.cardColors(
			containerColor = if (item.isCurrent) {
				MaterialTheme.colorScheme.primaryContainer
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
			// Original Expressive status discs: bookmark=secondary, download=tertiary, new=error containers.
			if (item.isBookmarked) {
				StatusDisc(
					container = MaterialTheme.colorScheme.secondaryContainer,
					content = MaterialTheme.colorScheme.onSecondaryContainer,
					icon = Icons.Filled.Bookmark,
				)
			}
			if (item.isDownloaded) {
				StatusDisc(
					container = MaterialTheme.colorScheme.tertiaryContainer,
					content = MaterialTheme.colorScheme.onTertiaryContainer,
					icon = Icons.Filled.Download,
				)
			}
			if (item.isNew) {
				StatusDisc(
					container = MaterialTheme.colorScheme.errorContainer,
					content = MaterialTheme.colorScheme.onErrorContainer,
					icon = Icons.Filled.FiberNew,
				)
			}
		}
	}
}

