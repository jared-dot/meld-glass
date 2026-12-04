# Meld Glass — optical polish and collection presentation

This pass is based on Meld-Glass-Apple-Music-Rewrite.zip and the device screenshots from December 4, 2026. The changes are UI-only. The workflow and app Gradle file are preserved byte-for-byte relative to that archive.

## Implementation

- Floating phone navigation uses a single measured, spring-animated lens with per-tab icon scaling; the main content has additional bottom inset and a captured footer fade. Mini-player restores artist metadata.
- Haze 2.1.0 clear optics use 10 dp blur for navigation and mini-player, 6 dp for controls, reduced tint opacity, a 1 dp gradient rim and lighter shadows. Lower API levels retain the existing blur/fill policy. Android accessibility touch exploration retains the fill fallback.
- Player action controls use track-derived tint; transport uses an animated press scale and play/pause scale/fade transition. Artwork is constrained to a true square in available space. Lyrics and Queue use a dark theme and white content independent of the app's light-mode setting. The in-app output dialog separates volume from routing; the Android-owned output switcher is still used for selecting real devices, so manufacturer-specific native rendering is outside this app's control.
- Native albums, Spotify albums, local playlists, YouTube playlists, Spotify playlists and Spotify Liked Songs have a continuous cover-derived viewport wash and matching action capsules. Playlist editing, download, refresh, search, reorder, menu and queue callbacks are retained. Shuffle uses the existing queues with shuffled initial tracks; for paginated YouTube playlists it shuffles the loaded tracks and retains continuation. Home/Library Spotify playlist cards use the existing editorial/list/grid components and available metadata.
- Shared list items use muted secondary text and hairline separation; unknown local track durations are omitted. Home hero cards have a stronger graduated scrim.

## Validation

- 20 modified Kotlin files: Kotlin PSI syntax parsing passed with zero errors.
- Added drawable references checked against repository resources; duplicate imports checked; no TODO/ellipsis placeholder comments in changed files.
- Compared to the supplied archive: no changes to Spotify API/auth, InnerTube, database, playback, downloads, or ViewModels; workflow and app Gradle config unchanged. The archive's workflow still assembles FossDebug with optional persistent signing and .glass application suffix.
- Gradle compilation attempted but blocked before configuration by UnknownHostException for services.gradle.org (Gradle 9.7.0 download). Kotlin type checking, unit tests, GPU behavior, accessibility and visual testing on-device are not verified by this environment. No APK is included. Existing auxiliary/automatic playlist screens and tablet navigation rail retain some legacy layouts. The phone lens is animated, not a literal reproduction of Apple's proprietary rendering engine.

## Device regression checklist

1. Light/dark app setting and system appearance: Home, Library, Search, artist, collection, mini-player, queue and menus; readable status bar after closing player.
2. Switch Home/Search/Library in both directions and rapidly; confirm lens tracks tab and text remains legible while content scrolls under chrome.
3. Play/pause, long song names, horizontal/vertical player, short screens, scrub/volume, open/close queue, lyrics, device routing and casting.
4. Open local, YouTube, Spotify playlists and Spotify Liked Songs, plus native and Spotify albums; check cover wash, controls, search, reorder, menu, download, shuffle and track actions.
5. Check Android API 26–30 fill fallback, 31–32 blur fallback and 33+ refraction on actual devices; test TalkBack and large font scale.
