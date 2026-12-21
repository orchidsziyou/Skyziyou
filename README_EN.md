# Skyziyou

English | [简体中文](./README.md)

> **New here? Read the [Quick start guide](QUICKSTART_EN.md)** — worked examples for the wheel, shortcuts, chat rules, sounds, alerts and aliases.

> This mod was generated with AI assistance; please do not use it if that bothers you.

A multi-feature Minecraft Fabric client mod (mainly for Hypixel SkyBlock): hold a customizable key to open an 8-direction radial wheel, flick the mouse and left click (or release the key) to run a preset command or send a chat message. It also ships custom key shortcuts, command aliases, channel-aware chat rules, chat sounds, on-screen alerts, entity highlights, mineshaft corpse reports and highlights, Slayer boss health and target pointer, Loadout auto-close, High Class Archfiend Helmet drop tracking with value alerts, and automatic party invites. Both **Minecraft 26.2 and 26.3** are supported — a single source tree builds a separate jar for each version.

## Screenshots

**In-game wheel:**

![In-game wheel](UI.png)

**Settings — Entity Highlights:**

![Entity Highlights settings page](settingpage.png)

**Settings — Custom Chat Rules:**

![Custom Chat Rules settings page](settingpage2.png)

## Features

- **8-direction wheel (Command Wheel)**: Up, Up Right, Right, Down Right, Down, Down Left, Left, Up Left — each slot is independently configurable
  - Entries starting with `/` run as **commands**; anything else is sent as a **chat message**
  - Left click to run, or enable "Execute On Release" to run when the trigger key is released
  - The **camera is locked** and **vanilla mouse clicks are swallowed** while the wheel is open; right click cancels, a timeout closes it automatically
- **Built-in category settings menu**: type `/skyziyou` or `/sz`; dark theme with a left category sidebar, green ✓ / red ✕ toggles, one sub-page per feature, changes apply instantly and are saved on Esc/Done; the bottom button switches the UI language between **English / 中文**
- **General tab**: running mod version, GitHub links, and a read-only **manual update check** (queries the latest release, never auto-downloads)
- **Profiles**: switch the **8 wheel slots** and **custom shortcuts** per situation — copy, create blank, rename, delete (at least one remains); every other setting is global. Switching closes an open wheel and held shortcuts must be pressed again
- **Custom key shortcuts**: bind any key or mouse button to a command or chat message; per-row on/off; key conflicts show a red warning
- **Command Aliases**: rewrite a typed `/` command into another command or chat message; exact match only (case-insensitive) with a master switch, per-row toggle and optional log; brand-new installs start with `/pl` -> `/p leave`
- **Screen Alerts**: show a large centred banner near the top of the screen for 4 seconds when watched chat text appears
  - Each row: watch text (case-insensitive contains) -> banner text (supports § colour codes, `[player]`, `[me]`; blank shows the trigger text) -> channel (ANY/PC/GC/AC/PM/SYS)
  - The **Adjust** button (top right) opens a position/appearance sub-page: X / Y position (percent of the screen), font size (1.0–5.0x, step 0.25), text colour (12 presets) and a background-bar toggle (**off by default**), with a live preview and **Reset** (50% / 16% / 2.5x / amber / no background)
  - Identical banners refresh their timer instead of stacking; different banners stack up to 5
- **Entity Highlights**: every living entity whose display name contains the configured text (case-insensitive) gets the vanilla glowing outline, **visible through walls**
  - Each row: on/off -> name -> colour (click to cycle 15 vanilla colours) -> delete; the topmost matching row wins
  - Matches both the entity's own name and hologram text above it; the mob body glows; armour stands and your own player are skipped
  - Spawn-time matching plus a full reconcile every 2 seconds; a Debug overlay on the page lists nearby matches and corpse status
