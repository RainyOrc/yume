# Yume credits

Yume is a personal, non-commercial fork and modification of Mochy Music by realidkroo (https://github.com/realidkroo/mochy-music). Yume is free software licensed under the GNU General Public License v3.0 (GPL-3.0); see [LICENSE](LICENSE).

The credit block and project credits below are copied verbatim from the original project's README.

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->

---

## These incredible project helped mochy a lot! check them out too :3

- **ViviMusic** by [vivizzz007Z](https://github.com/vivizzz007Z) )[Their repo](https://github.com/vivizzz007/vivi-music)) -- For the base app. This app is a fork from this project.
- **Metrolist** by [Mostafa Alagamy](https://github.com/mostafaalagamy) ([Repository](https://github.com/mostafaalagamy/Metrolist)) -- For the base framework.
- **SimpMusic** by [maxrave-dev](https://github.com/maxrave-dev) ([Repository](https://github.com/maxrave-dev/SimpMusic)) -- For the lyrics API provider.
- **Archivetune** by [Rukamori](https://github.com/rukamori) ([Repository](https://github.com/rukamori/ArchiveTune)) -- For design and architectural inspiration.
- **RiMusic / InnerTube** by [fast4x](https://github.com/fast4x) ([Repository](https://github.com/fast4x/RiMusic)) -- For YouTube Music InnerTube API service wrapper.
- **LRCLib** by [tranxuanthang](https://github.com/tranxuanthang) ([Repository](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/)) -- For synchronized LRC lyrics provider integration.
- **Monochrome Music** by [monochrome-music](https://github.com/monochrome-music) ([Repository](https://github.com/monochrome-music/monochrome) / ([Website](https://monochrome.st)) -- Flac streams, visit their web, very cool one.
- **Auto Eq** ([Web](https://autoeq.app)) -- The equalizer database
- **lrc.red** ([Web](https://lrc.red)) -- Word-timed lyrics for millions of songs, free for everyone
- **InnertubeX** by [nyxiereal](https://github.com/nyxiereal) [Their repo](https://github.com/metrolistGroup/innertubex) For The Youtube stream extration lib
- **Kurl** by [John Shields](https://github.com/johnshields) [Their repo](https://github.com/johnshields/kurl) The default music link resolver for "Share to streaming apps", and it can be self-hosted (see [docs/notes/link-resolvers.md](docs/notes/link-resolvers.md))
- **Redomi** by [acszo](https://github.com/acszo) [Their repo](https://github.com/acszo/Redomi) Inspiration for finding a song across streaming services

---

## Open source APIs mochy talks to!!

These are the open source apis and server we get gets its lyrics, streams and data from. They r free for everyone because of these good people, so go give them a star!

- **LyricsPlus** by [Ibra Al Tabian](https://github.com/ibratabian17) ([repos](https://github.com/ibratabian17/LyricsPlus)) s
- **Better Lyrics API** by [Boidushya](https://github.com/boidushya) ([repos](https://github.com/better-lyrics/api)) 
- **LRCLIB** by [tranxuanthang](https://github.com/tranxuanthang) ([repos](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/)) 
- **SimpMusic Lyrics** by [maxrave-dev](https://github.com/maxrave-dev) ([repos](https://github.com/maxrave-dev/SimpMusic))
- **Unison Lyrics** ([repos](https://github.com/better-lyrics/unison))

---

## Yume Liquid Glass

Yume's Liquid Glass nav bar and mini player are built on and adapted from open source work. The following projects' code is reused in Yume under their licenses, with attribution kept in the source headers:

- **BitChord** by kushagrasinghx ([Repository](https://github.com/kushagrasinghx/BitChord)) — GPL-3.0. The collapsing glass nav bar and now playing accessory (`LiquidGlassNavBar.kt`), the glass rendering glue (`LiquidGlassPort.kt`), and the tab bar changes are adapted from BitChord; see also its credits to Echo Music.
- **Echo Music** by EchoMusicApp ([Repository](https://github.com/EchoMusicApp/Echo-Music)) — GPL-3.0. FloatingTabBar modifications (centred cluster, row layout, centre-aligned collapse) and the `GlassEffectConfig` / `Modifier.liquidGlass` recipe.
- **backdrop** by Kyant0 ([Repository](https://github.com/Kyant0/backdrop)) — Apache-2.0. Vendored source (v2.0.0) under `ui/component/backdrop`, with a resolution-scale addition. Glass blur, vibrancy, lens refraction, highlights and shadows.
- **FloatingTabBar** by Elyes Mansour ([Repository](https://github.com/elyesmansour/compose-floating-tab-bar)) — Apache-2.0. Vendored source (v1.0.1) under `ui/component/floatingtabbar`.
- **liquid_glass_easy** by Ahmed Gamil ([Package](https://pub.dev/packages/liquid_glass_easy)) — MIT. The selection pill's motion (travel spring, lift, acceleration squash, glass-to-flat hand-off) in `GlassSelectionPill.kt`.
- **Haze** by chrisbanes ([Repository](https://github.com/chrisbanes/Haze)) — Apache-2.0. Inspiration for the glass effect concept.

---

## Yume performance mode

Yume's high performance mode and refresh rate picker are adapted from **BitChord** by kushagrasinghx ([Repository](https://github.com/kushagrasinghx/BitChord)) — GPL-3.0. The display refresh-rate helpers (`ui/performance/DisplayRefreshRates.kt`), the window frame-rate request in `MainActivity.kt`, and the performance settings section (`PerformanceSection.kt`) follow BitChord's implementation.

## Yume Crescent

Crescent is Yume's UI foundation (colour, typography, shape, motion, haptics, icons, glass surfaces and large-title structure). Parts of it are adapted from the following projects:

- **BitChord** by TeamBitChord (https://github.com/TeamBitChord/BitChord) — GPL-3.0. Adapted for Crescent: `BitChordIcons.kt` → `YumeIcons.kt` (21 glyphs ported, GPL header kept); `ContinuousCornerShape.kt` and `SquirclePillShape.kt` → `ui/component/crescent/` (corner smoothing 0.607, squircle pill exponent 2.1); shape, motion and tactile values referenced by the Crescent design. No BitChord name, logo or SF Pro font is used in Yume.
- **Apple Human Interface Guidelines / Apple Music** — design principles only (regular/clear glass with adaptive scrim, semantic colours, restrained motion). No code, assets, fonts or 1:1 copies are used.
