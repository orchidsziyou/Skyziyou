package com.skyziyou.features.slayer

import com.skyziyou.BaseConfigScreen
import com.skyziyou.I18n
import com.skyziyou.SkyButton
import com.skyziyou.SkyTheme
import com.skyziyou.SkyziyouConfig
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component

/**
 * Settings page for [SlayerHealthDisplay] and [SlayerTargetPointer]: the health text
 * (toggle, size, distance below the boss, colour), the target pointer (toggle, line,
 * edge marker) and its colour. 100 % makes one health text line 0.9 blocks tall.
 */
class SlayerHealthScreen : BaseConfigScreen("slayer.title") {

    private val colW = 260
    private val rowH = 24
    private val startY = 46

    private val sizeY: Int get() = startY + rowH
    private val adjustY: Int get() = startY + rowH * 6

    override fun buildPage() {
        val x = centerX(colW)

        addRenderableWidget(
            toggleButton(
                I18n.t("common.enabled"),
                SkyziyouConfig.slayerHealthEnabled,
                x, startY, colW - 64,
            ) { SkyziyouConfig.slayerHealthEnabled = it },
        )
        addRenderableWidget(
            colorButton(x + colW - 60, startY, SkyziyouConfig.slayerHealthColor) {
                SkyziyouConfig.slayerHealthColor = it
            },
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

        val pointerY = startY + rowH * 2
        addRenderableWidget(
            toggleButton(
                I18n.t("slayer.pointer"),
                SkyziyouConfig.slayerPointerEnabled,
                x, pointerY, colW - 64,
            ) { SkyziyouConfig.slayerPointerEnabled = it },
        )
        addRenderableWidget(
            colorButton(x + colW - 60, pointerY, SkyziyouConfig.slayerPointerColor) {
                SkyziyouConfig.slayerPointerColor = it
            },
        )
        addRenderableWidget(
            toggleButton(
                I18n.t("slayer.pointer_line"),
                SkyziyouConfig.slayerPointerLine,
                x, pointerY + rowH, colW,
            ) { SkyziyouConfig.slayerPointerLine = it },
        )
        addRenderableWidget(
            toggleButton(
                I18n.t("slayer.pointer_arrow"),
                SkyziyouConfig.slayerPointerArrow,
                x, pointerY + rowH * 2, colW,
            ) { SkyziyouConfig.slayerPointerArrow = it },
        )
        addRenderableWidget(
            toggleButton(
                I18n.t("slayer.blaze"),
                SkyziyouConfig.blazeAttunement,
                x, pointerY + rowH * 3, colW,
            ) { SkyziyouConfig.blazeAttunement = it },
        )

        // opens the detailed appearance page: size, distance below the boss and colour
        addRenderableWidget(
            SkyButton(x, adjustY, colW, 20, Component.literal(I18n.t("slayer.adjust"))) {
                //~ if < 26.2 'minecraft.gui.setScreen' -> 'minecraft.setScreen'
                minecraft.gui.setScreen(SlayerHealthAdjustScreen())
            },
        )
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        // size readout between the - and + buttons
        val blocks = String.format("%.1f", SlayerHealthDisplay.textHeightBlocks())
        val label = I18n.t("slayer.size", SkyziyouConfig.slayerHealthSize, blocks)
        graphics.text(font, label, pageCX - font.width(label) / 2, sizeY + 6, SkyTheme.TEXT, false)

        // explanation lines under the last row
        var y = startY + rowH * 7 + 2
        for (key in listOf("slayer.pointer_hint", "slayer.blaze_hint")) {
            val line = I18n.t(key)
            graphics.text(font, line, pageCX - font.width(line) / 2, y, SkyTheme.TEXT_DIM, false)
            y += 12
        }
    }

    /** Colour cycle button: shows the current colour name in that colour. */
    private fun colorButton(x: Int, y: Int, current: String, onChange: (String) -> Unit): SkyButton {
        val format = SlayerColors.format(current)
        return SkyButton(x, y, 60, 20, Component.literal(format.name).withStyle(format)) {
            onChange(SlayerColors.next(current))
            rebuildWidgets()
        }
    }

    /** Steps the text size and rebuilds so the button enable states refresh. */
    private fun adjustSize(delta: Int) {
        SkyziyouConfig.slayerHealthSize = (SkyziyouConfig.slayerHealthSize + delta)
            .coerceIn(SlayerHealthDisplay.MIN_SIZE, SlayerHealthDisplay.MAX_SIZE)
        rebuildWidgets()
    }
}
