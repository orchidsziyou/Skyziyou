package com.skyziyou.features.highlight

import com.skyziyou.SkyziyouConfig
import com.skyziyou.mixin.EntityAccessor
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.npc.villager.AbstractVillager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Scoreboard
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Glows living entities whose names match user-configured entries, using only vanilla
 * mechanics (no render Mixins, works identically on 26.2/26.3):
 *
 *  - [net.minecraft.world.entity.Entity.setGlowingTag] makes the vanilla outline
 *    post-processor render the entity's silhouette, visible through walls;
 *  - the outline colour comes from the entity's scoreboard team colour
 *    (`Entity.getTeamColor()`, white when the team has none), so we create one private
 *    client-side fake team per colour ("skyziyou_hl_<COLOR>") and move matched entities
 *    into it by scoreboard name (their UUID string).
 *
 * Hypixel puts its mobs on its own (colourless) scoreboard teams, which is why a
 * highlighted holder has to be taken over client-side — otherwise the outline stays
 * white no matter which colour is picked. The displaced team is remembered and put
 * back when the glow is released.
 *
 * Matching is **spawn-driven** (SkyHanni-style) instead of scanning every entity
 * every tick: Fabric's [ClientEntityEvents.ENTITY_LOAD] enqueues a newly tracked
 * living entity once. Hypixel sends the custom name in a metadata packet that can
 * arrive a few ticks AFTER the spawn packet, so each pending entity is retried for
 * up to [RETRY_TICKS]; once matched it leaves the queue permanently. A full world
 * scan happens only once on world join and whenever the user edits the config, so
 * steady-state per-tick work is proportional to the (small) set of glowing mobs,
 * not to every entity in the world.
 *
 * Trade-off: only the 16 [ChatFormatting] colours exist and the team also tints
 * the entity's own name tag (on Hypixel mob names are usually separate armour
 * stands, so this is rarely visible).
 */
object EntityHighlights {

    /** Colours offered in the settings cycle, in button order; black is useless for an outline. */
    val COLORS: List<ChatFormatting> = listOf(
        ChatFormatting.RED,
        ChatFormatting.GOLD,
        ChatFormatting.YELLOW,
        ChatFormatting.GREEN,
        ChatFormatting.AQUA,
        ChatFormatting.BLUE,
        ChatFormatting.LIGHT_PURPLE,
        ChatFormatting.WHITE,
        ChatFormatting.DARK_RED,
        ChatFormatting.DARK_GREEN,
        ChatFormatting.DARK_AQUA,
        ChatFormatting.DARK_BLUE,
        ChatFormatting.DARK_PURPLE,
        ChatFormatting.GRAY,
        ChatFormatting.DARK_GRAY,
    )

    /** How long (client ticks) a freshly spawned entity keeps being name-matched before giving up. */
    private const val RETRY_TICKS = 40

    /** Max horizontal gap between a mob and a hologram armour stand for the name to count as its own. */
    private const val STAND_HORIZONTAL = 2.0

    /** Allowed vertical range of a name stand relative to the mob's feet (name tags sit ~2-3 blocks up). */
    private const val STAND_UP = 3.5
    private const val STAND_DOWN = 1.0

    private const val TEAM_PREFIX = "skyziyou_hl_"

    /** Entity shared-data flag bit for the glowing outline (Entity#setSharedFlag index 6). */
    private const val GLOW_FLAG = 6

    private val mc: Minecraft = Minecraft.getInstance()

    /**
     * [forced] marks a glow owned by another feature (mineshaft corpses) rather than a
     * user rule: the periodic reconcile must not evict it, and turning the name
     * highlights off must not clear it.
     */
    private class Glow(
        val colorName: String,
        val scoreName: String,
        var forced: Boolean = false,
        /** Team the holder belonged to before we took it over (Hypixel's own teams), restored on release. */
        var previousTeam: PlayerTeam? = null,
    )

    /** entityId -> currently applied colour + scoreboard name (member of our team + glowing). */
    private val glowing = HashMap<Int, Glow>()

