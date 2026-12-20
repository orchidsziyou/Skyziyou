package com.skyziyou.features.archfiend

import com.skyziyou.SkyziyouConfig
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.minecraft.client.Minecraft
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.EquipmentSlot

/**
 * Tracks the High Class Archfiend Helmet's "Double or Nothing" outcomes from chat.
 *
 * When a drop is doubled or deleted while the player wears the helmet, Hypixel prints
 * a system line such as:
 *   JACKPOT! You just DOUBLED a Kuudra Teeth x3!
 *   WOMP WOMP! You just DELETED a Kraken Shard x2!
 *
 * Only system lines that START with those prefixes are accepted (player-typed chat
 * always carries a channel/sender prefix, so it can never match), and only while the
 * local player actually has the helmet on the head slot. The amount is the quantity
 * shown in the line (the pre-double amount for DOUBLED) and is added to the per-item
 * total in [SkyziyouConfig.archfiendDoubled] / [SkyziyouConfig.archfiendDeleted].
 */
object ArchfiendHelmetTracker {

    /** Internal SkyBlock item id stored in the item's custom_data component. */
    private const val HELMET_ID = "HIGH_CLASS_ARCHFIEND_HELMET"

    /** Fallback display name when the internal id is missing. */
    private const val HELMET_NAME = "High Class Archfiend Helmet"

    private const val DOUBLE_PREFIX = "JACKPOT! You just DOUBLED a "
    private const val DELETE_PREFIX = "WOMP WOMP! You just DELETED a "

    /** Trailing " xN" before the closing "!"; absent means a single item. */
    private val QUANTITY = Regex("\\s+x(\\d+)$")

    private val mc: Minecraft get() = Minecraft.getInstance()

    fun register() {
        // GAME messages are server/system lines; player-typed chat arrives with a
        // channel + sender prefix so it can never start with the prefixes above.
        ClientReceiveMessageEvents.GAME.register { message, overlay ->
            if (!overlay) onChat(message.string)
        }
    }

    /** Parses one system chat line and updates the totals when it qualifies. */
    private fun onChat(line: String) {
        if (!SkyziyouConfig.archfiendTrackerEnabled) return
        val text = line.trim()
        val doubled = text.startsWith(DOUBLE_PREFIX)
        val deleted = text.startsWith(DELETE_PREFIX)
        if (!doubled && !deleted) return
        if (!isWearingHelmet()) return
        val body = text.removePrefix(if (doubled) DOUBLE_PREFIX else DELETE_PREFIX)
        val (name, amount) = parse(body) ?: return
        val totals = if (doubled) SkyziyouConfig.archfiendDoubled else SkyziyouConfig.archfiendDeleted
        val times = if (doubled) SkyziyouConfig.archfiendDoubledTimes else SkyziyouConfig.archfiendDeletedTimes
        val sessionTotals = if (doubled) SkyziyouConfig.archfiendSessionDoubled else SkyziyouConfig.archfiendSessionDeleted
        val sessionTimes = if (doubled) SkyziyouConfig.archfiendSessionDoubledTimes else SkyziyouConfig.archfiendSessionDeletedTimes
        totals[name] = (totals[name] ?: 0) + amount
        times[name] = (times[name] ?: 0) + 1
        sessionTotals[name] = (sessionTotals[name] ?: 0) + amount
        sessionTimes[name] = (sessionTimes[name] ?: 0) + 1
        SkyziyouConfig.save()
        ArchfiendAlerts.onEvent(doubled, name, amount)
    }

    /** True when the local player's head slot holds the High Class Archfiend Helmet. */
    private fun isWearingHelmet(): Boolean {
        val head = mc.player?.getItemBySlot(EquipmentSlot.HEAD) ?: return false
        if (head.isEmpty) return false
        val id = head.get(DataComponents.CUSTOM_DATA)?.copyTag()?.getString("id")?.orElse(null)
        if (id == HELMET_ID) return true
        return head.hoverName.string.contains(HELMET_NAME, ignoreCase = true)
    }

    /** Splits "Kuudra Teeth x3!" into ("Kuudra Teeth", 3); the amount defaults to 1. */
    private fun parse(body: String): Pair<String, Int>? {
        var text = body.trim()
        if (text.endsWith("!")) text = text.substring(0, text.length - 1).trim()
        val match = QUANTITY.find(text)
        val amount = match?.groupValues?.get(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val name = (if (match != null) text.substring(0, match.range.first) else text).trim()
        if (name.isEmpty()) return null
        return name to amount
    }
}