- **Custom Chat Rules**: match incoming chat message bodies by channel and automatically reply or run a command
  - Match by contains or regex; per-rule **Aa** case toggle (case-insensitive by default) and a **delay** button (0–10 s)
  - Placeholders: `[player]` = sender name, `[me]` = your name; regex adds `$1`–`$9`
  - Channels come from server-sent section colour codes, so players cannot fake them; 3 s per-rule cooldown, global 1 message/second queue, optional Hypixel-only restriction
  - **Match own messages** (off by default), a **quick on/off hotkey**, and local logging are supported
  - Brand-new installs start with three sample guild rules: `@[me] !i` -> `/p [player]`, `@[me] boop` -> `/boop [player]` and `@[me] p` -> `/p [player]` (regex; freely editable/removable, seeded once only)
- **Chat Sounds**: matches chat content like chat rules but **plays a sound locally** (no packets, no messages)
  - 23 built-in vanilla sounds; import custom **.ogg / .mp3** files (≤ 10 MB, ≤ 60 s) stored in `config/skyziyou/sounds/`; rename/delete and instant preview supported
  - Each row: on/off -> match text -> sound picker -> ▶ preview -> repeat count (×1–×5) -> channel -> Aa -> contains/regex; 2 s per-rule cooldown
  - The fixed first row is the **On death** trigger (vanilla death screen or SkyBlock `☠ You …`), off by default
- **Mineshaft Corpse Report**: on entering a Glacial Tunnels mineshaft, reads the tab-list "Frozen Corpses" widget and sends the corpse counts to `/pc` once
  - Detailed (default): `/pc Frozen Corpses (4): 2x Lapis, 1x Umber, 1x Vanguard`; brief: `/pc Corpses (4): 2l 1u 1vg`
  - **Corpse highlighting**: identifies the four corpse types by head item id and adds a through-wall glow outline within an adjustable range (default 24 blocks, 8–48) with 6-block hysteresis
  - Data comes straight from tab text, no entity scan and no view-distance dependence; exactly once per mineshaft
