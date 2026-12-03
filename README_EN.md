# Skyziyou

English | [简体中文](./README.md)

> This mod was generated with AI assistance; please do not use it if that bothers you.

A multi-feature Minecraft Fabric client mod (mainly for Hypixel SkyBlock): hold a customizable key to open an 8-direction radial wheel in the center of the screen, flick the mouse toward a direction to select a sector, then left click (or release the key) to quickly run a preset command or send a chat message. It also ships custom key shortcuts, user-defined command aliases, chat rules that trigger actions per chat channel, an automatic party-chat report of mineshaft corpse counts when entering a Glacial Tunnels mineshaft, and automatic party invites via private messages. Both **Minecraft 26.1, 26.2 and 26.3** are supported — a single source tree builds a separate jar for each version.

## Screenshots

**In-game wheel:**

![In-game wheel](UI.png)

**Settings — Entity Highlights:**

![Entity Highlights settings page](settingpage.png)

**Settings — Custom Chat Rules:**

![Custom Chat Rules settings page](settingpage2.png)

## Features

- **8-direction wheel**: Up, Up Right, Right, Down Right, Down, Down Left, Left, Up Left — each slot is independently configurable
- **Two entry types**:
  - Entries starting with `/` are executed as **commands**
  - Everything else is sent as a **chat message**
- **Two trigger modes**: left click to run, or enable "Execute On Release" to run when the trigger key is released
- **Smart interaction**:
  - The **camera is locked** while the wheel is open, so picking a sector never turns your view
  - **Vanilla mouse clicks are swallowed** while the wheel is open — no accidental attacks or block placements
  - Right click cancels anytime; the wheel auto-closes after a configurable timeout
