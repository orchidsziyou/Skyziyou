package com.skyziyou.features.archfiend

import com.skyziyou.I18n
import com.skyziyou.SkyziyouConfig
import com.skyziyou.features.alert.ScreenAlerts
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import kotlin.math.abs

/**
 * On-screen value alerts for High Class Archfiend Helmet drops.
 *
 * When [ArchfiendHelmetTracker] records a doubled/deleted drop, it hands the event to
 * [onEvent]. A client tick waits for the cached median price (fetching it through
 * [ArchfiendPrices], which shares the same cache and lifetime setting as the Analyze
 * view); once priced, events whose value exceeds the configurable threshold
 * ([SkyziyouConfig.archfiendAlertThreshold]) enter a display queue and are shown one
 * after another at the Screen Alerts anchor (both use the pre-double / deleted
 * quantity shown in the chat line):
 *   doubled -> gold, value = quantity * price
 *   deleted -> red,  value = quantity * price
 */
object ArchfiendAlerts {

    /** Alert value threshold bounds and slider step, shared with the settings screen. */
    const val MIN_THRESHOLD = 500_000
    const val MAX_THRESHOLD = 10_000_000
    const val THRESHOLD_STEP = 250_000

    private const val DISPLAY_MS = 3_000L
    private const val PENDING_TIMEOUT_MS = 20_000L
    private const val MAX_DISPLAY_QUEUE = 8
    private const val GOLD = 0xFFFFAA00.toInt()
    private const val RED = 0xFFFF5555.toInt()
    private val id: Identifier = Identifier.fromNamespaceAndPath("skyziyou", "archfiend_alerts")
    private val mc: Minecraft get() = Minecraft.getInstance()

    private data class Pending(val doubled: Boolean, val name: String, val amount: Int, val createdAt: Long)
    private data class Banner(val doubled: Boolean, val name: String, val amount: Int, val value: Long)

    private val pending = ArrayDeque<Pending>()
    private val queue = ArrayDeque<Banner>()
    private var current: Banner? = null
    private var currentUntil = 0L

    fun register() {
        HudElementRegistry.addLast(id) { graphics, _ -> render(graphics) }
        ClientTickEvents.END_CLIENT_TICK.register { _ -> onTick() }
    }

    /** Called by the tracker for every recorded doubled/deleted drop. */
    fun onEvent(doubled: Boolean, name: String, amount: Int) {
        if (!SkyziyouConfig.archfiendAlertsEnabled) return
        synchronized(pending) {
            pending.addLast(Pending(doubled, name, amount, System.currentTimeMillis()))
        }
        ArchfiendPrices.requestPrices(listOf(name))
    }

    private fun onTick() {
        if (!SkyziyouConfig.archfiendAlertsEnabled) {
            synchronized(pending) { pending.clear() }
            queue.clear()
            current = null
            currentUntil = 0L
            return
        }
        val now = System.currentTimeMillis()
        while (true) {
            val next = synchronized(pending) { pending.firstOrNull() } ?: return
            val price = ArchfiendPrices.priceOf(next.name)
            if (price == null) {
                if (now - next.createdAt > PENDING_TIMEOUT_MS) {
                    synchronized(pending) { pending.removeFirst() }
                    continue
                }
                // wait for the running fetch, or start a new one for this item when the
                // earlier worker did not include it (rapid consecutive drops)
                if (ArchfiendPrices.loading || ArchfiendPrices.requestPrices(listOf(next.name))) return
                synchronized(pending) { pending.removeFirst() }
                continue
            }
            synchronized(pending) { pending.removeFirst() }
            // compare using the pre-double quantity shown in the chat line for both outcomes
            val value = price * next.amount
            val threshold = SkyziyouConfig.archfiendAlertThreshold
                .coerceIn(MIN_THRESHOLD, MAX_THRESHOLD).toLong()
            if (value > threshold) {
                if (queue.size >= MAX_DISPLAY_QUEUE) queue.removeFirst()
                queue.addLast(Banner(next.doubled, next.name, next.amount, value))
            }
        }
    }

    private fun render(graphics: GuiGraphicsExtractor) {
        if (!SkyziyouConfig.archfiendAlertsEnabled) return
        val now = System.currentTimeMillis()
        var banner = current
        if (banner == null || now >= currentUntil) {
            banner = queue.removeFirstOrNull()
            current = banner
            if (banner != null) currentUntil = now + DISPLAY_MS
        }
        if (banner == null) return

        val font = mc.font
        val valueText = formatCoins(banner.value)
        val text = if (banner.doubled) {
            I18n.t("archfiend.alert_doubled", banner.name, banner.amount, "+$valueText")
        } else {
            I18n.t("archfiend.alert_deleted", banner.name, banner.amount, "-$valueText")
        }
        val color = if (banner.doubled) GOLD else RED
        // reuse the Screen Alerts anchor (X/Y percentages), font scale and background switch
        val screenW = mc.window.guiScaledWidth
        val screenH = mc.window.guiScaledHeight
        val centerX = (screenW * SkyziyouConfig.screenAlertXPercent / 100f).toInt()
        val y = (screenH * SkyziyouConfig.screenAlertYPercent / 100f).toInt()
        ScreenAlerts.drawBanner(graphics, font, text, centerX, y, ScreenAlerts.fontScale(), color)
    }

    private fun formatCoins(value: Long): String {
        val magnitude = abs(value)
        return when {
            magnitude >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
            magnitude >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
            magnitude >= 1_000L -> String.format("%.1fk", value / 1_000.0)
            else -> value.toString()
        }
    }
}