- **Slayer Boss Health (Slayer)**: draws your own Slayer boss's health as large text under its feet
  - Parses health from the boss hologram (`28.4M/40M❤`); only shows a boss whose owner hologram names you, within 48 blocks
  - **Appearance**: size 50%–300% (default 100%; 100% makes one line ~0.9 blocks tall), position (below the boss's feet, -1 to +3 blocks, default 0.2), colour (14 presets); the **Adjust Appearance** sub-page has three sliders, a live zombie preview and Reset
  - **Target Pointer**: a line from the crosshair to the boss; when the boss is off-screen or behind you, a diamond marker sits on the screen edge; line and marker can be toggled separately, colour adjustable
  - **Blaze Shield Attunement**: in Blaze Slayer, shows the Hellion Shield attunement and stack count under the health (`ASHEN` / `AURIC` / `SPIRIT` / `CRYSTAL`), and paints the whole readout in that attunement's colour
  - **Enderman Slayer hit shield**: when the health line is replaced by `… 94 Hits`, the remaining hit count is shown in the same place
  - Also finds the Wolf Slayer T5 true body during possession
- **Inventory — Loadout auto-close**: closes SkyBlock's Loadouts menu right after a loadout is equipped
  - Triggered by the server's `You equipped …` confirmation while the current menu title contains `Loadouts`, so a click that changes nothing keeps the menu open
  - Fixed delay 100–1000 ms (step 50 ms, default 250 ms), or **random close delay** picking 1–20 ticks per close within a range (default 2–4 ticks)
  - **Off by default**, with a risk warning on the page (cannot be verified as fully legit; use at your own risk)
- **Archfiend Helmet**: tracks the High Class Archfiend Helmet's "Double or Nothing" outcomes
  - **Detection**: only while the local player wears the High Class Archfiend Helmet (item `custom_data` id `HIGH_CLASS_ARCHFIEND_HELMET`, falling back to display name) and a system line starting with `JACKPOT! You just DOUBLED a …` or `WOMP WOMP! You just DELETED a …` arrives; player-typed chat carries channel/sender prefixes and never matches
  - **Quantity**: doubled records the **pre-double amount** shown in the message (e.g. `x3` records 3); deleted records the deleted amount; no `xN` means 1
  - **Two tables and two scopes**: separate deleted/doubled tables; the scope button switches **Session** and **Total** (default Session); Session is cleared every game launch, Total is saved in the config
  - **Total quantity / times toggle**: both are recorded at once; the button switches "Show: Total / Show: Times"
  - **Analyze**: per item, doubled/deleted/net side by side with estimated profit from the current scope's quantities and SkyCofl median prices
    - **Profit algorithms**: `Profit: Actual` (default) uses `(doubled qty × 2 - deleted qty) × median price`; `Profit: vs Avg` uses `(doubled qty - deleted qty) × median price`; the bottom total covers the **whole table** and notes when some items have no price
    - **Sorting**: the button cycles `Sort: Active` (activity) -> `Sort: Profit` (highest profit first) -> `Sort: Loss` (biggest loss first; unpriced rows last)
  - **Prices and cache**: item table and median prices come from the free SkyCofl API, cached on disk with an adjustable TTL (1–30 days, default 7); the "Refresh prices" button is always available and clears the cache before re-querying every tracked item; offline/API errors leave statistics working
  - **Value alerts**: on each doubled/deleted drop, price is queried and the value is `quantity shown in the message × median price` (pre-double quantity for doubled, not ×2); only values **above the threshold** show on screen; the threshold slider spans **500k–10M** (step 250k, default **1M**)
    - Doubled is gold, deleted is red; position, font scale and background toggle reuse the Screen Alerts settings
    - Multiple alerts display one by one in order (3 s each, queue up to 8); events without a price are ignored
    - The top "Value alert" switch is on by default; turning it off clears pending alerts and the current banner immediately
  - **Reset stats**: two-step confirmation — the first click changes the button to "Confirm?", a second click within 3 seconds clears all Total and Session data; timeout or a rebuilt screen cancels the confirmation
- **Auto Party Invite**: when a Hypixel private message body is exactly `!invite`, runs `/p <player>` (60 s per-player cooldown, 1 message/second queue)

## Requirements

| Component | Version |
|---|---|
| Minecraft | **26.2 or 26.3** (download the jar matching your game version) |
| Fabric Loader | >= 0.19.0 |
| Fabric API | latest build matching your game version |
| Fabric Language Kotlin | >= 1.13.0 |
| Java | >= 25 |

Client-side only; servers do not need to install anything.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/)
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) and [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) into your `mods` folder
3. Download the mod jar matching **your Minecraft version** from the [Releases](../../releases) page (the filename contains `mc26.2` or `mc26.3`) into your `mods` folder
4. Start the game

## Usage

1. Type `/skyziyou` (or `/sz`) in game to open the settings menu and switch categories from the left sidebar
2. Open **Command Wheel**, click **Wheel Keybind**, then press any key or mouse button to bind the trigger
3. Fill in the 8 boxes for each direction (leave a slot empty to disable it)
4. Hold the trigger key -> flick the mouse -> left click (or release the key) to run; right click or wait for the timeout closes without running
5. Direct shortcuts: open **Custom Shortcuts**, add a row, bind a key and enter the command
6. Command aliases: open **Command Aliases**; each row is **command you type -> what actually runs**
7. Screen alerts: open **Screen Alerts**; each row is **chat text to watch -> banner text -> channel**; **Adjust** (top right) sets position, size, colour and the background bar
8. Chat rules: open **Custom Chat Rules**; each row is **match text -> action (`/` = command) -> channel -> Aa -> contains/regex**, plus an optional 0–10 s delay
9. Chat sounds: open **Chat Sounds**; each row is **match text -> sound -> repeat count -> channel -> Aa -> contains/regex**; custom `.ogg` / `.mp3` files can be imported
10. Mineshaft reports and highlighting: open **Mineshaft Corpses** to change the switches, format and highlight range
11. Slayer health and pointer: open **Slayer** for the health display, colour, size, target pointer and Blaze attunement switches; **Adjust Appearance** fine-tunes size, position and colour
12. `!invite` auto-invite: open **Auto Party Invite** to adjust
13. Entity highlights: open **Entity Highlights**; each row is **entity name -> outline colour**; the Debug button shows nearby matches and corpse state
14. Loadout auto-close: open **Inventory** to enable it and set a fixed or random delay (off by default)
15. Archfiend Helmet: open **Archfiend Helmet** to toggle tracking and value alerts, switch Session/Total and Total/Times, enter **Analyze** for comparison/profit/sorting, adjust the price cache lifetime and alert threshold
16. All settings live in `.minecraft/config/skyziyou.json`; edit it manually or delete it to reset (a legacy `commandwheel.json` is migrated automatically on first launch). The price cache is stored at `.minecraft/config/skyziyou/archfiend_prices.json`