- **Built-in category settings menu**: type `/skyziyou` or `/sz` in game; a dark SkyHanni-style layout with a left category sidebar and green ✓ / red ✕ toggles, every feature has its own sub-page, changes apply instantly and are saved on Esc/Done; the button at the bottom of the sidebar switches the interface language between **English / 中文** (settings UI only, sent chat/commands are unchanged)
- **General tab**: shows the running mod version (read from Fabric Loader by mod id, so it can never pick up another mod's metadata), GitHub links (a button opens them in the system browser), and a **manual update check** — one button queries GitHub's latest release and reports "up to date / new version available" on the page. It is strictly read-only: nothing is downloaded or installed automatically; when an update exists you open the Releases page and install it yourself
- **Profiles**: switch the **8 wheel slots** and the **custom shortcuts** per situation — click a profile name in the "Profiles" sub-page to activate it, duplicate the current one, create a blank one, rename or delete (at least one always remains). **Every other setting (trigger key, dead zone, aliases, chat rules, sounds, alerts, highlights, ...) is global and shared by all profiles.** Switching closes an open wheel and requires shortcuts to be pressed again, so the old profile's entries can never fire.
- **Custom key shortcuts**: bind any key (including mouse buttons, e.g. numpad 2) directly to a command or chat message and run it with a single press — configured in the "Custom Shortcuts" sub-page; each shortcut can be toggled on/off individually, and key conflicts are flagged in red
- **Custom Command Aliases**: rewrite a command you type into another command or a chat message — configured in the "Command Aliases" sub-page, two boxes per row
  - First box: the command you type (with or without the leading `/`, e.g. `/home`); second box: what actually runs (`/` prefix = command, otherwise chat)
  - **Exact match only** (case-insensitive): typing the alias with extra arguments does not match and the original command is sent unchanged
  - Master switch, per-row on/off toggle, and an optional local log line whenever a command is rewritten
  - Brand-new installs start with one sample alias `/pl` -> `/p leave` (removable; seeded once only while no config file exists, never re-added)
- **Screen Alerts**: when watched text appears in chat, a large centred banner pops up near the top of the screen for 4 seconds — configured in the "Screen Alerts" sub-page, two boxes per row
  - First box: chat text to watch (case-insensitive contains); second box: the banner text to display (falls back to the trigger text when blank); the row-end button restricts it to one channel (ANY / party / guild / all / private / system, ANY by default)
  - Banner text supports § colour codes and the `[player]` (sender name) / `[me]` (your name) placeholders
  - Banner font size is adjustable with −/+ on the settings page (1.0–5.0x, step 0.25) with a live preview at actual in-game size
  - The **Adjust** button in the top right opens a "position and appearance" sub-page with four sliders: X / Y position (percent of the screen, 0–100%), font size (1.0–5.0x) and text colour (12 presets, with a colour chip on the slider). Dragging applies instantly; the screen-shaped live preview below reflects position, size and colour at once, and **Reset** (50% / 16% / 2.5x / amber) plus a Back button sit at the bottom
  - Repeating the same banner just refreshes its timer instead of stacking; distinct banners stack vertically (5 at most); pure client-side HUD draw, sends no packets
- **Entity Highlights**: type a mob name in the "Entity Highlights" sub-page and every living entity whose display name contains it (case-insensitive) gets the vanilla glowing outline, **visible through walls** — handy for finding mobs or NPCs
  - Each row: on/off -> entity name -> outline colour (click to cycle 15 vanilla colours: red, gold, yellow, green, aqua, blue, light purple, white, ...) -> delete; when several rows match, the first one wins
  - Matches both the entity's own name and the **hologram text above it** (Hypixel NPC/mob names sit on invisible armour stands, e.g. the hub Blacksmith); the mob body itself is what glows
  - Pure vanilla mechanics (entity shared glow bit + client-side scoreboard team colour): no render Mixins, no packets; armour stands and your own player are skipped
  - Note: `setGlowingTag` is a no-op on the physical client, so a one-method Mixin Invoker (`EntityAccessor`) calls the protected `setSharedFlag(6, true)` directly
  - Spawn-driven matching plus a cheap full reconcile every 2 seconds as a safety net (late-arriving hologram names self-heal within 2s): only ~0.5 world passes per second in steady state, and per-tick work only maintains the small highlighted set
- **Custom Chat Rules**: match incoming chat lines by channel (ANY / party / guild / all chat / private message / system) and automatically send a reply or run a command — configured in the "Custom Chat Rules" sub-page
  - Matching: contains or full regex matching, with a per-rule **Aa** toggle for case sensitivity (case-insensitive by default; an invalid regex is reported once and then disabled automatically)
  - Actions starting with `/` run as commands; everything else is sent as a chat message
  - Placeholders: `[player]` = the sender's name, `[me]` = your own name; regex rules additionally support `$1`–`$9` capture-group substitution
  - Channel prefixes are recognized by the server-sent section colour codes, so players cannot fake party/guild lines by typing them
  - Every rule has a 3s cooldown, all actions go through a global queue throttled to one message per second (cleared on disconnect), and rules can be restricted to Hypixel only
  - **Match own messages** (off by default): your own party/guild/all echo is normally skipped so a rule's action cannot re-trigger itself; enabling it lets rules react to your own lines (handy for solo testing, but may loop). With `Log` on, every skipped own line is reported in chat
  - **Quick on/off hotkey**: an optional key at the bottom of the page (click, then press any key or mouse button; Esc cancels) flips the whole feature's master switch in game. The per-rule on/off flags are untouched, and turning it off also drops delayed actions that have not fired yet. Each toggle prints a local chat line and shows a banner near the top of the screen (subject to the Screen Alerts master switch); a clash with the wheel trigger or a shortcut shows `§c⚠` on the button
  - Brand-new installs start with two sample guild rules: `@[me] !i` -> `/p [player]` and `@[me] boop` -> `/boop [player]` (regex mode; freely editable/removable, seeded once only)
- **Chat Sounds**: matches chat content exactly like Custom Chat Rules, but instead of running an action it **plays a sound locally** (no packets, no messages) — configured in the "Chat Sounds" sub-page
  - 23 curated built-in vanilla sounds (XP orb "ding", note blocks, cat meow, wolf bark, level-up, bell, ender dragon...): no resource pack needed
  - **Custom sounds supported**: click "＋ Add custom sound…" in the sound picker, choose a local **.ogg (Ogg Vorbis) or .mp3** file (≤ 10 MB, ≤ 60 s), give it a name and it is ready to use — MP3 is decoded on import, the original file is kept in `config/skyziyou/sounds/`, no restart or resource reload needed; rename/delete included
  - The per-row sound button opens a **scrollable sound picker** listing every built-in and custom sound with a ▶ preview per entry; a separate ▶ next to the button previews the row's sound with its repeat count
  - The first list row is a fixed **On death** trigger using two signals: the vanilla death screen (any server or singleplayer) **or** SkyBlock's `☠ You …` death notice (Hypixel suppresses the vanilla screen and this also covers dungeon ghost deaths); signals within 3 s collapse into one play. Language-independent, off by default, sound and repeat count configurable
  - Each row: on/off → match text → sound → ▶ → repeat count (×1–×5, ~0.25s apart) → channel (ANY/PC/GC/AC/PM/SYS) → Aa case → contains/regex; matching, the `[me]` placeholder and regex protection are identical to chat rules, with a 2s per-rule cooldown. The **Log** toggle at the top (on by default) prints a local line on every fire
- **Mineshaft Corpse Report**: right after entering a Glacial Tunnels mineshaft, reads the "Frozen Corpses" section of the tab list and sends the corpse counts per type to party chat once — configured in the "Mineshaft Corpses" sub-page
  - Detailed (default): `/pc Frozen Corpses (4): 2x Lapis, 1x Umber, 1x Vanguard`; brief: `/pc Corpses (4): 2l 1u 1vg` (l/t/u/vg = Lapis/Tungsten/Umber/Vanguard; only types present in the shaft are listed)
  - Data comes straight from tab text — **no entity scanning and no view-distance dependence**; the message is sent within about a second of the shaft loading, exactly once per mineshaft, and rearms only after leaving
  - Master switch, Hypixel-only restriction and detailed/brief format toggle (enabled by default, detailed format by default)
  - **Corpse highlighting**: with "Highlight Corpses" enabled on the same page, every second inside a mineshaft the client scans the already-synced armour stands, identifies the four corpse types by their head item id (Lapis dark blue / Tungsten gray / Umber gold / Vanguard blue) and gives them the vanilla glowing outline within an adjustable distance (24 blocks by default, 8–48) — **visible through walls**; the outline is dropped on leaving the shaft, disabling the feature or walking out of range, with a 6-block hysteresis so the boundary does not flicker
  - Purely client-side: it reads entities the server already streams and sets a local glow flag, sending no packets. The Debug overlay on the Entity Highlights page also lists detected corpse types, distances and whether they currently glow
- **Auto Party Invite**: when a Hypixel private message contains exactly `!invite`, automatically runs `/p <player>` (60s per-player cooldown, commands queued 1s apart)

## Requirements

| Component | Version |
|---|---|
| Minecraft | **26.1.x, 26.2 or 26.3** (download the jar matching your game version) |
| Fabric Loader | >= 0.19.0 |
| Fabric API | latest build matching your game version |
| Fabric Language Kotlin | >= 1.13.0 |
| Java | >= 25 |

Client-side only; servers do not need to install anything.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/)
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) and [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) into your `mods` folder
3. Download the mod jar matching **your Minecraft version** from the [Releases](../../releases) page (the filename contains `mc26.1`, `mc26.2` or `mc26.3`) into your `mods` folder
4. Start the game

