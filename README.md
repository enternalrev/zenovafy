# Zenovafy

**Liquid-glass music streaming for Android.** A dark, ambient, Jetpack Compose music app with
free streaming search, 320 kbps playback, synced lyrics, queues, likes and local playlists.

Built from the ideas of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) and
[PikaMusic](https://github.com/sauravverse1-ship-it/PikaMusic), with a visual system generated
by [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill).

## Features

- **Home feed** — "Made for You", "Trending Now", "Bollywood Goes Big", "Global Charts",
  "Punjabi Party" and "Lo-Fi & Chill" carousels, plus Recently Played.
- **Search** — instant search across the JioSaavn catalog with trending chips and per-track
  overflow actions (play next, add to queue, add to playlist).
- **Background playback** — Media3 ExoPlayer inside a `MediaSessionService` with lock-screen
  and notification controls, audio-focus handling, shuffle and repeat (off / all / one).
- **Full-screen player** — frosted-glass artwork frame, seek bar, transport controls,
  animated queue sheet and a lyrics sheet that auto-scrolls and highlights the active line.
- **Synced lyrics** — time-synced LRC when available (LRCLIB), with plain-text fallback.
- **Library** — Liked Songs, playlists (create / delete / add / remove) and Recently Played,
  persisted locally on device with `SharedPreferences` + JSON codecs.

## Design system

| Token | Value | Token | Value |
| --- | --- | --- | --- |
| Background | `#0F0F23` / deep `#0A0A1A` | Primary | `#1E1B4B` |
| Secondary | `#4338CA` | Accent / CTA | `#22C55E` |
| Foreground | `#F8FAFC` | Muted | `#94A3B8` |
| Card | `#1B1B30` | Border | `#312E81` |
| Destructive | `#EF4444` | | |

- **Typography:** *Righteous* for display headings, *Poppins* for body/UI text (bundled offline).
- **Style:** Dark Mode OLED + Liquid Glass — translucent gradient surfaces, 1dp specular borders,
  drifting radial orbs over a midnight gradient, 48dp minimum touch targets, WCAG-friendly text
  contrast, and edge-to-edge layout with status/navigation bar insets.

## Architecture

```
app/src/main/java/com/zenovafy/app/
├── MainActivity.kt                 # Edge-to-edge Compose entry point
├── model/Models.kt                 # Song, HomeSection, Playlist, LyricLine, Lyrics, RepeatMode
├── data/
│   ├── SaavnApi.kt / SaavnParser.kt  # JioSaavn search + DES media-URL decryption (320kbps)
│   ├── LyricsApi.kt                  # LRCLIB lookup
│   ├── LrcParser.kt                  # Synced LRC parser + active-line lookup
│   ├── SongCodec.kt                  # JSON persistence codecs
│   └── MusicRepository.kt            # Catalog, caches, favorites, playlists, recents
├── playback/
│   ├── PlaybackService.kt            # MediaSessionService hosting ExoPlayer
│   └── PlayerConnection.kt           # MediaController binding + MediaItem mapping
├── viewmodel/ZenovafyViewModel.kt    # StateFlows for home/search/player/lyrics/library
└── ui/
    ├── App.kt                        # Scaffold: tabs, mini-player, overlays, playlist sheet
    ├── Format.kt                     # Duration + greeting formatting
    ├── theme/Theme.kt                # Colors, fonts, Material3 typography
    ├── components/Components.kt      # LiquidBackground, GlassCard, SongRow, MiniPlayer, etc.
    └── screens/                      # Home, Search, Library, Playlist, Player (+ sheets)
```

Playback flow: `ZenovafyViewModel.playQueue` resolves a `Song` list to Media3 `MediaItem`s via
`PlayerConnection.mediaItemFor`, using `SaavnParser.streamUrl` (DES-decrypts
`encrypted_media_url`, upgrades `_96.mp4` → `_320.mp4` when the track advertises 320 kbps).
The service keeps playback alive in the background; the UI observes state through the
`MediaController` listener and a 300ms position ticker.

## Build locally

Requirements: JDK 17, Android SDK Platform 35 + Build-Tools 35.0.0, Gradle 8.9.

```bash
gradle testDebugUnitTest      # JVM unit tests (parsers, codecs, formatting)
gradle assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
```

For a signed release build, provide a keystore via environment variables:

```bash
export ZENOVAFY_KEYSTORE_PATH=/path/to/release.jks
export ZENOVAFY_KEYSTORE_PASSWORD=...
export ZENOVAFY_KEY_ALIAS=...
export ZENOVAFY_KEY_PASSWORD=...
gradle assembleRelease -PzenovafyVersionName=1.0.0
```

## CI, APK & releases

`.github/workflows/build-apk.yml` runs on every push/PR to `main` and on `v*` tags:

1. Runs unit tests (`testDebugUnitTest`).
2. Builds the debug APK and uploads it as the `Zenovafy-debug-apk` workflow artifact.
3. On `v*` tags, decodes the release keystore from repository secrets, builds a signed
   `app-release.apk`, and publishes a GitHub Release with both `Zenovafy-release.apk` and
   `Zenovafy-debug.apk`.

Required repository secrets for signed releases: `ANDROID_KEYSTORE_BASE64`,
`ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.

To cut a release: `git tag v1.0.0 && git push origin v1.0.0`.

## Credits & license

- Inspired by [SimpMusic](https://github.com/maxrave-dev/SimpMusic) by maxrave-dev and
  [PikaMusic](https://github.com/sauravverse1-ship-it/PikaMusic) by Saurav Verse.
- Design system generated with [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill).
- Catalog and audio streams via JioSaavn's public web API; lyrics via
  [LRCLIB](https://lrclib.net). Zenovafy is not affiliated with or endorsed by JioSaavn,
  SimpMusic or PikaMusic; use it only with content you are entitled to stream.
- Fonts: Righteous and Poppins (SIL Open Font License 1.1).

Licensed under the [GNU General Public License v3.0](LICENSE).