## Configuration guide and examples

Common row-list conventions on every sub-page: the leading ✓/✕ toggles that row, the red X at the end deletes it, the bottom button adds a new row, scroll when the list overflows, changes apply instantly and are saved on Esc/Done.

### Custom Chat Rules

Three master switches at the top: **Enabled**, **Log** (prints a local `[ChatRules] ...` line on a fire), and **Hypixel Only** (recommended to leave on).

| Control | Meaning |
|---|---|
| ✓/✕ | Enable/disable this single rule |
| Match (first box) | Chat text to match |
| Action (second box) | What runs on a match: a leading `/` runs it as a command, otherwise it is sent as chat |
| Delay button (0s–10s) | Click to cycle 0→1→…→10 seconds; on a match the action waits that many seconds before running (0s = immediate). While pending, a one-shot banner shows the pending action (controlled by the Screen Alerts master switch, fades after 4 s). A pending action is auto-cancelled if the rule/master switch is turned off, the row is deleted, you disconnect, or you leave Hypixel during the countdown |
| Channel button (ANY/PC/GC/AC/PM/SYS) | Fire only on the chosen channel: ANY=all, PC=party, GC=guild, AC=all/public chat, PM=private message, SYS=system message |
| Aa | Green = ignore case, red = match case |
| `.*`/Ab | Green `.*` = regex mode, grey Ab = plain "contains text" mode |
| X | Delete this row |

Matching runs against the **message body only** (the `Party > name:` prefix and colour codes are stripped first). Channels are recognized by the server-sent section colour codes, so typing "Party >" into all chat cannot fake a party line.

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
| GC | regex | `@[me] p` | `/p [player]` | Someone types `@YourName p` in guild → auto-invite them (seeded on first run) |
| PM | regex | `^!pay (\d+)$` | `/pay [player] $1` | A whisper `!pay 1000` → runs `/pay Sender 1000` (be careful with auto-payment rules) |
| ANY | contains | `[me] afk?` | `/pc back soon` | Anyone asks in any channel whether you are afk → reply once in party chat |

Safety: your own messages and their echoes never trigger rules; every rule has a **3s cooldown**; all actions go through a global queue at **one message per second** (32 queued messages max, cleared on disconnect); a malformed regex is reported once in chat and auto-disabled instead of crashing the game.

### Chat Sounds

Two switches at the top: **Enabled** and **Log** (on by default). Firing a rule only plays a sound locally — **nothing is ever sent to the server**, so there is no Hypixel-only restriction.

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

**Custom sounds**: click **＋ Add custom sound…** at the bottom of the picker, pick an **.ogg (Ogg Vorbis) or .mp3** file (≤ 10 MB, ≤ 60 s), name it and import. The original file is copied to `.minecraft/config/skyziyou/sounds/`. If a custom sound is deleted, rules referencing it show "(deleted custom sound)".

### Command Aliases

Each row: ✓/✕ → the command you type (leading `/` optional) → what actually runs → X. Matching is **exact across the whole command** (case-insensitive); an alias with extra arguments does not match and the original command is sent unchanged. Only inputs starting with `/` are rewritten.

| You type | Actually runs | Notes |
|---|---|---|
| `/pl` | `/p leave` | Instantly leave the party (seeded on first run) |
| `/dt` | `/warp dungeon_hub` | Shortcut to the Dungeon Hub warp |
| `/hi` | `hello everyone` | A target without `/` is sent as a chat message |

### Screen Alerts

