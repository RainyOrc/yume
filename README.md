# Yume

![Yume](assets/yume-banner.png)

Yume started life as a fork of Mochy Music by realidkroo — https://github.com/realidkroo/mochy-music

**Yume** is a personal music player for Android, made for personal use and close friends. It is a rebranded fork with its own name, icon, links and release channel; the layout, screens, theme, fonts and motion stay the same as the app it came from. There is no Play Store release and no paywall: Yume is installed manually by sideloading an APK from this repository's GitHub Releases. Yume is free software under GPL-3.0 (see [LICENSE](LICENSE)).

## Install

1. On your phone, open the [latest release](../../releases/latest) of this repository.
2. Download the `.apk` that matches your phone. If you are not sure, pick **arm64**: almost every phone from the last 8 years uses it. The **universal** one works everywhere but is bigger.
3. Open the downloaded file. Android will ask you to allow installs from your browser or file manager; say yes (you can turn it off again afterwards).
4. Open Yume. It walks you through a username, importing (you can skip it) and a blur check. No account is needed to start listening.

| Build | Use it when |
|---|---|
| **arm64** | Almost every phone. Pick this one. |
| **Universal** | You are not sure, or you use an emulator. It is bigger. |

To update, install the newer APK over the old one and your library stays. Inside the app, Yume checks this fork's own GitHub Releases when the build is configured with this fork's repository (`yume.repository` or `GITHUB_REPOSITORY`); if no repository is configured, update checks and repository links stay off. The update check never falls back to another project's releases.

> [!TIP]
> Only download Yume from this repository's Releases page. An APK from a random file host or chat message could be modified.

> [!NOTE]
> Yume supports Android 8.0 and newer. Android 7 works unofficially.

## Notes

- Search, play, lyrics and downloads work without an account. Signing in is only for syncing your YouTube Music library, importing playlists from other services, and Discord status.
- Sign-in opens the service's real login page inside the app. Your password is typed into that page, not into a Yume form, and it is not stored. The session token stays in the app's private storage on your phone.
- Yume has no account system of its own and does not run a server that collects logins.
- Features that depended on the original project's own servers (its social server, official module store/feed and similar links) are switched off in Yume.
- Source pack (`.mochypck`), backup and module file formats keep their existing internal names so existing files and modules continue to work.

## Build it yourself

You need Android Studio (with JDK 21, Android SDK 36 and NDK `27.0.12077973`) or a GitHub Actions runner. Clone this repository, open it in Android Studio once, then build and test with Gradle:

```bash
./gradlew :app:assembleUniversalFossDebug --no-configuration-cache --console=plain
./gradlew :app:testUniversalFossDebugUnitTest --no-configuration-cache --console=plain
```

To enable update checks and repository links in a local build, add your fork's `owner/repo` to `local.properties` (never committed):

```properties
yume.repository=owner/repo
```

Optional keys for Last.fm and Discord features also go in `local.properties`; Yume builds and runs without them:

```properties
LASTFM_API_KEY=...
LASTFM_SECRET=...
DISCORD_CLIENT_ID=...
```

The release workflow (`.github/workflows/yume-release.yml`) builds the signed `arm64` and `universal` APKs on a `yume-*` tag. Do not commit keystores, passwords or API keys.

## Disclaimer

Yume is an independent, unofficial project made for personal use. It is provided as is, without warranty of any kind.

- Yume is free software; it is not sold or monetized and has no paywalls, ads or paid features.
- Yume does not host, store or distribute any music. Everything is fetched from third-party services when you ask for it, and those services can change or stop working at any time.
- Yume is **not affiliated with, endorsed by, or sponsored by** YouTube, YouTube Music, Google, Spotify, Apple, Last.fm, Shazam, Discord or any other service it can connect to. All names, logos and brands belong to their respective owners.
- You are responsible for how you use the app, including the terms of service of the accounts and services you connect and the copyright laws where you live.
- Importing from other services uses your own account. Don't share your login data or tokens with anyone.

---

## Credits

Yume's Liquid Glass nav bar and mini player are built on and adapted from open source work. The following projects' code is reused in Yume under their licenses, with attribution kept in the source headers:

- **BitChord** by kushagrasinghx ([Repository](https://github.com/kushagrasinghx/BitChord)) — GPL-3.0. Collapsing glass nav bar and now playing accessory, and the glass rendering glue.
- **Echo Music** by EchoMusicApp ([Repository](https://github.com/EchoMusicApp/Echo-Music)) — GPL-3.0. FloatingTabBar modifications and Liquid Glass styling and motion.
- **backdrop** by Kyant0 ([Repository](https://github.com/Kyant0/backdrop)) — Apache-2.0. Vendored glass blur, vibrancy and lens refraction library.
- **FloatingTabBar** by Elyes Mansour ([Repository](https://github.com/elyesmansour/compose-floating-tab-bar)) — Apache-2.0. Vendored floating tab bar.
- **liquid_glass_easy** by Ahmed Gamil ([Package](https://pub.dev/packages/liquid_glass_easy)) — MIT. Selection pill motion.
- **Haze** by chrisbanes ([Repository](https://github.com/chrisbanes/Haze)) — Apache-2.0. Inspiration for the glass effect concept.

Yume's high performance mode and refresh rate picker are adapted from **BitChord** by kushagrasinghx ([Repository](https://github.com/kushagrasinghx/BitChord)) — GPL-3.0.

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
