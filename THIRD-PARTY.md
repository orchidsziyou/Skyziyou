# Third-party components

Skyziyou itself is licensed under the [MIT License](LICENSE). This file lists the
third-party components it bundles or needs at runtime, and the notices they require.

## Bundled (Jar-in-Jar)

### JLayer 1.0.1 — LGPL-2.1

- Used for decoding user-imported MP3 chat sounds.
- Project: <http://www.javazoom.net/javalayer/javalayer.html>
- Maven coordinates: `javazoom:jlayer:1.0.1` (source jar available from Maven Central).
- Bundled **unmodified** as a nested jar inside `META-INF/jars/`, so it stays a
  separate, replaceable library: delete/replace that nested jar to use your own build.
- The full LGPL-2.1 text: <https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html>

OGG Vorbis decoding uses the JOrbis copy that ships inside Minecraft itself and is not
redistributed here.

## Runtime dependencies (not bundled)

These are installed by the user through the mod loader and are not part of this
project's jar:

| Component | License |
|---|---|
| Fabric Loader | Apache-2.0 |
| Fabric API | Apache-2.0 |
| Fabric Language Kotlin | Apache-2.0 |
| Kotlin standard library | Apache-2.0 |
| Minecraft / Mojang libraries | not redistributed; subject to the Minecraft EULA |

## Reference projects

[SkyHanni](https://github.com/SkyHanniStudios/SkyHanni) (LGPL-2.1) was used as a
behavioural reference for Hypixel chat formats, SkyBlock overhead holograms and config
UI styling. **No SkyHanni source code is included in this project** — its features here
are independent reimplementations, and the only shared material is game data (boss and
mob names, chat prefixes) that is not copyrightable. Any future change that does copy
code from an LGPL-2.1 project must keep that part under LGPL-2.1.