    /** Newly tracked entityId -> ticks left in the name-retry window. */
    private val pending = HashMap<Int, Int>()

    /** colour name -> lazily created team on the current scoreboard. */
    private val teams = HashMap<String, PlayerTeam>()

    /** Level whose scoreboard [teams] belong to; a different level forces a cache reset. */
    private var teamLevel: ClientLevel? = null

    /** Scoreboard instance [teams] are registered on; it can change even while the level object stays. */
    private var teamScoreboard: Scoreboard? = null

    /** Last seen signature of the highlight config; a change forces one full world scan. */
    private var configSignature: String? = null

    /**
     * Client-tick counter for the periodic safety-net reconcile. Hologram stands or
     * their name metadata can stream in well after the mob's own spawn event (Hypixel
     * hub batches), so spawn-time retries alone can miss; a cheap full reconcile every
     * [RESCAN_TICKS] makes everything self-heal (0.5 world passes/sec, not per tick).
     */
    private var tickCounter = 0
    private const val RESCAN_TICKS = 40

    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register { onTick() }
        ClientEntityEvents.ENTITY_LOAD.register { entity, _ -> onEntityLoad(entity) }
    }

    /** Enqueues a newly tracked living entity for spawn-time matching (cheap filter only here). */
    private fun onEntityLoad(entity: net.minecraft.world.entity.Entity) {
        if (!SkyziyouConfig.entityHighlightsEnabled) return
        if (SkyziyouConfig.entityHighlights.none { it.enabled && it.name.isNotBlank() }) return
        if (entity !is LivingEntity || entity is ArmorStand) return
        if (entity === mc.player) return
        pending[entity.id] = RETRY_TICKS
    }

    private fun onTick() {
        val level = mc.level
        if (level == null) {
            detachAll(teamScoreboard)
            glowing.clear()
            pending.clear()
            teams.clear()
            teamLevel = null
            teamScoreboard = null
            configSignature = null
            tickCounter = 0
            return
        }
        // Both the level and the scoreboard object can be replaced (world change,
        // relog, lobby switch on BungeeCord); vanilla sometimes keeps the SAME
        // scoreboard across a respawn, in which case our teams survive but their old
        // members (UUIDs from the previous world) must be detached before the rescan.
        val board = level.scoreboard
        if (level !== teamLevel || board !== teamScoreboard) {
            detachAll(teamScoreboard)
            glowing.clear()
            teams.clear()
            teamLevel = level
            teamScoreboard = board
            // world join: entities already present must get one full scan;
            // entities arriving afterwards are handled through ENTITY_LOAD
            configSignature = null
            pending.clear()
            fullScan(level)
            return
        }

        val enabled = SkyziyouConfig.entityHighlightsEnabled &&
            SkyziyouConfig.entityHighlights.any { it.enabled && it.name.isNotBlank() }

        if (!enabled) {
            pending.clear()
            // user-rule glows go away, but forced (mineshaft corpse) glows stay
            clearAll(level, includeForced = false)
            maintainGlows(level)
            return
        }

        // editing/enabling/disabling/removing entries must affect mobs already spawned:
        // detect it cheaply and do one full reconcile scan; otherwise the periodic
        // safety-net reconcile catches late-arriving hologram names by itself
        val signature = signature()
        val configChanged = signature != configSignature
        if (configChanged) configSignature = signature

        tickCounter++
        if (configChanged || tickCounter >= RESCAN_TICKS) {
            tickCounter = 0
            fullScan(level)
        }

        processPending(level)
        maintainGlows(level)
    }

    /** Tries each queued spawn-time entity against the entries; drops it after the retry window. */
    private fun processPending(level: ClientLevel) {
        if (pending.isEmpty()) return
        val entries = SkyziyouConfig.entityHighlights
        // hologram stands can load before/after the mob; rebuild the (tiny) candidate list once per tick
        val nameStands = collectNameStands(level, entries)
        val iterator = pending.iterator()
        while (iterator.hasNext()) {
            val (entityId, ticksLeft) = iterator.next()
            val entity = level.getEntity(entityId)
            if (entity == null) {
                // despawned before its name ever mattered
                iterator.remove()
                continue
            }
            val colorName = matchColor(entity, entries, nameStands)
            if (colorName != null && entity is LivingEntity) {
                // pending only ever contains living entities (filtered on load); cast is safe
                applyGlow(level, entity, colorName)
                iterator.remove()
            } else if (ticksLeft <= 1) {
                iterator.remove()
            } else {
                pending[entityId] = ticksLeft - 1
            }
        }
    }

    /**
     * Cheap upkeep of the already-highlighted set only: re-assert the glow flag
     * (a server metadata packet can reset the shared flags byte) and evict entries
     * whose entity has despawned, cleaning their team membership.
     */
    private fun maintainGlows(level: ClientLevel) {
        if (glowing.isEmpty()) return
        val iterator = glowing.iterator()
        while (iterator.hasNext()) {
            val (entityId, glow) = iterator.next()
            val entity = level.getEntity(entityId)
            if (entity == null) {
                removeFromTeam(level, glow)
                iterator.remove()
                continue
            }
            // numeric entity ids get recycled after despawn; if a different entity now
            // holds this id, drop the stale membership instead of glowing the newcomer
            // until the next rescan (its own UUID will be matched independently)
            if (entity.scoreboardName != glow.scoreName) {
                removeFromTeam(level, glow)
                iterator.remove()
                continue
            }
            // a server team packet can put the holder back into its own team, which would
            // silently turn our coloured outline white again — take the membership back
            val team = teams[glow.colorName]
            if (team != null) {
                val current = level.scoreboard.getPlayersTeam(glow.scoreName)
                if (current !== team) {
                    if (current != null) runCatching { level.scoreboard.removePlayerFromTeam(glow.scoreName, current) }
                    if (glow.previousTeam == null) glow.previousTeam = current
                    runCatching { level.scoreboard.addPlayerToTeam(glow.scoreName, team) }
                }
            }
            entity.setGlowFlag(true)
        }
    }

    /** One-shot reconcile over all living entities; used on world join and config edits only. */
    private fun fullScan(level: ClientLevel) {
        val entries = SkyziyouConfig.entityHighlights
        // Hypixel NPC names live on invisible hologram armour stands, not on the mob itself
        val nameStands = collectNameStands(level, entries)
        val wanted = HashMap<Int, String>()
        for (entity in level.entitiesForRendering()) {
            if (entity !is LivingEntity || entity is ArmorStand) continue
            if (entity === mc.player) continue
            val colorName = matchColor(entity, entries, nameStands) ?: continue
            wanted[entity.id] = colorName
        }

        for ((entityId, colorName) in wanted) {
            val entity = level.getEntity(entityId) ?: continue
            if (glowing[entityId]?.colorName != colorName) applyGlow(level, entity, colorName)
            entity.setGlowFlag(true)
            // already matched now, no need to keep retrying it
            pending.remove(entityId)
        }

        val iterator = glowing.iterator()
        while (iterator.hasNext()) {
            val (entityId, glow) = iterator.next()
            // forced glows belong to another feature and are released by their owner
            if (glow.forced) continue
            if (wanted.containsKey(entityId)) continue
            removeFromTeam(level, glow)
            // only clear the flag of the SAME entity; an id reused by another entity
            // already has default (unset) flags and must not be touched here
            val entity = level.getEntity(entityId)
            if (entity != null && entity.scoreboardName == glow.scoreName) entity.setGlowFlag(false)
            iterator.remove()
        }
    }

    /** A hologram holder (armour stand or text display) whose text mentions a configured target. */
    private data class NamedStand(val x: Double, val y: Double, val z: Double, val text: String)

    /**
     * Collects the (usually very few) hologram holders whose text contains any
     * configured target. On Hypixel the visible names of NPCs/mobs are rendered by
     * invisible armour stands (older) or TextDisplay entities (1.20.2+); the mob
     * entity underneath only has a generic name.
     */
    private fun collectNameStands(
        level: ClientLevel,
        entries: List<com.skyziyou.HighlightEntry>,
    ): List<NamedStand> {
        val active = entries.filter { it.enabled && it.name.isNotBlank() }
        if (active.isEmpty()) return emptyList()
        val result = ArrayList<NamedStand>()
        for (entity in level.entitiesForRendering()) {
            val text: String = when (entity) {
                is ArmorStand -> entity.customName?.string
                is Display.TextDisplay -> entity.text.string
                else -> null
            } ?: continue
            if (active.any { text.contains(it.name, ignoreCase = true) }) {
                result.add(NamedStand(entity.x, entity.y, entity.z, text))
            }
        }
        return result
    }

    /**
     * Returns the colour name of the first matching enabled entry, or null.
     * A match is the entity's own display name OR a nearby hologram stand's name
     * (SkyBlock NPCs/mobs carry their visible name on armour stands above the body).
     */
    private fun matchColor(
        entity: net.minecraft.world.entity.Entity,
        entries: List<com.skyziyou.HighlightEntry>,
        nameStands: List<NamedStand>,
    ): String? {
        val ownName = entity.name.string
        return entries.firstOrNull { entry ->
            entry.enabled && entry.name.isNotBlank() && (
                ownName.contains(entry.name, ignoreCase = true) ||
                    nameStands.any { stand ->
                        stand.text.contains(entry.name, ignoreCase = true) && isNameTagOf(entity, stand)
                    }
                )
        }?.color
    }

    /** Whether [stand] sits where [entity]'s floating name tag would be (small box column, up to ~3.5 blocks). */
    private fun isNameTagOf(entity: net.minecraft.world.entity.Entity, stand: NamedStand): Boolean {
        if (kotlin.math.abs(stand.x - entity.x) > STAND_HORIZONTAL) return false
        if (kotlin.math.abs(stand.z - entity.z) > STAND_HORIZONTAL) return false
        val dy = stand.y - entity.y
        return dy >= -STAND_DOWN && dy <= STAND_UP
    }

    /** Puts [entity] into the colour team (recolouring when needed) and flags it glowing. */
    private fun applyGlow(level: ClientLevel, entity: Entity, colorName: String, forced: Boolean = false) {
        val board = level.scoreboard
        val name = entity.scoreboardName
        // a recolour must not lose the team the holder was on before our first takeover
        val displaced = glowing[entity.id]?.previousTeam
        glowing[entity.id]?.let { removeFromBoard(board, it, restore = false) }
        val team = teamFor(level, colorName)
        // Hypixel puts its mobs on scoreboard teams, and the outline colour is the TEAM colour:
        // leaving such a holder in its own team gives the default white outline. Both 26.2 and
        // 26.3 `addPlayerToTeam` move the entry out of any current team on their own, so the
        // takeover is safe and purely client-side.
        val current = board.getPlayersTeam(name)
        if (current !== team) {
            if (current != null) runCatching { board.removePlayerFromTeam(name, current) }
            runCatching { board.addPlayerToTeam(name, team) }
        }
        glowing[entity.id] = Glow(colorName, name, forced, displaced ?: current?.takeIf { it !== team })
        entity.setGlowFlag(true)
    }

    /**
     * Forces a glow on any entity for another feature (mineshaft corpses). Forced glows
     * survive the periodic user-rule reconcile and the "name highlights off" cleanup;
     * the owner must call [releaseForced] when it stops caring about the entity.
     */
    fun forceGlow(entity: Entity, colorName: String) {
        val level = mc.level ?: return
        val current = glowing[entity.id]
        // same colour and same holder: just re-assert the flag (fast path)
        if (current != null && current.colorName == colorName && current.scoreName == entity.scoreboardName) {
            current.forced = true
            entity.setGlowFlag(true)
            return
        }
        if (current != null) {
            removeFromTeam(level, current)
            glowing.remove(entity.id)
        }
        applyGlow(level, entity, colorName, forced = true)
    }

    /** Drops a forced glow; never touches a glow owned by a user rule. */
    fun releaseForced(entityId: Int) {
        val glow = glowing[entityId] ?: return
        if (!glow.forced) return
        val level = mc.level
        if (level != null) {
            removeFromTeam(level, glow)
            // never clear the flag of a different entity that reused this numeric id
            val entity = level.getEntity(entityId)
            if (entity != null && entity.scoreboardName == glow.scoreName) entity.setGlowFlag(false)
        }
        glowing.remove(entityId)
    }

    /** Whether [entityId] is currently glowing (used by diagnostic overlays). */
    fun isGlowing(entityId: Int): Boolean = glowing.containsKey(entityId)

    /**
     * Forces the glowing shared flag directly. Entity#setGlowingTag cannot be used on
     * the physical client: it writes the flag from isCurrentlyGlowing(), which reads
     * the same flag back there, so setting it true while false is a no-op.
     */
    private fun Entity.setGlowFlag(glow: Boolean) {
        (this as EntityAccessor).`skyziyou$setSharedFlag`(GLOW_FLAG, glow)
    }

    /** Returns the cached fake team for [colorName], creating it on [level]'s scoreboard. */
    private fun teamFor(level: ClientLevel, colorName: String): PlayerTeam {
        teams[colorName]?.let { return it }
        val scoreboard = level.scoreboard
        val teamName = TEAM_PREFIX + colorName
        // reuse if one somehow already exists, otherwise create + colour it;
        // 26.2 decoupled team colour from ChatFormatting into a TeamColor enum wrapped in Optional.
        // valueOf is guarded: a corrupt/hand-edited config with an unknown colour name
        // must fall back to RED instead of throwing IllegalArgumentException on tick.
        //~ if < 26.2 'java.util.Optional.of(runCatching { net.minecraft.world.scores.TeamColor.valueOf(colorName) }.getOrDefault(net.minecraft.world.scores.TeamColor.RED))' -> 'runCatching { ChatFormatting.valueOf(colorName) }.getOrDefault(ChatFormatting.RED)'
        val fallback = java.util.Optional.of(runCatching { net.minecraft.world.scores.TeamColor.valueOf(colorName) }.getOrDefault(net.minecraft.world.scores.TeamColor.RED))
        val team = scoreboard.getPlayerTeam(teamName) ?: scoreboard.addPlayerTeam(teamName).apply {
            color = fallback
            // vanilla teams default to seeing friendly invisibles; a highlighted invisible mob
            // must stay invisible, so keep the same behaviour as having no team at all
            setSeeFriendlyInvisibles(false)
            // Hypixel hides mob name tags through its own team rules; adopting those mobs must
            // not reveal a floating "Zombie" label above every highlighted one
            setNameTagVisibility(net.minecraft.world.scores.Team.Visibility.NEVER)
        }
        teams[colorName] = team
        return team
    }

    /**
     * Removes the glow membership, but only when the holder is still on OUR team
     * object. The server (team join/leave packets on Hypixel) or another glow mod
     * may have moved the holder to another team or removed it meanwhile; the 2-arg
     * removePlayerFromTeam throws IllegalStateException in that case and crashes the
     * game, so the identity check is mandatory.
     */
    private fun removeFromTeam(level: ClientLevel, glow: Glow) {
        removeFromBoard(level.scoreboard, glow)
    }

    private fun removeFromBoard(board: Scoreboard, glow: Glow, restore: Boolean = true) {
        val team = teams[glow.colorName]
        if (team != null && board.getPlayersTeam(glow.scoreName) === team) {
            board.removePlayerFromTeam(glow.scoreName, team)
        }
        if (!restore) return
        // put the holder back into Hypixel's team when it is still registered here
        val previous = glow.previousTeam ?: return
        if (board.getPlayerTeam(previous.name) === previous && board.getPlayersTeam(glow.scoreName) == null) {
            runCatching { board.addPlayerToTeam(glow.scoreName, previous) }
        }
    }

    /** Detaches every tracked membership from [board] (used on world/scoreboard teardown). */
    private fun detachAll(board: Scoreboard?) {
        if (board == null || glowing.isEmpty()) return
        for (glow in glowing.values) {
            val team = teams[glow.colorName] ?: continue
            if (board.getPlayersTeam(glow.scoreName) === team) {
                board.removePlayerFromTeam(glow.scoreName, team)
            }
        }
    }

    /** Feature disabled: undo every highlight; empty teams stay registered harmlessly. */
    private fun clearAll(level: ClientLevel, includeForced: Boolean = true) {
        if (glowing.isEmpty()) return
        val iterator = glowing.iterator()
        while (iterator.hasNext()) {
            val (entityId, glow) = iterator.next()
            // forced glows belong to another feature and are released by their owner
            if (glow.forced && !includeForced) continue
            removeFromTeam(level, glow)
            level.getEntity(entityId)?.setGlowFlag(false)
            iterator.remove()
        }
    }

    /** Cheap value-signature of the parts of the config that affect matching (master flag included). */
    private fun signature(): String =
        SkyziyouConfig.entityHighlightsEnabled.toString() + "#" +
            SkyziyouConfig.entityHighlights.joinToString(";") { "${it.enabled}|${it.name}|${it.color}" }

    // ---- temporary diagnostics (shown by the Debug button on the settings screen) ----

    data class NearbyEntity(
        val type: String,
        val ownName: String,
        val hologramText: String,
        val dx: Double,
        val dy: Double,
        val dz: Double,
        val distance: Double,
        val state: String,
        /** For living entities: nearest configured-name hologram and fusion verdict. */
        val near: String,
    )

    /**
     * Entities within 6 blocks of the client player with friendly type labels and
     * match state; used by the on-screen Debug overlay to diagnose missed highlights.
     */
    fun debugNearby(): List<NearbyEntity> {
        val level = mc.level ?: return emptyList()
        val player = mc.player ?: return emptyList()
        val entries = SkyziyouConfig.entityHighlights
        val nameStands = collectNameStands(level, entries)
        val result = ArrayList<NearbyEntity>()
        for (entity in level.entitiesForRendering()) {
            if (entity === player) continue
            val dx = entity.x - player.x
            val dy = entity.y - player.y
            val dz = entity.z - player.z
            val distance = sqrt(dx * dx + dy * dy + dz * dz)
            if (distance > 6.0) continue
            val hologramText = when (entity) {
                is ArmorStand -> entity.customName?.string.orEmpty()
                is Display.TextDisplay -> entity.text.string
                else -> ""
            }
            val near = if (entity is LivingEntity && entity !is ArmorStand) {
                nameStands.minByOrNull { stand ->
                    // closest horizontally, matching the radius check in isNameTagOf
                    maxOf(abs(stand.x - entity.x), abs(stand.z - entity.z))
                }?.let { stand ->
                    val sy = stand.y - entity.y
                    val horizontal = maxOf(abs(stand.x - entity.x), abs(stand.z - entity.z))
                    "near:'${stand.text}' dy=${"%.1f".format(Locale.ROOT, sy)} " +
                        "horiz=${"%.1f".format(Locale.ROOT, horizontal)} " +
                        if (isNameTagOf(entity, stand)) "§aIN" else "§cOUT"
                }.orEmpty()
            } else ""
            val type = when (entity) {
                is Display.TextDisplay -> "TextDisplay"
                is ArmorStand -> "ArmorStand"
                is AbstractVillager -> "Villager"
                is Player -> "Player"
                is LivingEntity -> "Living"
                is Display -> "Display"
                else -> "Entity"
            }
            val state = when {
                glowing.containsKey(entity.id) -> "GLOW"
                pending.containsKey(entity.id) -> "WAIT"
                else -> "-"
            }
            result.add(
                NearbyEntity(
                    type,
                    entity.name.string,
                    hologramText,
                    dx, dy, dz, distance, state, near,
                ),
            )
        }
        return result.sortedBy { it.distance }.take(14)
    }
}
