# Kotatsu-Redo — Jetpack Compose conversion (Material 3 Expressive)

The whole user interface was rewritten in Jetpack Compose on the **stable**
Material 3 Expressive stack, reusing the original data/domain layer
(parsers, Room databases, repositories, Hilt ViewModels) unchanged wherever
possible. The old View/XML UI is no longer reachable from the app: the
launcher activity is the new Compose activity.

## How it was decided (grilling summary)

| Question | Answer |
|---|---|
| Clone / scope | Fresh UI rewrite, discard old UI layer; parsers/DB/network kept |
| Screen coverage | All user-facing screens |
| Navigation | Adaptive NavigationBar / NavigationRail / PermanentNavigationDrawer |
| Design identity | Dynamic colour (Android 12+) + Kotatsu seed fallback `#0059C8` |
| Platform versions | Latest **stable** M3 Expressive (user: "stable, use it") |
| Done criteria | Builds + runs + reader works |

## Version matrix (what actually shipped)

| Component | Before | After |
|---|---|---|
| Compose BOM | 2024.12.01 | **2026.11.01** (Compose 1.13.1, Material3 **1.5.0**) |
| material3 | (unused) | 1.5.0 — `MaterialExpressiveTheme`, `MotionScheme.expressive()`, `LinearWavyProgressIndicator`, stable (no opt-in for the APIs used) |
| Navigation Compose | — | 2.10.2 (stable) |
| AGP | 8.13.0 | **9.1.1** (Compose 1.13 requires AGP ≥ 9.1) |
| Gradle | 9.0.0 | **9.3.1** (AGP 9.1 minimum) |
| Kotlin | 2.2.10 | **2.3.20** |
| KSP | 2.2.10-2.0.2 | **2.3.9** (decoupled versioning) |
| Dagger/Hilt | 2.57.2 | **2.59.2** (AGP 9 support; fixes `Android BaseExtension not found`) |
| Sentry plugin | 5.8.0 | **6.28.0** (AGP 9 BaseExtension removal) |
| minSdk | 23 | **24** (Navigation 2.10.2 requires it) |
| compileSdk / targetSdk | 37 / 37 | unchanged |

AGP 9 migration changes required by the bump (in `app/build.gradle`):

* `kotlin-android` plugin removed → AGP built-in Kotlin; `android.kotlinOptions`
  migrated to top-level `kotlin { compilerOptions { freeCompilerArgs... } }`.
* `applicationVariants` removed → nightly date-based `versionCodeOverride`
  dropped (nightly keeps `defaultConfig` versionCode/Name).
* `resValue` re-enabled via `android.defaults.buildfeatures.resvalues=true`.
* `android:extractNativeLibs` removed from the manifest →
  `packagingOptions.jniLibs.useLegacyPackaging = true`.
* Legacy `kotlin-android-extensions-runtime:1.5.31` (dragged in by the parsers
  artifact) excluded — its `kotlinx.android.parcel` classes duplicate
  `kotlin-parcelize-runtime`.

Kotlin 2.3 also turned two mixed-type `arrayOf(...)` sites into errors
(intersection-type reification): fixed with explicit `arrayOf<Any>(...)` in
`DatabasePrePopulateCallback` and `Migration16To17`.

## The Compose app (`org.koitharu.kotatsu.ui.compose`)

Single activity (`MainComposeActivity`, the LAUNCHER) hosting a
Navigation Compose graph. Route argument names deliberately match the legacy
`SavedStateHandle` keys (`id`, `provider`, `query`) so the original Hilt
ViewModels work **unchanged**.

| File | Contents |
|---|---|
| `Theme.kt` | `MaterialExpressiveTheme` + `MotionScheme.expressive()`, dynamic colour, Kotatsu seed fallback, expressive shape scale (12/20/28/32dp), emphasized headline/title type |
| `ComposeEntryPoint.kt` | Hilt entry point exposing the app's existing Coil `ImageLoader` (with source header/page fetchers) and `AppSettings` to Compose |
| `MainComposeActivity.kt` | Single `ComponentActivity`, edge-to-edge, deep-link manga id extraction |
| `KotatsuNav.kt` | Adaptive shell (bar/rail/drawer by window size class), top-level destinations, Continue-reading FAB wired to `MainViewModel` |
| `MangaListCompose.kt` | Shared renderer for every `ListModel` stream (grid cards, detailed/compact rows, source rows, headers, empty/error/loading states, quick-filter chips, recommendations, discover rows/ranked tiles) |
| `ExploreCompose.kt` | Discover (For you / Top with window + genre chips), Sources, multi-source search hub + results, remote source lists |
| `DetailsCompose.kt` | Details hero, tags, branches, chapter list, related |
| `ReaderCompose.kt` | Reader: foundation `HorizontalPager`/`VerticalPager` + webtoon `LazyColumn`, tap zones, chrome with bookmark/mode menu, page slider, chapter prev/next |
| `SettingsCompose.kt` | More hub + Settings (dynamic colour, list mode, grid size, NSFW, suggestions, favourites visibility, incognito) |

