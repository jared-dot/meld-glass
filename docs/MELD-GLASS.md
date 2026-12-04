# Meld Glass — integration report

This is an integrated source build candidate, not a verified APK. Android compilation stopped before Gradle initialization: `UnknownHostException: services.gradle.org` downloading Gradle 9.7.0. The local Kotlin 1.9 PSI parser checked modified Kotlin/KTS syntax only, not symbol resolution or Compose compiler behavior. No emulator or Android Auto host was available.

## Build and signing

Upload the contents of this archive to the root of your fork (including hidden `.github` and `.gitignore`). The single active workflow builds `:app:assembleFossDebug`. Set GitHub Actions repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` before the first build you plan to keep. The workflow decodes the keystore to `app/meld-glass.jks`, exports `KEYSTORE_FILE`, builds, uploads the APK and deletes the decoded file. With no secrets it uses debug signing (ephemeral on hosted runners); a partial set fails the workflow. Both debug and release use `com.meld.app.glass` and the supplied key, with release minification/resource shrinking disabled. Existing versionCode 30 is retained; increase it for later releases. Never commit the keystore. Old CI definitions are preserved under `docs/upstream-ci/` but no longer run.

## UI scope

Haze 2.1.0 core/blur/glass use the existing version catalog. Full refraction is limited by role to chrome on API 33+, with blur on 31–32 and opaque fallback on older versions or touch exploration. Navigation/mini-player use the captured browsing screen as their source; modal menus/pages share that source. Legacy/background preferences remain selectable. Palette-based moving radial gradients approximate a mesh rather than using a proprietary renderer. Artwork, scrubber and both lyrics modes have spring/blur treatments. Shared section titles, lists, filters, settings groups and album/artist headers were restyled; this is an incremental visual restyling of existing screen layouts, not a ground-up recreation of every view. Android Auto changes are limited to Media3 artwork/album presentation and normalized icons; host template, layout and action visibility remain controlled by Android Auto.

## Verification limits

- Gradle dependency resolution, Kotlin type checking, Android tests, rendering performance, accessibility/insets, signing/install/update and Auto host behavior still need an Android build/device test. Haze may resolve newer transitive Compose patch versions; no forced downgrade or toolchain upgrade was introduced.
- Existing protected backend TODOs were left untouched; no new Kotlin TODO/stub markers were added.
- The official app and fork can coexist by package ID; shared OAuth/deep-link schemes may prompt for app choice, and upstream updater links have not been rewritten.
- No Spotify/InnerTube implementation, Room schema, repositories, ViewModels, downloads, streaming settings or playback command handlers changed. MusicService changes custom action resource IDs and removes a duplicate pre-existing import; the two other metadata files change artwork URIs / album information only.
- 288 standalone rendering-policy combinations passed. Modified Kotlin syntax, TOML, YAML, shell scripts, vector XML, duplicate imports, protected-path comparison and ZIP integrity were checked.

## Modified files

- `.gitignore`
- `app/build.gradle.kts`
- `app/src/main/kotlin/com/metrolist/music/MainActivity.kt`
- `app/src/main/kotlin/com/metrolist/music/extensions/MediaItemExt.kt`
- `app/src/main/kotlin/com/metrolist/music/playback/MediaLibrarySessionCallback.kt`
- `app/src/main/kotlin/com/metrolist/music/playback/MusicService.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/AppNavigation.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/BottomSheet.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/BottomSheetMenu.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/BottomSheetPage.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/ChipsRow.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/ExperimentalLyrics.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/Items.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/LyricsComponents.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/LyricsLine.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/Material3SettingsGroup.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/NavigationTitle.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/OriginalLyrics.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/PlayerSlider.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/player/MiniPlayer.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/player/Player.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/player/Thumbnail.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/AlbumScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/HomeScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/album/SpotifyAlbumScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/artist/ArtistScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/library/LibraryScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/search/SearchScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/settings/AppearanceSettings.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/settings/SettingsScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/Font.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/PlayerColorExtractor.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/Theme.kt`
- `gradle/libs.versions.toml`

## Added files

- `.github/workflows/build-apk.yml`
- `app/src/main/kotlin/com/metrolist/music/ui/components/glass/GlassRenderPolicy.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/components/glass/GlassSurface.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/ArtworkMesh.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/GlassTokens.kt`
- `app/src/main/res/drawable/auto_ic_heart.xml`
- `app/src/main/res/drawable/auto_ic_heart_outline.xml`
- `app/src/main/res/drawable/auto_playlist_add.xml`
- `app/src/main/res/drawable/auto_radio.xml`
- `app/src/main/res/drawable/auto_repeat.xml`
- `app/src/main/res/drawable/auto_repeat_on.xml`
- `app/src/main/res/drawable/auto_repeat_one_on.xml`
- `app/src/main/res/drawable/auto_shuffle.xml`
- `app/src/main/res/drawable/auto_shuffle_on.xml`
- `app/src/test/kotlin/com/metrolist/music/ui/components/glass/GlassRenderPolicyTest.kt`
- `docs/upstream-ci/build.yml`
- `docs/upstream-ci/build_pr.yml`
- `docs/upstream-ci/build_quick.yml`
- `docs/upstream-ci/pr_title_prefix.yml`
- `docs/upstream-ci/release.yml`
- `docs/upstream-ci/spotify-hash-check.yml`
- `docs/MELD-GLASS.md` (this report)

## Upstream workflows relocated

- `.github/workflows/build.yml` → `docs/upstream-ci/build.yml`
- `.github/workflows/build_pr.yml` → `docs/upstream-ci/build_pr.yml`
- `.github/workflows/build_quick.yml` → `docs/upstream-ci/build_quick.yml`
- `.github/workflows/pr_title_prefix.yml` → `docs/upstream-ci/pr_title_prefix.yml`
- `.github/workflows/release.yml` → `docs/upstream-ci/release.yml`
- `.github/workflows/spotify-hash-check.yml` → `docs/upstream-ci/spotify-hash-check.yml`