Each row: ✓/✕ → trigger text (case-insensitive contains) → banner text (blank = show the matched text) → channel (ANY/PC/GC/AC/PM/SYS) → X. Banner text supports § colour codes and the `[player]` / `[me]` placeholders.

| Channel | Trigger | Banner text | What it does |
|---|---|---|---|
| PC | `warp` | `§a[player] §fstarted a warp` | Green notice naming whoever called warp in party |
| SYS | `You found` | `§6§lLoot drop!` | Big gold banner whenever a "You found …" loot line appears |
| PM | `!invite` | `§c[player] requests an invite` | Red notice for incoming invite-request whispers |

Banners stay for 4 seconds; repeated identical text refreshes the timer instead of stacking, and different banners stack up to 5. **Adjust** (top right) opens a position/appearance page with X / Y position (0–100%), font size (1.0–5.0x), text colour (12 presets) and a background-bar toggle (off by default), a screen-proportional live preview, and Reset (50% / 16% / 2.5x / amber / no background).

### Slayer (Slayer Boss Health and pointer)

Only applies to **your own Slayer boss** (judged from the `PlayerName's SLAYER BOSS` hologram), parsing current/max health from the boss hologram and drawing it in large text under its feet.

| Control | Meaning |
|---|---|
| Enabled | Health display master switch (on by default); the colour swatch cycles 14 presets (default red) |
| − / + | Text size 50%–300%, step 25% (default 100%; 100% makes one line ~0.9 blocks tall) |
| Target Pointer | Pointer master switch (on by default); colour swatch sets the pointer colour; points at the boss whose health is drawn |
| Line to Boss | Draws a line from the crosshair to the boss on screen (on by default) |
| Off-screen Marker | Shows a diamond marker at the screen edge when the boss is off-screen or behind you (on by default) |
| Blaze Shield Attunement | Blaze Slayer: shows the Hellion Shield attunement and stacks under the health (ASHEN / AURIC / SPIRIT / CRYSTAL) and paints the whole readout in that colour (on by default) |
| Adjust Appearance | Opens the appearance page: size, position (below the boss's feet, -1 to +3 blocks, default 0.2, 0.1 steps) and colour (14 presets) sliders plus a live zombie preview, with Reset and Back buttons |

During the Enderman Slayer Hit Shield phase, the boss name line becomes `… 94 Hits`; the remaining hit count is shown in the health area (as a second line if health is also present).

### Mineshaft Corpse Report

On entering a mineshaft, reads the tab-list "Frozen Corpses" widget and sends one `/pc` report (detailed or brief format selectable on the page). The **Highlight Corpses** toggle and distance slider (8–48 blocks, default 24) control the corpse glow outlines. Purely client-side; no entity scanning and no packets besides the report.

### Inventory (Loadout auto-close)

| Control | Meaning |
|---|---|
| Close Loadouts after equipping | Master switch, **off by default** |
| Close delay: X ms | Fixed delay 100–1000 ms, step 50 ms (default 250 ms); dimmed while random mode is on |
| Random close delay | Use a random tick delay instead of the fixed slider |
| Random delay: A - B ticks | Dual-handle range 1–20 ticks (default 2–4 ticks; 1 tick = 50 ms) |

The trigger is the server's `You equipped …` message while the current screen title contains `Loadouts`; a click that changes nothing keeps the menu open. The menu is closed only if it is still the same screen when the delay expires.

### Archfiend Helmet

Tracks `JACKPOT! You just DOUBLED a <item> xN!` and `WOMP WOMP! You just DELETED a <item> xN!` system messages while wearing the High Class Archfiend Helmet:

- Only system lines starting with those exact prefixes are accepted, and only while the local player's head slot holds the helmet; player-typed chat is excluded
- Doubled records the **pre-double amount** from the message; absent `xN` counts as 1
- Two main tables list deleted and doubled items separately; the buttons switch **Show: Total / Show: Times** and **Scope: Session / Total** (default Session; Session is cleared on every launch, Total is persisted)
- **Reset stats** requires two clicks: the first changes it to "Confirm?", a second click within 3 seconds clears all Total and Session data

**Analyze page**

| Control | Meaning |
|---|---|
| Profit: Actual / Profit: vs Avg | Switches the profit algorithm (see formulas below) |
| Price cache: X days | 1–30 days (default 7), controlling the item table and price cache lifetime |
| Refresh prices | Available in every view; clears the local cache and re-queries all tracked items |
| Sort: Active / Profit / Loss | Active = default activity order; Profit = highest item profit first; Loss = biggest loss first; unpriced rows always last |
| Alert above: X | Value-alert threshold, 500k–10M in 250k steps, default 1M |

Columns: Item, Doubled, Deleted, Net, Profit. Profit always uses the quantity tables of the selected scope, even when the table shows times:

- **Profit: Actual** (default): `(doubled qty × 2 - deleted qty) × median price`
- **Profit: vs Avg**: `(doubled qty - deleted qty) × median price`

The bottom total covers **every item in the table** (not only the visible page) and notes when some items have no price; unpriced rows show `—`. Prices come from SkyCofl's free API (item table + median price) and are cached locally; being offline or API failures never break statistics.

**Value alerts**: on each doubled/deleted drop, price is queried and the value is the quantity shown in the message × median price (pre-double quantity for doubled, not ×2); values **above the threshold** show on screen:

- Doubled is gold, deleted is red; position, font scale and background toggle reuse the Screen Alerts settings
- Multiple alerts display one after another (3 s each, queue up to 8); events without a price are ignored
- The top "Value alert" switch is on by default and clearing it also clears pending alerts and the current banner

### Profiles

A profile bundles exactly two things: the **8 wheel slots** and the **custom shortcuts**. Everything else is global.

| Action | Where | Notes |
|---|---|---|
| Switch | profile name button (left, 180px) | The current profile is marked with a green ●; clicking another one switches and saves |
| Duplicate | `Copy` in the row | Creates a new profile from that one (slots + shortcuts) and activates it |
| Delete | `X` in the row | At least one profile must remain; deleting the active one falls back to the first |
| Rename | bottom box + `Rename` | The box starts with the current name; insertion order is preserved |
| Create | `+ Copy current` / `+ New blank` | The first copies the active profile, the second creates 8 empty slots with no shortcuts |

In `config/skyziyou.json` the fields are `activeProfile` and `profiles` (each with `wheelSlots` and `shortcuts`); a legacy top-level `slots` / `shortcuts` pair is migrated into the `Default` profile on first load.

### Custom Shortcuts

Each row: ✓/✕ → keybind button (click, then press any key or mouse button) → the command or message to run → X. It runs the instant the key is pressed. Binding two shortcuts to the same key shows a red ⚠ conflict warning above the list.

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

This repository uses [Stonecutter](https://github.com/kikugie-studio/stonecutter) to manage multiple versions: one source tree produces separate jars for 26.2 and 26.3.

**JDK requirements**: any JDK 17 or newer is enough to run Gradle; the **JDK 25** needed for compilation and running the game is located automatically via the Gradle toolchain, and is provisioned through foojay if no local installation is found.

```powershell
git clone https://github.com/orchidsziyou/Skyziyou.git
cd Skyziyou

# Windows (PowerShell) — note there must be no spaces around the colons in task names
.\gradlew.bat :26.2:build :26.3:build              # build both supported versions
.\gradlew.bat :26.3:build                         # build only 26.3

# Linux / macOS
./gradlew :26.2:build :26.3:build
```

Build output (use the jar without the `-sources` suffix):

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
│   ├── SkyWidgets.kt           # Dark-theme widgets: SkyButton / SkyToggle / SkySlider / SkyRangeSlider
│   ├── GeneralScreen.kt        # General tab: version / GitHub links / update check entry
│   ├── UpdateChecker.kt        # Read-only GitHub latest-release query (background, no auto-download)
│   ├── WheelState.kt           # Core wheel state machine: open/select/close/execute
│   ├── Keys.kt                 # Key codes + polling (LWJGL is gone in 26.3)
│   ├── WheelRenderer.kt        # HUD rendering: scanline disc + text labels
│   ├── SkyziyouConfig.kt       # JSON config I/O (atomic writes, legacy config migration)
│   ├── WheelConfigScreen.kt    # Command Wheel settings sub-page
│   ├── Shortcuts.kt / ShortcutsScreen.kt       # Custom key shortcuts
│   ├── ProfilesScreen.kt                       # Profiles sub-page
│   └── features/
│       ├── ActionQueue.kt      # Global command/chat throttle queue (1 per second, cleared on disconnect)
│       ├── chat/               # Unified chat channel classifier + custom chat rules
│       │   ├── ChatChannel.kt / ChatClassifier.kt
│       │   └── ChatRulesFeature.kt / ChatRulesScreen.kt / ChatRulesToggle.kt
│       ├── sound/              # Chat-triggered sound playback (built-in + custom .ogg/.mp3)
│       │   ├── SoundLibrary.kt / ChatSounds.kt / CustomSoundPlayer.kt
│       │   └── AudioDecoders.kt / CustomSoundStore.kt / ChatSoundsScreen.kt
│       ├── command/            # Custom command aliases (typed-command rewrite)
│       │   └── CommandAliases.kt / CommandAliasesScreen.kt
│       ├── alert/              # Chat-keyword banners and position/appearance editor
│       │   └── ScreenAlerts.kt / ScreenAlertsScreen.kt / ScreenAlertAdjustScreen.kt
│       ├── mineshaft/          # Reads tab corpse widget on shaft entry, reports via /pc
│       │   └── MineshaftCorpseReporter.kt / CorpseHighlights.kt / MineshaftCorpseScreen.kt
│       ├── slayer/             # Slayer boss health, target pointer, Blaze attunement, appearance page
│       │   └── SlayerHealthDisplay.kt / SlayerTargetPointer.kt / SlayerHealthScreen.kt
│       │       SlayerHealthAdjustScreen.kt / SlayerColors.kt / NameTags.kt / WorldText.kt
│       ├── inventory/          # SkyBlock Loadouts menu auto-close
│       │   └── LoadoutAutoClose.kt / LoadoutScreen.kt
│       ├── archfiend/          # Archfiend Helmet tracker, price cache, profit analysis, value alerts
│       │   └── ArchfiendHelmetTracker.kt / ArchfiendPrices.kt / ArchfiendAlerts.kt
│       │       ArchfiendHelmetScreen.kt
│       ├── party/
│       │   ├── AutoInviteFeature.kt        # !invite PM auto party invite
│       │   └── AutoInviteConfigScreen.kt   # Settings sub-page for that feature
│       └── highlight/                      # Entity glow highlights (name + hologram fusion)
│           └── EntityHighlights.kt / EntityHighlightsScreen.kt
└── resources/
    └── skyziyou.mixins.json    # Mixin config (version-specific fabric.mod.json lives under versions/)

versions/26.2/src/main/resources/fabric.mod.json   # 26.2 mod metadata (depends on ~26.2)
versions/26.3/src/main/resources/fabric.mod.json   # 26.3 mod metadata (depends on ~26.3)
settings.gradle.kts / stonecutter.gradle.kts       # Stonecutter multi-version build configuration
```

## Credits

- The UI style and some feature designs were inspired by [SkyHanni](https://github.com/SkyHanniStudios/SkyHanni) (LGPL-2.1). **No SkyHanni source code is included** — those features are independent reimplementations, and the only shared material is game data (boss/mob names, chat prefixes, overhead hologram layout), which is not copyrightable.
- Item price data comes from [SkyCofl](https://sky.coflnet.com/)'s free public API (read-only queries, cached locally).
- Licences and sources of third-party components: see [THIRD-PARTY.md](THIRD-PARTY.md).

## License

[MIT](LICENSE)

MP3 decoding for custom sounds uses [JLayer](http://www.javazoom.net/javalayer/javalayer.html) by JavaZOOM (LGPL-2.1), bundled **unmodified** via Jar-in-Jar (you may replace that library with your own copy); OGG decoding uses the JOrbis copy shipped with Minecraft.
