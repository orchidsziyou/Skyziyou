package com.skyziyou.features.slayer

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ArmorStand
import java.nio.file.Files
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Temporary diagnostic for the slayer features: `/sz diag` writes what the client actually
 * sees — every mob's own name plus the hologram lines above it — so the boss/minion/owner
 * matching can be checked against a real fight instead of guessing.
 */
object SlayerDebug {

    private val mc: Minecraft get() = Minecraft.getInstance()

    /** Dumps a snapshot to `<config>/skyziyou/slayer-diag-<time>.log` and reports the path. */
    fun dump() {
        val player = mc.player ?: return
        val level = mc.level ?: return
        val entities = level.entitiesForRendering().toList()
        val stands = entities.filterIsInstance<ArmorStand>()

        val report = buildString {
            appendLine("# skyziyou slayer diagnostics")
            appendLine("time: ${LocalDateTime.now()}")
            appendLine(
                "player: ${player.gameProfile.name} " +
                    "pos=(${fmt(player.x)},${fmt(player.y)},${fmt(player.z)})",
            )
            appendLine("health: ${SlayerHealthDisplay.debugState()}")
            appendLine()
            appendLine("## mobs within 24 blocks")
            for (entity in entities) {
                if (entity === player) continue
                val distance = runCatching { entity.distanceTo(player).toDouble() }.getOrDefault(-1.0)
                if (distance < 0 || distance > 24.0) continue
                val lines = NameTags.lines(entity, stands)
                // plain scenery has no name of its own and no hologram above it
                if (entity !is LivingEntity && lines.size <= 1) continue
                appendLine("${entity.type} id=${entity.id} dist=${fmt(distance)} invisible=${entity.isInvisible}")
                appendLine("  own='${entity.name.string}'")
                lines.drop(1).forEach { appendLine("  holo='$it'") }
            }
        }

        val dir = FabricLoader.getInstance().configDir.resolve("skyziyou")
        val stamp = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").format(LocalDateTime.now())
        val file = dir.resolve("slayer-diag-$stamp.log")
        mc.player?.sendSystemMessage(Component.literal("§a[Slayer] §7health: §f${SlayerHealthDisplay.debugState()}"))
        mc.player?.sendSystemMessage(Component.literal("§a[Slayer] §7dump -> §f${file.toAbsolutePath()}"))
        Thread({
            runCatching {
                Files.createDirectories(dir)
                Files.writeString(file, report)
            }
        }, "skyziyou-slayer-diag").apply { isDaemon = true }.start()
    }

    private fun fmt(value: Double): String = String.format("%.1f", value)
}
