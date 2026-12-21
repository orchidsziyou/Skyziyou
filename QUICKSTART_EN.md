# Quick start

English | [简体中文](./QUICKSTART.md)

Five minutes to a working setup. Everything lives in the in-game settings screen (`/skyziyou`, or `/sz`); changes apply immediately and are saved when you close it with Esc or **Done**. Full feature list: [README](README_EN.md).

---

## 1. Open the settings

```
/skyziyou
/sz
```

The left sidebar lists every category: General, Profiles, Command Wheel, Custom Shortcuts, Custom Chat Rules, Chat Sounds, Command Aliases, Screen Alerts, Mineshaft Corpses, Slayer, Auto Party Invite, Entity Highlights, Inventory and Archfiend Helmet — which is also the complete feature list.

---

## 2. Command Wheel

1. Open the **Command Wheel** page: the eight boxes are up, up-right, right, down-right, down, down-left, left, up-left.
2. In each box, text starting with `/` is run as a command; anything else is sent as a chat message.
3. Click the **Wheel Keybind** button and press any key (Esc cancels). That key opens the wheel in game.
4. Optional: **Execute On Release**, dead zone, font scale, timeout.

**Profiles** keep separate wheel layouts and shortcut sets per activity; every other setting is global.

---

## 3. Custom shortcuts

1. Open **Custom Shortcuts** and click **Add**.
2. Click the key box and press a key (mouse buttons work too).
3. Enter what to run (`/` for a command).
4. Each entry can be disabled on its own; a bind that collides with the wheel key is flagged.

---

## 4. Custom chat rules ★

One sentence: **when chat contains X, do Y automatically**.

### Three core parts per rule

| Part | Field | Meaning |
|---|---|---|
| What to match | **Match** | Matches **only the message body** — not the `Party >` prefix and not the sender's name. Plain "contains" by default. |
| Where | **Channel** | ANY / PC (party) / GC (guild) / AC (all) / PM (private) / SYS (system). Default ANY. |
| What to do | **Action** | Starting with `/` runs a command; otherwise it is sent as a chat message. |

### Other controls

- **Aa** — ignore case (on by default).
- **`.*` / Ab** — `.*` is regex mode (`$1`…`$9` refer to capture groups); Ab is plain contains.
- **Delay (0s–10s)** — run the action that many seconds after a match; turning the rule/master switch off, disconnecting or leaving Hypixel cancels pending actions.
- The channel and delete buttons sit at the end of the row.

### Placeholders

| Placeholder | Value | Where |
|---|---|---|
| `[player]` | the player who triggered the rule | Action (Pattern also accepts it, but `[me]` is the usual choice) |
| `[me]` | your own name | Pattern and Action |
| `$1`…`$9` | regex capture groups | Action, regex mode only |

### Examples

| Goal | Match | Channel | Mode | Action |
|---|---|---|---|---|
| Invite whoever says `!invite` in party chat | `!invite` | PC | contains | `/p [player]` |
| Reply when guild chat says `dungeon` | `dungeon` | GC | contains | `inv me` |
| React to being pinged anywhere | `@[me]` | ANY | contains | `/pc here` |
| Turn `!boop <name>` in a PM into `/boop <name>` | `^!boop (\w+)$` | PM | regex | `/boop $1` |
| Guild `@YourName p` → invite them (seeded on first run) | `@[me] p` | GC | regex | `/p [player]` |

> Regex mode still searches anywhere in the line — add `^` / `$` yourself if you want a full-line match.
> `[me]` is escaped automatically in regex mode, so `@[me] p` works safely there too.

### Two settings worth knowing

- **Match own messages** (off by default) — your own messages are ignored so a rule cannot trigger itself. Turn it on for solo testing.
- **Hotkey toggle** — bind a key at the bottom of the page to flip the whole Chat Rules feature in game without touching individual rules.

### Pacing (important)

- Each rule has a **3-second cooldown** after it fires.
- All actions share a **1 message/second** global limiter and queue up.
- So when testing several lines in a row, only the first goes out immediately — that is expected.

---

## 5. Chat sounds

Same shape as chat rules (Match / channel / Aa / `.*` regex), but the action is **playing a sound**:

1. Click the sound button to pick a built-in sound, or **+ Add custom sound** to import a local `.ogg` / `.mp3` (≤ 10 MB, ≤ 60 s).
2. **×1–×5** repeats the sound (~0.25 s apart).
3. Each rule has a **2-second cooldown**.
4. The fixed first row is the **death sound**: it fires on the vanilla death screen or SkyBlock's `☠ You …` message. Off by default.

---

## 6. Screen alerts

Same "match chat → do something" idea, but the result is a **large banner** on screen:

1. First box: text to detect (case-insensitive contains). Second box: what to show. Row end: channel.
2. The banner text supports § colour codes and `[player]` / `[me]`.
3. Position, size, colour and the background bar are on the **Adjust** page (top right). The background bar is off by default.
4. Identical texts refresh instead of stacking; up to 5 banners, 4 seconds each.

> Archfiend value alerts reuse the Screen Alerts X/Y anchor, font scale and background toggle.

---

## 7. Command aliases

Rewrite a command **you type** into something else:

- First box: what you type, with or without `/` (e.g. `/pl`).
- Second box: what actually runs (`/p leave`).
- **Exact match, case-insensitive, no extra arguments**: `/pl 123` does not match `/pl`.

---

## 8. Archfiend Helmet

Tracks the High Class Archfiend Helmet's Double or Nothing outcomes:

1. Open **Archfiend Helmet**; the top row has the tracker and value-alert switches.
2. Wear the helmet while fighting; chat lines `JACKPOT! You just DOUBLED a …` / `WOMP WOMP! You just DELETED a …` are recorded automatically (doubled stores the pre-double quantity shown in the message).
3. The scope button defaults to **Scope: Session** (cleared every game launch); switch it to **Scope: Total** if needed. **Show: Total / Times** switches between quantities and counts.
4. Click **Analyze** for the comparison view:
   - Profit algorithm: **Profit: Actual** (default, `(doubled qty×2 - deleted qty)×median price`) / **Profit: vs Avg** (`(doubled qty - deleted qty)×median price`)
   - Sort button cycles **Sort: Active / Profit / Loss**
   - The bottom total covers the whole table, not just the visible page
   - **Price cache** slider (1–30 days, default 7) and the always-available **Refresh prices** button
5. **Value alerts**: when the drop value (message quantity × median price) exceeds the threshold, a banner appears. The threshold slider spans 500k–10M in 250k steps (default **1M**). Doubled is gold, deleted is red, position/size follow Screen Alerts, and multiple alerts play one after another.
6. **Reset stats** needs two clicks: it changes to "Confirm?", and a second click within 3 seconds clears all Total and Session data.

---

## 9. Slayer (boss health and pointer)

1. Open the **Slayer** page:
   - **Enabled** toggles the boss health text (on by default); the colour swatch cycles colours.
   - **− / +** changes text size 50%–300% (default 100%; 100% makes one line ~0.9 blocks tall).
   - **Target Pointer** (on by default) with its colour swatch; **Line to Boss** draws a line from the crosshair to the boss, and **Off-screen Marker** pins a diamond at the screen edge when the boss leaves the view.
   - **Blaze Shield Attunement** adds the Hellion Shield attunement and stacks under the health in Blaze Slayer and paints the readout in that colour; during the Enderman Slayer hit-shield phase the remaining `Hits` count is shown too.
2. **Adjust Appearance** opens a page with three sliders for size, distance below the boss (-1 to +3 blocks, default 0.2) and colour, plus a live zombie preview; Reset and Back sit at the bottom.
3. Only **your own** Slayer boss gets health text and a pointer.

---

## 10. Inventory (Loadout auto-close)

1. Open **Inventory** and turn on **Close Loadouts after equipping** (off by default).
2. The **Close delay** slider sets a fixed delay of 100–1000 ms (default 250 ms).
3. For a random delay, enable **Random close delay** and use the dual-handle slider for a range of 1–20 ticks (default 2–4 ticks).
4. The trigger is the server's `You equipped …` message while the menu title contains `Loadouts`; a click that changes nothing does not close it.
5. The page carries a risk warning: this cannot be verified as fully legit — use at your own risk.

---

## 11. Everything else in one line

| Feature | How to use it |
|---|---|
| **Mineshaft Corpses** | Reads the Frozen Corpses tab widget on shaft entry and posts the counts to party chat once. Toggle the detailed/compact format and the corpse highlight range (8–48 blocks) on the page. |
| **Entity Highlights** | Enter a mob name and pick a colour; matching mobs and NPCs glow, including those whose name only exists as overhead hologram text. The Debug button lists nearby matches and corpse state. |
| **Auto Party Invite** | Someone PMs you exactly `!invite` → runs `/p <player>`, with a 60-second per-player cooldown. |
| **Chat Rules hotkey** | Bind it at the bottom of the Chat Rules page to flip the whole feature in game. |
| **Profiles** | Switch only the wheel slots and custom shortcuts; every other setting is global. |

---

## 12. Troubleshooting

**A rule never fires?**
1. Check the master switch at the top of the page.
2. Try channel **ANY** to rule that out.
3. Make sure the pattern contains only the message body — no `Party >`, no sender name, no colour codes.
4. An invalid regex disables that rule and warns you once.
5. Your own messages are ignored unless **Match own messages** is on.
6. **Hypixel Only** is enabled but you are testing on another server.

**Only the first line went out?** 3 s per-rule cooldown plus the global 1/s limiter.

**A delayed rule never ran?** Disconnecting, disabling the rule or turning the feature off cancels pending delayed actions.

**No sound?** Check the game's **Master** volume (chat sounds use that channel), and remember the 2-second per-rule cooldown.

**Archfiend shows no profit or `—`?** Make sure you are wearing the High Class Archfiend Helmet, the tracker is enabled, and prices have finished loading on the Analyze page; click **Refresh prices** or check your network. Unpriced rows show `—` and the bottom line notes that some items have no price.

**No Archfiend value alert?** Check the top "Value alert" switch, whether the threshold is above the drop value (currently the quantity shown in the message × median price, pre-double for doubled drops), and whether the item has price data.

**No Slayer health text?** Confirm **Enabled** is on, the boss is your own summoned Slayer boss within 48 blocks, and for Blaze attunement that the boss hologram contains the matching `♨` line.