## Usage

1. Type `/skyziyou` (or the short form `/sz`) in game to open the settings menu and switch feature categories from the left sidebar
2. Open the **Command Wheel** sub-page, click the **Wheel Keybind** button, then press any key (or mouse button) to bind the trigger
3. Fill in the 8 input boxes with the command or message for each direction (leave a slot empty to disable it)
4. Hold the trigger key to open the wheel → flick the mouse toward a direction → left click (or release the key) to run it
5. Right click, or wait for the timeout, to close without running anything
6. Extra direct shortcuts: open the "Custom Shortcuts" sub-page, add a row and bind a key with a command (e.g. numpad 2 → `/is`)
7. Command aliases: open the "Command Aliases" sub-page; each row is **command you type → what actually runs**, e.g. `/home` → `/warp base`. A target without a leading `/` is sent as chat
8. Screen alerts: open the "Screen Alerts" sub-page; each row is **chat text to watch → banner shown on screen → watched channel**, shown for 4 seconds when matched. Use the `[player]`, `[me]` placeholders and § colour codes
9. Automated chat rules: open the "Custom Chat Rules" sub-page; each row is **match text → action (`/` prefix = command) → channel → Aa case toggle → contains/regex mode**. Use the `[player]`, `[me]` and `$1`–`$9` placeholders
10. Chat sounds: open the "Chat Sounds" sub-page; each row is **match text → sound picker → ▶ preview → ×n repeat count → channel → Aa → contains/regex**. Built-in or your own imported .ogg/.mp3 sound plays locally on a match — handy for rare-drop or keyword alerts (cat meow, ding, bell...)
11. The mineshaft corpse report is enabled by default: entering a Glacial Tunnels mineshaft automatically sends the corpse counts via `/pc`; disable it or lift the Hypixel-only restriction in the "Mineshaft Corpses" sub-page
12. The `!invite` PM auto-invite is enabled by default; disable it or lift the Hypixel-only restriction in the "Auto Party Invite" sub-page
13. Entity highlights: open the "Entity Highlights" sub-page; each row is **entity name -> outline colour**; matched mobs glow and show through walls. Living mobs only (armour stands excluded)
14. All settings are stored in `.minecraft/config/skyziyou.json`; edit it manually if needed, or delete the file to reset (a legacy `commandwheel.json` is migrated automatically on first launch)

