package com.skyziyou.features.slayer

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ArmorStand

/**
 * Reads the name/health holograms Hypixel stacks above a mob.
 *
 * SkyBlock mobs carry no useful custom name on the entity itself: the "[Lv100] ☠ Name
 * 28.4M/40M❤" line and the "Name's SLAYER BOSS" owner line are separate armour stands
 * floating above them. Matching names or health against `entity.name` therefore finds
 * nothing, which is why the slayer features read these holograms instead.
 */
object NameTags {

    /** Holograms sit centred on the mob, so a small horizontal window is enough. */
    private const val MAX_HORIZONTAL_SQ = 2.25

    /** Vertical window that belongs to the mob's own hologram stack. */
    private const val MIN_DY = -0.5
    private const val MAX_DY = 6.0

    /**
     * Every text belonging to [entity]: its own name (usually just the vanilla type) plus
     * the hologram lines above it. Callers match against all of them, so a server that
     * does put a custom name on the entity keeps working too.
     */
    fun lines(entity: Entity, stands: List<ArmorStand>): List<String> = buildList {
        entity.name.string.takeIf { it.isNotBlank() }?.let { add(it) }
        for (stand in stands) {
            val dx = stand.x - entity.x
            val dz = stand.z - entity.z
            val dy = stand.y - entity.y
            if (dx * dx + dz * dz > MAX_HORIZONTAL_SQ || dy < MIN_DY || dy > MAX_DY) continue
            stand.name.string.takeIf { it.isNotBlank() }?.let { add(it) }
        }
    }
}
