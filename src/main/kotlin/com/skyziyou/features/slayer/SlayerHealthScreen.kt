package com.skyziyou.features.slayer

import com.skyziyou.BaseConfigScreen
import com.skyziyou.I18n
import com.skyziyou.SkyButton
import com.skyziyou.SkyTheme
import com.skyziyou.SkyziyouConfig
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component

/**
 * Settings page for [SlayerHealthDisplay]: the master switch and a text-size stepper.
 * 100 % makes one text line 0.9 blocks tall.
 */
class SlayerHealthScreen : BaseConfigScreen("slayer.title") {

    private val colW = 260
    private val rowH = 26
    private val startY = 50

    private val sizeY: Int get() = startY + rowH

    override fun buildPage() {
        val x = centerX(colW)

        addRenderableWidget(
            toggleButton(
                I18n.t("common.enabled"),
                SkyziyouConfig.slayerHealthEnabled,
                x, startY, colW,
            ) { SkyziyouConfig.slayerHealthEnabled = it },
        )

        addRenderableWidget(
            SkyButton(x, sizeY, 20, 20, Component.literal("-")) {
                adjustSize(-SlayerHealthDisplay.SIZE_STEP)
            },
        ).also { it.active = SkyziyouConfig.slayerHealthSize > SlayerHealthDisplay.MIN_SIZE }
        addRenderableWidget(
            SkyButton(x + colW - 20, sizeY, 20, 20, Component.literal("+")) {
                adjustSize(SlayerHealthDisplay.SIZE_STEP)
            },
        ).also { it.active = SkyziyouConfig.slayerHealthSize < SlayerHealthDisplay.MAX_SIZE }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        // size readout between the - and + buttons
        val blocks = String.format("%.1f", SlayerHealthDisplay.textHeightBlocks())
        val label = I18n.t("slayer.size", SkyziyouConfig.slayerHealthSize, blocks)
        graphics.text(font, label, pageCX - font.width(label) / 2, sizeY + 6, SkyTheme.TEXT, false)

        // what the feature reads and where it draws
        var y = sizeY + 34
        for (key in listOf("slayer.hint", "slayer.hint2")) {
            val line = I18n.t(key)
            graphics.text(font, line, pageCX - font.width(line) / 2, y, SkyTheme.TEXT_DIM, false)
            y += 12
        }
    }

    /** Steps the text size and rebuilds so the button enable states refresh. */
    private fun adjustSize(delta: Int) {
        SkyziyouConfig.slayerHealthSize = (SkyziyouConfig.slayerHealthSize + delta)
            .coerceIn(SlayerHealthDisplay.MIN_SIZE, SlayerHealthDisplay.MAX_SIZE)
        rebuildWidgets()
    }
}
