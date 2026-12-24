# Yume

![Yume](assets/yume-banner.png)

Yume empezó como un fork de Mochy Music de realidkroo — https://github.com/realidkroo/mochy-music

Yume started life as a fork of Mochy Music by realidkroo — https://github.com/realidkroo/mochy-music

**Yume** es un reproductor de música personal para Android, hecho para uso personal y amigos cercanos. Es un fork con nombre, icono, enlaces y canal de lanzamiento propios; la disposición, las pantallas, el tema, las fuentes y el movimiento siguen igual. No está en Play Store y no tiene muros de pago: se instala manualmente con un APK desde GitHub Releases de este repositorio. Yume es software libre bajo GPL-3.0 (ver [LICENSE](LICENSE)).

## Instalación

1. En tu teléfono, abre la [última versión](../../releases/latest) de este repositorio.
2. Descarga el `.apk` que corresponda a tu teléfono. Si no estás seguro, elige **arm64**: casi todos los teléfonos de los últimos 8 años lo usan. La versión **universal** funciona en todos pero pesa más.
3. Abre el archivo descargado. Android te pedirá permitir instalaciones desde tu navegador o gestor de archivos; acepta (puedes desactivarlo después).
4. Abre Yume. Te guía para elegir un nombre de usuario, importar (puedes saltarlo) y una comprobación de desenfoque. No hace falta una cuenta para empezar a escuchar.

| Compilación | Cuándo usarla |
|---|---|
| **arm64** | Casi cualquier teléfono. Elige esta. |
| **Universal** | Si no estás seguro o usas un emulador. Pesa más. |

Para actualizar, instala el APK nuevo encima del anterior y tu biblioteca se conserva. Dentro de la app, Yume busca actualizaciones en los GitHub Releases de este fork cuando la compilación está configurada con el repositorio del fork (`yume.repository` o `GITHUB_REPOSITORY`); si no hay repositorio configurado, la búsqueda de actualizaciones y los enlaces al repositorio quedan desactivados. Nunca usa los lanzamientos de otro proyecto.

> [!NOTE]
> Yume es compatible con Android 8.0 o superior. Android 7 funciona de forma no oficial.

## Licencia y créditos

Yume es software libre bajo GPL-3.0; consulta [LICENSE](LICENSE). Yume es un fork personal y sin fines comerciales de Mochy Music, creado por realidkroo: https://github.com/realidkroo/mochy-music. Los créditos originales se conservan íntegros más abajo.

La barra de navegación y el mini reproductor Liquid Glass de Yume están construidos y adaptados a partir de trabajo de código abierto. El código de los siguientes proyectos se reutiliza en Yume bajo sus licencias, con la atribución conservada en las cabeceras del código:

- **BitChord** de kushagrasinghx ([Repositorio](https://github.com/kushagrasinghx/BitChord)) — GPL-3.0. Barra de navegación de cristal que se colapsa, accesorio de reproducción actual y la integración del vidrio.
- **Echo Music** de EchoMusicApp ([Repositorio](https://github.com/EchoMusicApp/Echo-Music)) — GPL-3.0. Cambios en FloatingTabBar y estilo y movimiento de Liquid Glass.
- **backdrop** de Kyant0 ([Repositorio](https://github.com/Kyant0/backdrop)) — Apache-2.0. Biblioteca de desenfoque, vibrancia y refracción con lente, incluida como código fuente.
- **FloatingTabBar** de Elyes Mansour ([Repositorio](https://github.com/elyesmansour/compose-floating-tab-bar)) — Apache-2.0. Barra de pestañas flotante incluida como código fuente.
- **liquid_glass_easy** de Ahmed Gamil ([Paquete](https://pub.dev/packages/liquid_glass_easy)) — MIT. Movimiento de la píldora de selección.
- **Haze** de chrisbanes ([Repositorio](https://github.com/chrisbanes/Haze)) — Apache-2.0. Inspiración para el concepto del efecto de vidrio.

El modo de alto rendimiento y el selector de frecuencia de actualización de Yume están adaptados de **BitChord** de kushagrasinghx ([Repositorio](https://github.com/kushagrasinghx/BitChord)) — GPL-3.0.

---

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