## Configuration guide and examples

Common row-list conventions on every sub-page: the leading ✓/✕ toggles that row, the red X at the end deletes it, the bottom button adds a new row, scroll when the list overflows, changes apply instantly and are saved on Esc/Done.

### Custom Chat Rules

Three master switches at the top of the page: **Enabled** (master switch), **Log** (print a local `[ChatRules] ...` line whenever a rule fires, handy for testing), and **Hypixel Only** (restrict everything to Hypixel — recommended to leave on).

Each row, left to right:

| Control | Meaning |
|---|---|
| ✓/✕ | Enable/disable this single rule |
| Match (first box) | Chat text to match |
| Action (second box) | What runs on a match: a leading `/` runs it as a command, otherwise it is sent as chat |
| Delay button (0s–10s) | Click to cycle 0→1→…→10 seconds; on a match the action waits that many seconds before running (0s = immediate). While pending, a one-shot on-screen banner shows "running XXX in N s" (controlled by the Screen Alerts master switch, fades after 4 s). A pending action is auto-cancelled if the rule/master switch is turned off, the row is deleted, you disconnect, or you leave Hypixel during the countdown |
| Channel button (ANY/PC/GC/AC/PM/SYS) | Fire only on the chosen channel: ANY=all channels, PC=party, GC=guild, AC=all/public chat, PM=private message, SYS=system message |
| Aa | Green = ignore case, red = match case |
| `.*`/Ab | Green `.*` = regex mode, grey Ab = plain "contains text" mode |
| X | Delete this row |

Matching runs against the **message body only** (the `Party > name:` prefix and colour codes are stripped first). Channels are recognized by the server-sent section colour codes, so typing the words "Party >" into all chat cannot fake a party line.

Placeholders (available in both the match and action boxes):

- `[me]`: your own name (in the match box this lets a rule react to being mentioned)
- `[player]`: the sender's clean username (empty on SYS lines, which have no sender)
- `$1`–`$9`: regex mode only — substituted with the corresponding capture group

Examples:

| Channel | Mode | Match | Action | What it does |
|---|---|---|---|---|
| PC | contains | `!warp` | `/p warp` | When anyone in party says `!warp`, run `/p warp` to warp the party |
| GC | regex | `@[me] !i` | `/p [player]` | Someone types `@YourName !i` in guild → auto-invite them (seeded on first run) |
| GC | regex | `@[me] boop` | `/boop [player]` | Someone @s you with "boop" in guild → boop them back (seeded on first run) |
| PM | regex | `^!pay (\d+)$` | `/pay [player] $1` | A whisper `!pay 1000` → runs `/pay Sender 1000` (be careful with auto-payment rules) |
| ANY | contains | `[me] afk?` | `/pc back soon` | Anyone asks in any channel whether you are afk → reply once in party chat |

