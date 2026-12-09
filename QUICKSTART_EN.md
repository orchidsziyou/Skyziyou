# Quick start

English | [简体中文](./QUICKSTART.md)

Five minutes to a working setup. Everything lives in the in-game settings screen (`/skyziyou`, or `/sz`); changes apply immediately and are saved when you close it with Esc or **Done**. Full feature list: [README](README_EN.md).

---

## 1. Open the settings

```
/skyziyou
/sz
```

---

## 2. Radial wheel

1. Open the **Wheel** page: the eight boxes are up, up-right, right, down-right, down, down-left, left, up-left.
2. In each box, text starting with `/` is run as a command; anything else is sent as a chat message.
3. Click the trigger-key button and press any key (Esc cancels). That key opens the wheel in game.
4. Optional: **Execute On Release**, dead zone, font scale, timeout.

**Profiles** keep separate wheel layouts and shortcut sets per activity; every other setting is global.

---

## 3. Custom shortcuts

1. Open **Shortcuts** and click **Add**.
2. Click the key box and press a key (mouse buttons work too).
3. Enter what to run (`/` for a command).
4. Each entry can be disabled on its own; a bind that collides with the wheel key is flagged.

---

## 4. Custom chat rules ★

One sentence: **when chat contains X, do Y automatically**.

### Three parts per rule

| Part | Field | Meaning |
|---|---|---|
| What to match | **Pattern** | Matches **only the message body** — not the `Party >` prefix and not the sender's name. Plain "contains" by default. |
| Where | **Channel** | ANY / PC (party) / GC (guild) / AC (all) / PM (private) / SYS (system). Default ANY. |
| What to do | **Action** | Starting with `/` runs a command; otherwise it is sent as a chat message. |

### Other toggles

- **Aa** — ignore case (on by default).
- **R** — regex mode; `$1`…`$9` then refer to capture groups.
- **Delay** — fire 0–10 seconds later.
- The switch and trash icon on the right enable/delete the rule.

### Placeholders

| Placeholder | Value | Where |
|---|---|---|
| `[player]` | the player who triggered the rule | Action (and Pattern) |
| `[me]` | your own name | Pattern and Action |
| `$1`…`$9` | regex capture groups | Action, regex mode only |

### Examples

| Goal | Pattern | Channel | R | Action |
|---|---|---|---|---|
| Invite whoever says `!invite` in party chat | `!invite` | PC | off | `/p [player]` |
| Reply when guild chat says `dungeon` | `dungeon` | GC | off | `inv me` |
| React to being pinged anywhere | `@[me]` | ANY | off | `/pc here` |
| Turn `!boop <name>` in a PM into `/boop <name>` | `^!boop (\w+)$` | PM | on | `/boop $1` |

> Regex mode still searches anywhere in the line — add `^` / `$` yourself if you want a full-line match.
> `[me]` is escaped automatically in regex mode, so `@[me]` works there too.

### Two settings worth knowing

- **Match own messages** (off by default) — your own messages are ignored so a rule cannot trigger itself. Turn it on for solo testing.
- **Hotkey toggle** — bind a key at the bottom of the page to flip the whole Chat Rules feature in game without touching individual rules.

### Pacing (important)

- Each rule has a **3-second cooldown** after it fires.
- All actions share a **1 message/second** global limiter and queue up.
- So when testing several lines in a row, only the first goes out immediately — that is expected.

---

## 5. Chat sounds

Same shape as chat rules (Pattern / channel / Aa / R), but the action is **playing a sound**:

1. Click the sound button to pick a built-in sound, or **+ Add custom sound** to import a local `.ogg` / `.mp3` (≤ 10 MB, ≤ 60 s).
2. **×1–×5** repeats the sound (~0.25 s apart).
3. Each rule has a **2-second cooldown**.
4. The fixed first row is the **death sound**: it fires on the vanilla death screen or SkyBlock's `☠ You …` message. Off by default.

---

## 6. Screen alerts

Same "match chat → do something" idea, but the result is a **large banner** near the top of the screen:

1. First box: text to detect (case-insensitive contains). Second box: what to show.
2. The banner text supports § colour codes and `[player]` / `[me]`.
3. Position, size and colour are on the **Adjust** page (top right).
4. Identical texts refresh instead of stacking; up to 5 banners, 4 seconds each.

---

## 7. Command aliases

Rewrite a command **you type** into something else:

- First box: what you type, with or without `/` (e.g. `/pl`).
- Second box: what actually runs (`/p leave`).
- **Exact match, case-insensitive, no extra arguments**: `/pl 123` does not match `/pl`.

---

## 8. Everything else in one line

| Feature | How to use it |
|---|---|
| **Mineshaft Corpse Report** | Reads the Frozen Corpses tab widget on shaft entry and posts the counts to party chat once. Toggle the detailed/compact format and the corpse highlight range on the page. |
| **Entity Highlights** | Enter a mob name and pick a colour; matching mobs and NPCs glow, including those whose name only exists as overhead hologram text. |
| **Auto Party Invite** | Someone PMs you exactly `!invite` → runs `/p <player>`, with a per-player cooldown. |
| **Slayer Boss Health** | Toggle + text size; draws your own slayer boss's health as large text under its feet. Only your boss is shown. **It also finds the Wolf Slayer T5 true body**: during the possession the text follows the possessed wolf, so the wolf the numbers sit under is the one. |

---

## 9. Troubleshooting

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
