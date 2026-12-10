package org.koitharu.kotatsu.ui.compose

import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.prefs.ReaderMode
import org.koitharu.kotatsu.reader.ui.ReaderViewModel
import org.koitharu.kotatsu.reader.ui.pager.ReaderPage

/**
 * Compose reader over the original [ReaderViewModel]: paged (standard /
 * reversed / vertical) via foundation pagers, webtoon via a lazy column.
 * Page loading, preloading, history saves and chapter auto-load stay in the
 * ViewModel (onCurrentPageChanged drives all of it, as the old ViewPager did).
 * Known v1 gaps vs the old SubsamplingScaleImageView reader: no pinch zoom,
 * no double-page spread, no tap-grid actions (tap zones: prev / chrome / next).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
	onBack: () -> Unit,
	viewModel: ReaderViewModel = hiltViewModel(),
) {
	val content by viewModel.content.collectAsStateWithLifecycle()
	val modeState by viewModel.readerMode.collectAsStateWithLifecycle()
	val manga by viewModel.manga.collectAsStateWithLifecycle()
	val isBookmarkAdded by viewModel.isBookmarkAdded.collectAsStateWithLifecycle()
	val keepScreenOn by viewModel.isKeepScreenOnEnabled.collectAsStateWithLifecycle()
	val context = LocalContext.current
	val activity = context as? android.app.Activity
	var chromeVisible by remember { mutableStateOf(true) }
	var menuExpanded by remember { mutableStateOf(false) }
	val scope = rememberCoroutineScope()

	val pages = content.pages
	val state = content.state
	val mode = modeState ?: ReaderMode.STANDARD
	val initialIndex = remember(pages, state) {
		val s = state ?: return@remember 0
		pages.indexOfFirst { it.chapterId == s.chapterId && it.index == s.page }.coerceAtLeast(0)
	}

	LifecycleResumeEffect(viewModel) {
		onPauseOrDispose { viewModel.onPause() }
	}
	DisposableEffect(keepScreenOn, activity) {
		if (keepScreenOn) activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
		onDispose {
			viewModel.saveCurrentState()
			if (keepScreenOn) activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
		}
	}
	BackHandler { onBack() }

	Box(Modifier.fillMaxSize().background(Color.Black)) {
		if (pages.isEmpty()) {
			Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				androidx.compose.material3.LinearWavyProgressIndicator(Modifier.padding(horizontal = 48.dp))
			}
		} else if (mode == ReaderMode.WEBTOON) {
			val listState = rememberLazyListState()
			var positioned by remember { mutableStateOf(false) }
			LaunchedEffect(pages) {
				if (!positioned && initialIndex > 0) {
					listState.scrollToItem(initialIndex)
					positioned = true
				}
			}
			LaunchedEffect(listState, pages.size) {
				snapshotFlow { listState.firstVisibleItemIndex }
					.collect { index -> viewModel.onCurrentPageChanged(index, index) }
			}
			LazyColumn(
				state = listState,
				modifier = Modifier.fillMaxSize(),
				contentPadding = PaddingValues(vertical = 0.dp),
			) {
				items(pages, key = { "p:${it.chapterId}:${it.id}" }) { page ->
					ReaderPageImage(page, Modifier.fillMaxWidth())
				}
			}
			TapZones(
				onPrev = {
					scope.launch {
						val delta = -(listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset) * 0.85f
						listState.animateScrollBy(delta)
					}
				},
				onNext = {
					scope.launch {
						val delta = (listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset) * 0.85f
						listState.animateScrollBy(delta)
					}
				},
				onCenter = { chromeVisible = !chromeVisible },
			)
		} else {
			val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })
			var positioned by remember { mutableStateOf(false) }
			LaunchedEffect(pages) {
				if (!positioned && initialIndex in pages.indices) {
					pagerState.scrollToPage(initialIndex)
					positioned = true
				}
			}
			LaunchedEffect(pagerState, pages.size) {
				snapshotFlow { pagerState.currentPage }
					.collect { page -> if (positioned) viewModel.onCurrentPageChanged(page, page) }
			}
			val pageContent: @Composable (Int) -> Unit = { index ->
				val page = pages.getOrNull(index)
				if (page != null) {
					ReaderPageImage(
						page = page,
						modifier = if (mode == ReaderMode.WEBTOON) Modifier.fillMaxSize() else Modifier.fillMaxSize(),
						contentScale = if (mode == ReaderMode.VERTICAL) ContentScale.Fit else ContentScale.Fit,
					)
				}
			}
			if (mode == ReaderMode.VERTICAL) {
				VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index -> pageContent(index) }
			} else {
				HorizontalPager(
					state = pagerState,
					modifier = Modifier.fillMaxSize(),
					reverseLayout = mode == ReaderMode.REVERSED,
				) { index -> pageContent(index) }
			}
			TapZones(
				onPrev = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
				onNext = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(pages.lastIndex)) } },
				onCenter = { chromeVisible = !chromeVisible },
			)
			// Slider + chapter neighbours live in the bottom chrome below.
			ReaderBottomChrome(
				visible = chromeVisible,
				mode = mode,
				pages = pages,
				currentIndex = if (pages.isEmpty()) 0 else pagerState.currentPage.coerceIn(0, pages.lastIndex),
				onPageSelected = { index -> scope.launch { pagerState.scrollToPage(index) } },
				onPrevChapter = { viewModel.switchChapterBy(-1) },
				onNextChapter = { viewModel.switchChapterBy(1) },
			)
		}

		AnimatedVisibility(
			visible = chromeVisible,
			enter = fadeIn() + slideInVertically { -it },
			exit = fadeOut() + slideOutVertically { -it },
			modifier = Modifier.align(Alignment.TopCenter),
		) {
			TopAppBar(
				title = { Text(manga?.title.orEmpty(), maxLines = 1) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(android.R.string.cancel))
					}
				},
				actions = {
					IconButton(onClick = { viewModel.toggleBookmark() }) {
						Icon(
							if (isBookmarkAdded) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
							contentDescription = stringResource(R.string.bookmarks),
						)
					}
					Box {
						IconButton(onClick = { menuExpanded = true }) {
							Icon(Icons.Filled.MoreVert, contentDescription = null)
						}
						DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
							DropdownMenuItem(
								text = { Text(stringResource(R.string.read_mode)) },
								onClick = {},
								enabled = false,
							)
							ReaderMode.entries.forEach { m ->
								DropdownMenuItem(
									text = { Text(m.name.lowercase().replaceFirstChar { it.uppercase() }) },
									onClick = {
										viewModel.switchMode(m)
										menuExpanded = false
									},
								)
							}
						}
					}
				},
				colors = TopAppBarDefaults.topAppBarColors(
					containerColor = Color.Black.copy(alpha = 0.55f),
					titleContentColor = Color.White,
					navigationIconContentColor = Color.White,
					actionIconContentColor = Color.White,
				),
			)
		}
	}
}

@Composable
private fun ReaderPageImage(page: ReaderPage, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.FillWidth) {
	val loader = LocalComposeImageLoader.current
	AsyncImage(
		model = page.toMangaPage(),
		imageLoader = loader,
		contentDescription = null,
		contentScale = contentScale,
		modifier = modifier,
	)
}

@Composable
private fun TapZones(onPrev: () -> Unit, onNext: () -> Unit, onCenter: () -> Unit) {
	val source = remember { MutableInteractionSource() }
	Row(Modifier.fillMaxSize()) {
		Box(Modifier.weight(1f).fillMaxSize().clickable(interactionSource = source, indication = null, onClick = onPrev))
		Box(Modifier.weight(1f).fillMaxSize().clickable(interactionSource = source, indication = null, onClick = onCenter))
		Box(Modifier.weight(1f).fillMaxSize().clickable(interactionSource = source, indication = null, onClick = onNext))
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderBottomChrome(
	visible: Boolean,
	mode: ReaderMode,
	pages: List<ReaderPage>,
	currentIndex: Int,
	onPageSelected: (Int) -> Unit,
	onPrevChapter: () -> Unit,
	onNextChapter: () -> Unit,
) {
	if (mode == ReaderMode.WEBTOON) return
	Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
		AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
			Surface(
				color = Color.Black.copy(alpha = 0.55f),
				contentColor = Color.White,
				shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
			) {
				Row(
					modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(4.dp),
				) {
					IconButton(onClick = onPrevChapter) { Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = null) }
					if (pages.isNotEmpty()) {
						Slider(
							value = currentIndex.toFloat(),
							onValueChange = { onPageSelected(it.toInt().coerceIn(0, pages.lastIndex)) },
							valueRange = 0f..pages.lastIndex.toFloat(),
							modifier = Modifier.weight(1f),
						)
						Text(
							text = "${currentIndex + 1} / ${pages.size}",
							style = MaterialTheme.typography.labelMedium,
							modifier = Modifier.padding(horizontal = 4.dp),
						)
					} else {
						Box(Modifier.weight(1f))
					}
					IconButton(onClick = onNextChapter) { Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null) }
				}
			}
		}
	}
}