Safety: your own messages and their echoes never trigger rules; every rule has a **3s cooldown**; all actions go through a global queue at **one message per second** (32 queued messages max, cleared on disconnect) so Hypixel never sees a burst; a malformed regex is reported once in chat and auto-disabled instead of crashing the game.

### Chat Sounds

Two switches at the top: **Enabled** (master switch) and **Log** (print a local `[ChatSounds] ...` line whenever a rule fires — on by default, handy for confirming a rule works). Firing a rule only plays a sound locally — **nothing is ever sent to the server**, so there is no Hypixel-only restriction; just flip the master switch off if you do not want the alerts in single-player.

Each row, left to right:

| Control | Meaning |
|---|---|
| ✓/✕ | Enable/disable this single rule |
| Match (text box) | Chat text to match (supports the `[me]` placeholder) |
| Sound button | Opens the **sound picker**: a scrollable list of all 23 built-in plus imported custom sounds; click an entry to select it, click its ▶ to preview |
| ▶ | Previews this row's selected sound with the current repeat count |
| ×n button | Cycles **×1..×5**: how many times the sound plays in a row (~0.25s apart) |
| Channel button (ANY/PC/GC/AC/PM/SYS) | Same as chat rules |
| Aa | Green = ignore case, red = match case |
| `.*`/Ab | Green `.*` = regex mode, grey Ab = plain contains mode |
| X | Delete this row |

**Custom sounds**: click **＋ Add custom sound…** at the bottom of the picker to open the native file chooser, pick an **.ogg (Ogg Vorbis) or .mp3** file (≤ 10 MB, ≤ 60 s), name it in the in-game dialog and press Import. Importing runs in the background (no game freeze) and the sound appears instantly under the "CUSTOM SOUNDS" section; each custom entry has ✎ rename and X delete buttons. The original file is copied to `.minecraft/config/skyziyou/sounds/` (MP3 is stored as-is and played from decoded PCM internally — no re-encoding, no quality loss); playback goes through a dedicated Java Sound channel independent of the game audio engine, game resources are never touched, and neither an F3+T resource reload nor headphone plugging / audio-device switching affects it. Bad format / corrupt file / oversize produces a clear localised error in the dialog. If a custom sound is deleted, rules referencing it show "(deleted custom sound)" — just pick another sound.

Examples:

| Channel | Mode | Match | Sound | What it does |
|---|---|---|---|---|
| SYS | contains | `RARE DROP!` | Cat Meow / Wolf Bark | An animal call alerts you on a rare drop |
| PC | contains | `[me]` | XP Orb (ding) | A soft "ding" whenever someone mentions you in party |
| ANY | regex | `\b(bingo|wither)\b` | Bell | Ring a bell on a keyword |

Safety mirrors chat rules: your own messages never trigger; every rule has a **2s cooldown** so chat spam cannot machine-gun sounds; a malformed regex is reported once and auto-disabled. Playback follows the game master volume (MASTER source, 2D with no attenuation).

### Command Aliases

Each row: ✓/✕ → the command you type (leading `/` optional) → what actually runs → X. Matching is **exact across the whole command** (case-insensitive); the alias with extra arguments does not match and the original command is sent unchanged. Only inputs starting with `/` are rewritten — use Custom Shortcuts for one-press plain chat.

| You type | Actually runs | Notes |
|---|---|---|
| `/pl` | `/p leave` | Instantly leave the party (seeded on first run) |
| `/dt` | `/warp dungeon_hub` | Shortcut to the Dungeon Hub warp |
| `/hi` | `hello everyone` | A target without `/` is sent as a chat message |

### Screen Alerts

Each row: ✓/✕ → trigger text (case-insensitive contains) → banner text (blank = show the matched text itself) → channel (ANY/PC/GC/AC/PM/SYS) → X. Banner text supports § colour codes and the `[player]` / `[me]` placeholders.

