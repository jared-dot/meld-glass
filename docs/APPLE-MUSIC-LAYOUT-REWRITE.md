# Apple Music-inspired layout rewrite

## Changes
- Home: editorial hero and square-card horizontal rows using the existing local and remote feed streams, with Spotify tracks, albums and playlists adapted to editorial cards. Removed the speed-dial grid, mood-chip strip and shuffle/recognition floating buttons from Home. The large Home title and sole profile button now have their own Compose row. History, Stats and Listen Together shortcuts are in the profile sheet.
- Now Playing: replaced the entire old controls/layout branch with animated artwork-derived radial mesh, cropped square art, spring scaling, marquee title, favorite and more glass controls, custom thumb-free seek/volume tracks and borderless transport buttons. Existing queue and lyrics composables are retained as secondary surfaces. System audio output uses Android's output switcher on API 34+ and Bluetooth settings fallback on older devices. Cast volume is routed via existing Cast handler. FOSS does not gain AirPlay or Google Cast support.
- Artist: new 380dp portrait header with glass back/favorite controls and crimson Play action, in-flow radio/shuffle/library switch, no floating buttons. Existing remote/local catalog sections and menus remain.
- Album: new centered 220dp art, side-by-side Play/Shuffle capsules, numbered track rows, favorite/menu actions; Spotify album route adapted too. Existing album playback queue retained for unfiltered play, filtered and shuffled lists use ListQueue.
- Mini-player: single 56dp pill implementation, cropped 40dp thumbnail, title and transport buttons. Phone tab bar uses a custom three-tab row and crimson active tint.
- Theme: fixed crimson accent and neutral light/dark palette, no wallpaper-derived dynamic color. Haze 2.1.0 compatibility fix retained. Platform/accessibility fallbacks remain by design.

## Verification
- Kotlin PSI syntax parser: 15 changed Kotlin files, zero parse errors; rechecked Player.kt after queue-state edit.
- Drawable reference scan: no missing names in changed files.
- No direct FloatingActionButton, SmallFloatingActionButton, OutlinedButton, FilterChip or AssistChip calls in Home, Artist, Album, SpotifyAlbum, Player, MiniPlayer or AppNavigation.
- Existing ViewModels, database, playback service and InnerTube modules not modified by this revision. Existing unit tests retained.
- Gradle compilation attempted, blocked before configuration by UnknownHostException for services.gradle.org while downloading Gradle 9.7.0. Full Compose type resolution, tests, APK and on-device visual fidelity are not verified.
- The workflow was reconstructed from the previously successful build log and instructions (Ubuntu 24.04, setup-java v5, setup-android v4, API 37.0, debug-key fallback, FOSS task and existing four signing secrets), since the supplied source archive predates those CI fixes. It is behaviorally intended to match the working workflow, not verified byte-for-byte against the live GitHub file. Package suffix and version settings are unchanged. No signing credentials included.
- Legacy appearance preferences still exist in settings; the new primary layout no longer follows several legacy layout/color toggles. Some ancillary screens and existing queue/menu/settings controls still use Material components. This is a targeted screen rewrite rather than an app-wide replacement of every Compose widget. Home's old pin/speed-dial, mood selection, random shuffle FAB and recognition FAB are removed from Home; original services remain. New labels are English strings in source rather than fully localized resources. Runtime rendering and feature parity need testing, particularly queue gestures, Haze performance, and small-screen layouts.

## Files changed relative to Phase 01–06 archive
- `.github/workflows/build-apk.yml`
- `app/src/main/kotlin/com/metrolist/music/MainActivity.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/AppNavigation.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/component/SpotifyHomeSectionRow.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/components/glass/AppleLayouts.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/components/glass/GlassSurface.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/player/MiniPlayer.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/player/Player.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/AlbumScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/HomeScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/album/SpotifyAlbumScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/artist/ArtistScreen.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/screens/settings/AccountSettings.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/ArtworkMesh.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/GlassTokens.kt`
- `app/src/main/kotlin/com/metrolist/music/ui/theme/Theme.kt`