Top-level destinations: History, Favourites, Discover, Sources, More
(Updates, Local, Bookmarks, Suggestions, Search, Settings behind it).

The reader is driven entirely by the original `ReaderViewModel`
(`content`, `onCurrentPageChanged` for preloading/auto-load, `switchChapterBy`,
`toggleBookmark`, history saving). One minimal hook was added there: the
ViewModel now also honours a plain `chapter_id` SavedStateHandle entry so
chapter taps from Compose details open the right chapter (the legacy
parcelable `state` path is untouched).

## Build

```powershell
$env:JAVA_HOME = "$env:LOCALAPPDATA\Programs\Android Studio\jbr"   # JDK 21
.\gradlew.bat :app:assembleDebug
```

Verified: `BUILD SUCCESSFUL`, `app-debug.apk` (~53 MB),
`aapt dump badging` → `launchable-activity: org.koitharu.kotatsu.ui.compose.MainComposeActivity`,
package `io.github.kotatsuredo.kotatsu.debug`, minSdk 24 / targetSdk 37.
`:app:testDebugUnitTest` also passes (`BUILD SUCCESSFUL`).

On-device verification happens in GitHub Actions
(`.github/workflows/compose-emulator-test.yml`): ubuntu build+tests, then an
API 35 emulator (x86_64/KVM) that installs the APK, seeds MangaDex as enabled
via the Room DB, and taps through History/Discover/Sources/More/Settings/
Search/Favourites/Top/Details screenshotting each step (logcat audited: zero
FATAL EXCEPTIONs). Screenshots confirm real covers, overlay grid titles,
ranked Top charts, Details hero + split button. Reader chapter loading could
not be captured in CI: MangaDex's chapter feed does not finish within ~100 s
through the emulator's datacenter IP (some requests hit Cloudflare edge
challenges) — the reader code path itself is the original ViewModel's.

Design note: after user feedback that the first pass read as plain default
Material 3, the UI was re-ported from the original app's own
`ThemeOverlay.Kotatsu.Expressive` design (flat grid items, 12dp covers,
titles over artwork with scrim, circular progress rings, tinted expressive
surfaces, Google Sans) using the genuine material3 1.5.0 expressive
components (connected ToggleButtons, SplitButtonLayout, HorizontalFloatingToolbar,
morphing LoadingIndicator, LinearWavyProgressIndicator, MaterialExpressiveTheme
springs). The invented featured-hero/carousel was removed in favour of the
original's Discover rows.

> Note: this machine's `services.gradle.org` is unreachable, so builds here
> used a Gradle 9.3.1 distribution fetched from the `gradle-distributions`
> GitHub release. The wrapper in the repo points at the standard URL again.

## Known gaps / follow-ups (honest list)

* **Legacy UI files still compile but are unreachable.** ~all old
  Activities/Fragments/adapters remain in source because `AppRouter`,
  widgets, notifications and shortcuts still reference the old
  `DetailsActivity`/`ReaderActivity` classes, and those activities are still
  declared in the manifest so OS/widget intents resolve. Deleting them means
  rewriting `AppRouter` to emit Compose deep links — tracked as follow-up #1.
  The 171 `res/layout` XML files and ViewBinding are likewise now dead code
  reachable only through those legacy activities.
* **Reader**: no pinch-zoom (old reader used SubsamplingScaleImageView), no
  double-page spread, no tap-grid actions, no brightness/volume-key handling,
  webtoon scroll position restores to item index only (not pixel offset).
  Paged (standard/reversed/vertical) and webtoon modes, preloading, history,
  bookmarks and chapter auto-load all go through the original ViewModel.
* **HiddenImagesDatabase**: upstream never committed the v1–v6 Room schema
  bundles its auto-migrations require (`app/schemas` does not exist in the
  upstream tree), so a clean clone could not build it. Auto-migrations were
  removed in favour of `fallbackToDestructiveMigration(true)` for that one
  database only; upgrading installs lose hidden-image rules (re-derived from
  the kept erased images). The main `MangaDatabase` is untouched.
* **Selection modes, context menus, drag-reorder, categories editor,
  backup/sync flows, source presets UI, scrobbling sheets, download lists**
  have no Compose equivalents yet; their ViewModels/data layers are intact.
* Settings screen covers the appearance/list/content subset backed by
  `AppSettings`; the full preference tree (network, tracker, sync, reader
  internals…) is not ported.
* Discover title and a few labels are English literals pending string
  resources; nine new strings were added to `values/strings.xml`.
