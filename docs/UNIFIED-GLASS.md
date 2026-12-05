# Unified Glass source migration and one-archive updates

Baseline: the supplied GitHub archive at commit `f94e97a59db2da0712b74caac1d5529ed64d8024`.

## Shared system

- `ui/components/glass/AppleControls.kt`: Foundation-based capsule, icon, toggle, filter, floating action, card, menu-row and dialog composables. Existing call sites retain their handlers and use import aliases to these implementations; Material color/value types are retained as a compatibility boundary. Shape and chip styling overrides are deliberately normalized by the shared system. Native dropdown placement is retained.
- `AppleMotion`: damping 0.72, stiffness 380, press scale 0.94; reused by shared controls, horizontal and vertical navigation lens, player artwork and transport, scrubber, player sheet and route slide transitions.
- `GlassSurface.kt` and `AppleLayouts.kt`: use the existing Haze 2.1.0 renderer and explicit sibling artwork sources for safe in-window effects. Fallback surfaces are contrast-safe when source capture is unavailable. Native popup/dialog windows cannot capture the activity backdrop reliably; they use opaque neutral surfaces, not cross-window Haze.
- `Theme.kt` and `Font.kt`: crimson accent, neutral foreground/surface roles, coordinated corner radii and typography. Loading placeholders are quiet static skeletons instead of high-contrast moving shimmer.
- Shared track rows, grouped menu rows and search field updated. Existing editorial Home, player, artist and color-washed collection layouts (including Spotify routes) are retained as the foundation. Both tablet rail and phone tab bar use moving lens selection.

## Initial installation

Extract this repository-root ZIP over a clean checkout of your existing `main`. Include `.github/workflows/build-apk.yml`, `.github/scripts/apply_ui_update.py`, and `.github/scripts/test_apply_ui_update.py`. Commit and push; the workflow builds the FOSS debug APK. If pushing workflow changes via GitHub CLI, the authenticated token may require `workflow` scope. The package suffix and Gradle/version catalog are unchanged. Existing secrets are not included in the ZIP and are not overwritten by the push.

## Future single archive updates

A file called `ui-update.zip` placed in the repository root is optional. Push it to main (or replace it and manually dispatch the workflow). Each workflow checks out the committed source, tests the overlay helper, validates and overlays the archive, builds `:app:assembleFossDebug` and uploads the APK. A successful build also uploads the applied archive for reproducibility. No archive means build the committed source normally.

The archive is repository-relative, not wrapped in a parent folder. It contains complete replacement files, for example:

```
app/src/main/kotlin/com/metrolist/music/ui/player/Player.kt
app/src/main/kotlin/com/metrolist/music/ui/components/glass/AppleControls.kt
app/src/main/res/drawable/example_icon.xml
```

Allowed: Kotlin files under `ui/`, the existing `MainActivity.kt` UI entry point, and regular drawable/font/values/mipmap/color/anim/animator resources. No path traversal, symlinks, duplicate case-insensitive paths, hidden paths, nested ZIPs, Gradle scripts, workflow files, playback/data modules or signing files. Max 100 MiB expanded, max 5,000 entries. Validate all paths and CRCs before writing files. Overlay does not delete existing source. Only use ZIPs you trust; Kotlin source is executable code and the path allowlist is not a sandbox.

**Cumulative archive rule:** an overlay only modifies the temporary runner checkout; it does not commit source changes back to main. Replacing the ZIP with a new one therefore requires a cumulative overlay relative to the committed baseline, or first committing the previous overlay to source. Removing `ui-update.zip` returns the next build to committed source. For changes outside the allowlist, update the repository normally. Do not upload the complete initial repository ZIP as `ui-update.zip`.

## Verification and limitations

- All 450 application main Kotlin source files parsed using Kotlin compiler PSI without syntax errors. This is not dependency-aware type checking or a Compose compiler build.
- Five Python overlay unit tests passed (missing archive, valid overlay, blocked paths/no partial write on validation failure, duplicate member, symbolic link).
- Workflow YAML and version catalog parsed; FOSS task, four signing secret names and `.glass` suffix checked. Gradle files and version catalog match the supplied baseline byte-for-byte.
- Every original source file remains in the output. All pre-existing files outside the UI tree are byte-identical except `MainActivity.kt` (import and navigation animation only) and the APK workflow (overlay support). No changes to protected Spotify, InnerTube, lyrics providers, Room, download, queue engine, ViewModels or playback modules.
- No `// TODO` or `// ...` placeholders in changed Kotlin files; duplicate exact imports checked. Existing third-party imports/types are not fully compiler-verified.
- `./gradlew :app:assembleFossDebug --console=plain --stacktrace` attempted, failed downloading Gradle 9.7.0 with `UnknownHostException: services.gradle.org`. No APK or device verification is claimed.
- This is an extensive common-control migration, not a total independent rewrite of every screen. Some specialized UI (Material text inputs, switches, checkboxes, sliders, app bars, native popup placement/modal sheet mechanics, dialogs and auxiliary layouts) retains Material Foundation/Material3 behavior. Not every gesture or animation uses a spring. Existing primary screen data wiring is retained. Haze cannot be guaranteed in separate platform windows, or when disabled/unsupported. Rail Home long-press uses the normal long-press callback like the phone tabs rather than the previous custom 15-second hold.

Test on a real device before release: light/dark mode and system bars; phone/tablet navigation, keyboard and focus; Spotify login and liked/playlist/album routes; YouTube resolution, downloads and background service; playback, queue reorder, scrub, lyrics sync, output picker; all settings and modal flows. Ensure all four persistent signing secrets are set before installing a permanent build; debug fallback is ephemeral.
