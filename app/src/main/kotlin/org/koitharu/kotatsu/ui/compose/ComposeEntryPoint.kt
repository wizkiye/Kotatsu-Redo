package org.koitharu.kotatsu.ui.compose

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import coil3.ImageLoader
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import org.koitharu.kotatsu.core.prefs.AppSettings

/**
 * The original app provides its Coil [ImageLoader] (with source header / page
 * fetchers) and [AppSettings] through Hilt. Compose screens read the very same
 * singletons through this entry point instead of a second, divergent loader.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ComposeEntryPoint {
	fun imageLoader(): ImageLoader
	fun appSettings(): AppSettings
}

fun Context.composeEntryPoint(): ComposeEntryPoint =
	EntryPointAccessors.fromApplication(applicationContext, ComposeEntryPoint::class.java)

val LocalComposeImageLoader = compositionLocalOf<ImageLoader> {
	error("Compose ImageLoader not provided. Wrap content in KotatsuComposeRoot.")
}

val LocalComposeAppSettings = compositionLocalOf<AppSettings> {
	error("Compose AppSettings not provided. Wrap content in KotatsuComposeRoot.")
}

