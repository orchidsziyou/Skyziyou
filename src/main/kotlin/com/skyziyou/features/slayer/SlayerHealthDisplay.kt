package com.skyziyou.features.slayer

import com.skyziyou.SkyziyouConfig
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player

/**
 * Draws the health of the player's own slayer boss as large text under its feet.
 *
 * The health never arrives as entity data: Hypixel writes it into the hologram above the
 * boss ("[Lv487] ☠ Packmaster Soul 28.4M/40M❤"), rendered tiny and easy to miss while
 * fighting. So the boss is located through [NameTags] — the mob entity itself has no
 * usable name — its health line is parsed from that same hologram, and the numbers are
 * re-drawn in world space under the boss through Fabric's `COLLECT_SUBMITS` hook.
 *
 * Only a boss whose "Name's SLAYER BOSS" hologram names the local player is used, so
 * other players' bosses never get our numbers attached.
 */
object SlayerHealthDisplay {

    /** Boss names Hypixel uses for the slayer bosses (T5 included where known). */
    private val BOSS_NAMES = listOf(
        "Revenant Horror",
        "Atoned Horror",
        "Tarantula Broodfather",
        "Conjoined Brood",
        "Sven Packmaster",
        "Packmaster Soul",
        "Voidgloom Seraph",
        "Inferno Demonlord",
        "Bloodfiend",
    )

    /** "28.4M/28.4M❤" — Hypixel writes both plain and abbreviated numbers. */
    private val HEALTH = Regex("([0-9][0-9,.]*[kKmMbB]?)/([0-9][0-9,.]*[kKmMbB]?)\\s*❤")

    /** Owner line above a summoned slayer boss: "Ernor's SLAYER BOSS". */
    private val OWNER = Regex("([A-Za-z0-9_]+)'s? SLAYER BOSS")

    /** Text size bounds/step, shared with the settings page. */
    const val MIN_SIZE = 50
    const val MAX_SIZE = 300
    const val SIZE_STEP = 25

    /** Height of one text line in blocks at 100 %, i.e. how "big" the default text is. */
    private const val BASE_HEIGHT = 0.9

    /** Gap between the boss's feet and the top of the text, in blocks. */
    private const val FOOT_GAP = 0.15

    /** A slayer boss farther away than this is ignored (blocks). */
    private const val MAX_DISTANCE = 48.0

    private val mc: Minecraft get() = Minecraft.getInstance()

    /** Entity id of the boss the text belongs to, or null when nothing is shown. */
    private var targetId: Int? = null

    /** Text to draw, or null when no slayer boss of ours is around. */
    private var display: Component? = null

    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register { update() }
        LevelRenderEvents.COLLECT_SUBMITS.register { ctx -> render(ctx) }
    }

    /** Height of one text line in blocks at the configured size, shown by the settings page. */
    fun textHeightBlocks(): Double {
        val size = SkyziyouConfig.slayerHealthSize.coerceIn(MIN_SIZE, MAX_SIZE) / 100.0
        return BASE_HEIGHT * size
    }

    /** The boss whose health is currently drawn, or null. Used by [SlayerTargetPointer]. */
    internal fun targetEntity(): Entity? {
        val level = mc.level ?: return null
        return targetId?.let { level.getEntity(it) }
    }

    /** Re-reads the boss and its hologram; runs once per client tick. */
    private fun update() {
        targetId = null
        display = null
        if (!SkyziyouConfig.slayerHealthEnabled) return
        val player = mc.player ?: return
        val level = mc.level ?: return

        val entities = level.entitiesForRendering().toList()
        val stands = entities.filterIsInstance<ArmorStand>()
        // the mob type is not assumed, and armour stands are skipped: they hold the holograms
        val living = entities
            .filterIsInstance<LivingEntity>()
            .filter { it !== player && it.isAlive && it !is ArmorStand }
            .filter { it.distanceTo(player).toDouble() <= MAX_DISTANCE }
        val lines = living.associateWith { NameTags.lines(it, stands) }

        val candidates = living.filter { mob ->
            BOSS_NAMES.any { name -> lines[mob].orEmpty().any { it.contains(name) } }
        }
        val boss = pickMine(candidates, lines, player) ?: return
        val match = lines[boss].orEmpty().firstNotNullOfOrNull { HEALTH.find(it) } ?: return

        targetId = boss.id
        display = health(match.groupValues[1], match.groupValues[2])
    }

    /**
     * Picks the candidate owned by the local player. Ownership is only ignored when none of
     * the candidates carries an owner hologram at all: a boss whose hologram names somebody
     * else is never used, so another player's fight cannot show up under our numbers.
     */
    private fun pickMine(
        candidates: List<LivingEntity>,
        lines: Map<LivingEntity, List<String>>,
        player: Player,
    ): LivingEntity? {
        if (candidates.isEmpty()) return null
        val withOwner = candidates.mapNotNull { mob -> owner(lines[mob].orEmpty())?.let { mob to it } }
        val mine = if (withOwner.isEmpty()) {
            candidates
        } else {
            val me = player.gameProfile.name
            withOwner.filter { (_, owner) -> owner.equals(me, ignoreCase = true) }.map { it.first }
        }
        if (mine.isEmpty()) return null
        // while the boss hides inside a possessed wolf, the visible hologram holder is the true body
        val visible = mine.filter { !it.isInvisible }
        return (if (visible.isNotEmpty()) visible else mine).minByOrNull { it.distanceTo(player) }
    }

    private fun owner(lines: List<String>): String? =
        lines.firstNotNullOfOrNull { OWNER.find(it)?.groupValues?.get(1) }

    /** "28.4M/28.4M ❤" in the configured colour. */
    private fun health(current: String, max: String): Component {
        val color = SlayerColors.format(SkyziyouConfig.slayerHealthColor)
        val text = Component.literal(current).withStyle(color)
        text.append(Component.literal("/").withStyle(ChatFormatting.DARK_GRAY))
        text.append(Component.literal(max).withStyle(color))
        text.append(Component.literal(" ❤").withStyle(color))
        return text
    }

    private fun render(ctx: LevelRenderContext) {
        val component = display ?: return
        val level = mc.level ?: return
        val entity = targetId?.let { level.getEntity(it) } ?: return

        val partial = mc.deltaTracker.getGameTimeDeltaPartialTick(true)
        val pos = entity.getPosition(partial)
        // WorldText anchors the top edge of the line, so this hangs the text just under the feet
        WorldText.draw(
            ctx,
            pos.x,
            pos.y - FOOT_GAP,
            pos.z,
            component,
            textHeightBlocks(),
        )
    }
}