| Channel | Trigger | Banner text | What it does |
|---|---|---|---|
| PC | `warp` | `§a[player] §fstarted a warp` | Green notice naming whoever called warp in party |
| SYS | `You found` | `§6§lLoot drop!` | Big gold banner whenever a "You found …" loot line appears |
| PM | `!invite` | `§c[player] requests an invite` | Red notice for incoming invite-request whispers |

Banners stay for 4 seconds; repeated identical text refreshes the timer instead of stacking, and different banners stack up to 5; the −/+ buttons at the top set the font scale (1.0–5.0x) with a live, true-size preview below the list.

### Profiles

A profile bundles exactly two things: the **8 wheel slots** and the **custom shortcuts**. For example a "Dungeons" profile with `/warp dungeon_hub` and `/p warp`, and a "Mining" profile with mineshaft commands; switching back to "Daily" restores that set instantly.

| Action | Where | Notes |
|---|---|---|
| Switch | profile name button (left, 180px) | The current profile is marked with a green ●; clicking another one switches and saves |
| Duplicate | `Copy` in the row | Creates a new profile from that one (slots + shortcuts) and activates it |
| Delete | `X` in the row | At least one profile must remain; deleting the active one falls back to the first |
| Rename | bottom box + `Rename` | The box starts with the current name; insertion order is preserved |
| Create | `+ Copy current` / `+ New blank` | The first copies the active profile, the second creates 8 empty slots with no shortcuts |

In `config/skyziyou.json` the new fields are `activeProfile` and `profiles` (each with `wheelSlots` and `shortcuts`); a legacy top-level `slots` / `shortcuts` pair is migrated into the `Default` profile on first load, so nothing is lost.

### Custom Shortcuts

Each row: ✓/✕ → keybind button (click, then press any key or mouse button) → the command or message to run → X. It runs the instant the key is pressed, e.g. numpad `2` → `/is`, `G` → `/p warp`, a mouse side button → `/hub`. Binding two shortcuts to the same key shows a red ⚠ conflict warning above the list.

### Entity Highlights

Each row: ✓/✕ → entity name (case-insensitive contains) → colour button (click to cycle 15 vanilla colours) → X. Matches both the entity's own name and the hologram text above it; when multiple rows match one entity, the **topmost row wins**. Examples:

| Name | Colour | Purpose |
|---|---|---|
| `Blacksmith` | green | The hub Blacksmith NPC |
| `Lapis Zombie` | red | Lapis zombies in the mineshaft |
| `Ice Walker` | aqua | Ice Walkers in the mineshaft |

### Auto Party Invite

Fires only when a private message body is **exactly** `!invite` (case-insensitive); `!invite please` does not match. Per-player cooldown is 60 seconds, and the command joins the same one-per-second global queue.

## Building from Source

