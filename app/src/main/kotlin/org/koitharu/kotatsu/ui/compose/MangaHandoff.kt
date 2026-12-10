package org.koitharu.kotatsu.ui.compose

import org.koitharu.kotatsu.parsers.model.Manga

/**
 * In-memory handoff for the Manga object being opened.
 *
 * The original app passes a ParcelableManga through Intent/SavedStateHandle.
 * Compose string routes carry only the manga id, and [MangaIntent] id-only
 * resolution fails for manga that are not in Room yet (fresh network items).
 * Screens put the tapped Manga here before navigating; Details/Reader
 * ViewModels fall back to it when the SavedStateHandle has no parcelable.
 * Process-death deep links still use the id-only DB path (error state shown).
 */
object MangaHandoff {
	@Volatile
	private var manga: Manga? = null

	fun put(value: Manga) {
		manga = value
	}

	fun consume(id: Long): Manga? = manga?.takeIf { it.id == id }
}
