# Meld Glass

An independent fork of [Meld](https://github.com/FrancescoGrazioso/Meld), reimagined with an Apple Music-inspired Liquid Glass interface for Android. This is a work in progress, not an official Apple or Spotify product.

## Source and builds

The complete Android project is stored in [`meld-source.zip`](./meld-source.zip). Extract it to inspect or modify the source, including its original license, attribution, build files and UI migration audit (`docs/UNIFIED-GLASS.md`). The project is distributed under GPL-3.0; see `LICENSE` inside the archive. Upstream acknowledgments and contribution history are preserved in the source and repository history.

The only active CI workflow is [build-apk.yml](.github/workflows/build-apk.yml) at the repository root. Any workflows or older overlay instructions inside the archive are historical source files and are not used by this CI setup.

## Build an APK

Configure these repository Actions secrets before building:

- `KEYSTORE_BASE64`: Base64 of the persistent signing keystore
- `KEYSTORE_PASSWORD`: Keystore password
- `KEY_ALIAS`: Signing key alias
- `KEY_PASSWORD`: Signing key password

Reuse the same keystore for every update. Keep a private backup; never put signing keys or credentials in the archive. `LASTFM_API_KEY` and `LASTFM_SECRET` are optional.

Open **Actions → Meld Glass APK → Run workflow** or push a new source archive to `main`. CI extracts the archive into `build-source/`, sets up Java 21 and Android SDK 37, signs and builds `:app:assembleFossDebug`, verifies APK signatures, and uploads `meld-glass-foss-apk` as a workflow artifact. Missing signing secrets fail the build rather than producing an ephemeral debug-signed APK.

## Update from a browser

Replace `meld-source.zip` in the root with the next complete source archive, using exactly the same filename. Commit the replacement to `main`. Do not unpack the source into GitHub or upload a separate UI overlay. The runner uses a fresh build directory every time. Increase the app version code inside future source archives as appropriate, and retain the `.glass` package suffix and signing key for compatible updates.

## Status

The unified UI source has been syntax-checked but its full Gradle compilation and device behavior remain unverified. See the source audit for retained Material-based controls and other limitations.