This repository uses [Stonecutter](https://github.com/kikugie-studio/stonecutter) to manage multiple versions: one source tree produces separate jars for 26.1, 26.2 and 26.3.

**JDK requirements**: any JDK 17 or newer is enough to run Gradle (the one from `JAVA_HOME` / PATH is used); the **JDK 25** needed for compilation and running the game is located automatically via the Gradle toolchain, and is provisioned through foojay if no local installation is found. No hard-coded JDK path needs to be configured.

```powershell
git clone https://github.com/orchidsziyou/Skyziyou.git
cd Skyziyou

# Windows (PowerShell) — note there must be no spaces around the colons in task names
.\gradlew.bat :26.1:build :26.2:build :26.3:build   # build all three versions
.\gradlew.bat :26.3:build                           # build only 26.3

# Linux / macOS
./gradlew :26.1:build :26.2:build :26.3:build
```

Build output (use the jar without the `-sources` suffix):

- 26.1: `versions/26.1/build/libs/Skyziyou-Fabric+mc26.1-<version>.jar`
- 26.2: `versions/26.2/build/libs/Skyziyou-Fabric+mc26.2-<version>.jar`
- 26.3: `versions/26.3/build/libs/Skyziyou-Fabric+mc26.3-<version>.jar`

Running `./gradlew build` without a version prefix only builds the currently active version.

## Project Structure

```
src/main/
├── java/com/skyziyou/mixin/
│   ├── MixinMouseHandler.java                  # Mixin: camera lock, click swallowing, mouse delta capture
│   ├── EntityAccessor.java                     # Mixin Invoker: setSharedFlag(6) to glow entities client-side
│   └── ClientCommonPacketListenerAccessor.java # Server brand accessor (Hypixel detection)
├── kotlin/com/skyziyou/
│   ├── SkyziyouMod.kt          # Mod entrypoint: config, renderer, event registration
│   ├── ConfigScreen.kt         # Category registry + BaseConfigScreen sidebar shell
│   ├── SkyWidgets.kt           # Dark-theme widgets: SkyButton / SkyToggle (✓/✕)
│   ├── GeneralScreen.kt        # General tab: version / GitHub links / update check entry
│   ├── UpdateChecker.kt        # Read-only GitHub latest-release query (background, no auto-download)
│   ├── WheelState.kt           # Core wheel state machine: open/select/close/execute
│   ├── Keys.kt                 # Key codes + polling (LWJGL is gone in 26.3)
│   ├── WheelRenderer.kt        # HUD rendering: scanline disc + text labels
│   ├── SkyziyouConfig.kt       # JSON config I/O (atomic writes, legacy config migration)
│   ├── WheelConfigScreen.kt    # Command Wheel settings sub-page
│   ├── Shortcuts.kt / ShortcutsScreen.kt       # Custom key shortcuts
│   └── features/
│       ├── ActionQueue.kt      # Global command/chat throttle queue (1 per second, cleared on disconnect)
│       ├── chat/               # Unified chat channel classifier + custom chat rules
│       │   ├── ChatChannel.kt / ChatClassifier.kt
│       │   └── ChatRulesFeature.kt / ChatRulesScreen.kt / ChatRulesToggle.kt
│       ├── sound/              # Chat-triggered playback of built-in vanilla sounds (curated list)
│       │   ├── SoundLibrary.kt / ChatSounds.kt
│       │   └── ChatSoundsScreen.kt
│       ├── command/            # Custom command aliases (typed-command rewrite)
│       │   └── CommandAliases.kt / CommandAliasesScreen.kt
│       ├── alert/              # Chat-keyword triggered centred screen banners
│       │   └── ScreenAlerts.kt / ScreenAlertsScreen.kt
│       ├── mineshaft/          # Reads tab corpse widget on shaft entry, reports via /pc
│       │   └── MineshaftCorpseReporter.kt / CorpseHighlights.kt / MineshaftCorpseScreen.kt
│       ├── party/
│       │   ├── AutoInviteFeature.kt        # !invite PM auto party invite
│       │   └── AutoInviteConfigScreen.kt   # Settings sub-page for that feature
│       └── highlight/                      # Entity glow highlights (name+hologram fusion, fake-team colours)
│           └── EntityHighlights.kt / EntityHighlightsScreen.kt
└── resources/
    └── skyziyou.mixins.json    # Mixin config (version-specific fabric.mod.json lives under versions/)

versions/26.1/src/main/resources/fabric.mod.json   # 26.1 mod metadata (depends on ~26.1)
versions/26.2/src/main/resources/fabric.mod.json   # 26.2 mod metadata (depends on ~26.2)
versions/26.3/src/main/resources/fabric.mod.json   # 26.3 mod metadata (depends on ~26.3)
settings.gradle.kts / stonecutter.gradle.kts       # Stonecutter multi-version build configuration
```

## Credits

- The UI style and some feature designs were inspired by [SkyHanni](https://github.com/SkyHanniStudios/SkyHanni) (LGPL-2.1). **No SkyHanni source code is included** — those features are independent reimplementations, and the only shared material is game data (boss/mob names, chat prefixes, overhead hologram layout), which is not copyrightable.
- Licences and sources of third-party components: see [THIRD-PARTY.md](THIRD-PARTY.md).

## License

[MIT](LICENSE)

MP3 decoding for custom sounds uses [JLayer](http://www.javazoom.net/javalayer/javalayer.html) by JavaZOOM (LGPL-2.1), bundled **unmodified** via Jar-in-Jar (you may replace that library with your own copy); OGG decoding uses the JOrbis copy shipped with Minecraft.
