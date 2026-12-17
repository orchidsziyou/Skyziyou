package com.skyziyou.features.inventory

import com.skyziyou.BaseConfigScreen
import com.skyziyou.I18n
import com.skyziyou.SkyRangeSlider
import com.skyziyou.SkySlider
import com.skyziyou.SkyTheme
import com.skyziyou.SkyziyouConfig
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.roundToInt

/**
 * "Inventory" settings page, currently holding [LoadoutAutoClose]: SkyBlock's Loadouts
 * menu keeps itself open after equipping, this page closes it for you and controls how
 * long the menu stays open afterwards — either a fixed delay in ms or a random tick
 * count picked inside a range on every close.
 */
class LoadoutScreen : BaseConfigScreen("cat.inventory") {

    override fun buildPage() {
        val colW = 300
        val x = centerX(colW)

        addRenderableWidget(
            toggleButton(
                I18n.t("inventory.auto_close"),
                SkyziyouConfig.loadoutAutoClose,
                x, 50, colW,
            ) { SkyziyouConfig.loadoutAutoClose = it },
        )

        // fixed delay between the equip confirmation and the close, 100..1000 ms in 50 ms steps
        addRenderableWidget(
            SkySlider(
                x, 76, colW,
                { I18n.t("inventory.delay", SkyziyouConfig.loadoutCloseDelayMs) },
                (SkyziyouConfig.loadoutCloseDelayMs - LoadoutAutoClose.MIN_DELAY_MS).toFloat() /
                    (LoadoutAutoClose.MAX_DELAY_MS - LoadoutAutoClose.MIN_DELAY_MS),
            ) {
                val steps = (LoadoutAutoClose.MAX_DELAY_MS - LoadoutAutoClose.MIN_DELAY_MS) /
                    LoadoutAutoClose.DELAY_STEP_MS
                val step = (it * steps).roundToInt()
                SkyziyouConfig.loadoutCloseDelayMs =
                    LoadoutAutoClose.MIN_DELAY_MS + step * LoadoutAutoClose.DELAY_STEP_MS
            },
        ).also { it.active = !SkyziyouConfig.loadoutRandomDelay }

        // random mode: pick a tick count inside the range below on every close
        addRenderableWidget(
            toggleButton(
                I18n.t("inventory.random"),
                SkyziyouConfig.loadoutRandomDelay,
                x, 102, colW,
            ) {
                SkyziyouConfig.loadoutRandomDelay = it
                // the fixed slider is dimmed while random mode is on, so rebuild to refresh it
                rebuildWidgets()
            },
        )

        // dual-handle range: both knobs drag inside 1..20 ticks
        addRenderableWidget(
            SkyRangeSlider(
                x, 128, colW,
                LoadoutAutoClose.RANDOM_MIN_TICKS,
                LoadoutAutoClose.RANDOM_MAX_TICKS,
                SkyziyouConfig.loadoutRandomDelayMinTicks,
                SkyziyouConfig.loadoutRandomDelayMaxTicks,
                { low, high -> I18n.t("inventory.random_range", low, high) },
            ) { low, high ->
                SkyziyouConfig.loadoutRandomDelayMinTicks = low
                SkyziyouConfig.loadoutRandomDelayMaxTicks = high
            },
        ).also { it.active = SkyziyouConfig.loadoutRandomDelay }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        var y = height - 70
        for (key in listOf("inventory.line1", "inventory.line2", "inventory.warn")) {
            val line = I18n.t(key)
            graphics.text(font, line, pageCX - font.width(line) / 2, y, SkyTheme.TEXT_DIM, false)
            y += 12
        }
    }
}
