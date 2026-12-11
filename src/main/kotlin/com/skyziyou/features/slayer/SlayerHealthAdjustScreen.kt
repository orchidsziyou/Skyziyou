package com.skyziyou.features.slayer

import com.skyziyou.BaseConfigScreen
import com.skyziyou.I18n
import com.skyziyou.SkyButton
import com.skyziyou.SkySlider
import com.skyziyou.SkyTheme
import com.skyziyou.SkyziyouConfig
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Detailed "Slayer Boss Health" appearance editor, opened from the Adjust button of the
 * slayer page. Three sliders tune the in-world text — size, distance below the boss and
 * colour — and a live preview below them shows what the result looks like.
 *
 * The preview cannot render a real 3D entity (26.2+/26.3 GUI rendering is a state
 * extraction pipeline), so it draws a small blocky zombie instead. The health text in
 * the preview is not a mock-up: it uses the real [SlayerHealthDisplay] size and block
 * distance converted to pixels, plus the same colour palette, so relative proportions
 * and placement match the world rendering.
 */
class SlayerHealthAdjustScreen : BaseConfigScreen("slayer.title") {

    private val sliderW = 240
    private val firstY = 26
    private val rowGap = 22
    private val previewTop = 116

    /** Sample line used by the preview; mirrors the real "28.4M/40M ❤" shape. */
    private val sampleText = "28.4M/40M ❤"

    /** Zombie silhouette palette. */
    private val skinColor = 0xFF5C8C3A.toInt()
    private val shirtColor = 0xFF1FA3A3.toInt()
    private val pantsColor = 0xFF3A4AA8.toInt()
    private val eyeColor = 0xFF1B1B1B.toInt()

    override fun buildPage() {
        val x = centerX(sliderW)

        // text size, snapped to the same 25 % steps as the -/+ stepper on the slayer page
        addRenderableWidget(
            SkySlider(
                x, firstY, sliderW,
                {
                    val blocks = String.format("%.1f", SlayerHealthDisplay.textHeightBlocks())
                    I18n.t("slayer.adjust_size", SkyziyouConfig.slayerHealthSize, blocks)
                },
                (SkyziyouConfig.slayerHealthSize - SlayerHealthDisplay.MIN_SIZE).toFloat() /
                    (SlayerHealthDisplay.MAX_SIZE - SlayerHealthDisplay.MIN_SIZE),
            ) {
                val steps = (SlayerHealthDisplay.MAX_SIZE - SlayerHealthDisplay.MIN_SIZE) /
                    SlayerHealthDisplay.SIZE_STEP
                val step = (it * steps).roundToInt()
                SkyziyouConfig.slayerHealthSize =
                    SlayerHealthDisplay.MIN_SIZE + step * SlayerHealthDisplay.SIZE_STEP
            },
        )

        // distance below the boss, in 0.1 blocks
        addRenderableWidget(
            SkySlider(
                x, firstY + rowGap, sliderW,
                {
                    val blocks = String.format("%.1f", SkyziyouConfig.slayerHealthOffset)
                    I18n.t("slayer.adjust_offset", blocks)
                },
                (SkyziyouConfig.slayerHealthOffset - SlayerHealthDisplay.MIN_OFFSET) /
                    (SlayerHealthDisplay.MAX_OFFSET - SlayerHealthDisplay.MIN_OFFSET),
            ) {
                val steps = ((SlayerHealthDisplay.MAX_OFFSET - SlayerHealthDisplay.MIN_OFFSET) /
                    SlayerHealthDisplay.OFFSET_STEP).roundToInt()
                val step = (it * steps).roundToInt()
                SkyziyouConfig.slayerHealthOffset = (
                    SlayerHealthDisplay.MIN_OFFSET + step * SlayerHealthDisplay.OFFSET_STEP
                    ).coerceIn(SlayerHealthDisplay.MIN_OFFSET, SlayerHealthDisplay.MAX_OFFSET)
            },
        )

        // text colour, picked from the shared slayer palette; the label shows its name
        addRenderableWidget(
            SkySlider(
                x, firstY + rowGap * 2, sliderW,
                { I18n.t("slayer.adjust_color", SlayerColors.format(SkyziyouConfig.slayerHealthColor).name) },
                SlayerColors.PRESETS.indexOfFirst { it.name == SkyziyouConfig.slayerHealthColor }
                    .coerceAtLeast(0).toFloat() / (SlayerColors.PRESETS.size - 1),
                swatch = { SlayerColors.argb(SkyziyouConfig.slayerHealthColor) },
            ) {
                val index = (it * (SlayerColors.PRESETS.size - 1)).roundToInt()
                SkyziyouConfig.slayerHealthColor = SlayerColors.PRESETS[index].name
            },
        )

        // bottom row: restore the factory defaults | go back to the slayer settings
        addRenderableWidget(
            SkyButton(pageCX - 150, height - 30, 120, 20, Component.literal(I18n.t("common.reset"))) {
                SkyziyouConfig.slayerHealthSize = 100
                SkyziyouConfig.slayerHealthOffset = SkyziyouConfig.DEFAULT_SLAYER_OFFSET
                SkyziyouConfig.slayerHealthColor = "RED"
                rebuildWidgets()
            },
        )
        addRenderableWidget(
            SkyButton(pageCX - 20, height - 30, 170, 20, Component.literal(I18n.t("common.back"))) {
                //~ if < 26.2 'minecraft.gui.setScreen' -> 'minecraft.setScreen'
                minecraft.gui.setScreen(SlayerHealthScreen())
            },
        )
    }

    override fun drawBehind(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        val box = previewBox() ?: return
        val caption = I18n.t("slayer.adjust_preview")
        graphics.text(font, caption, pageCX - font.width(caption) / 2, box.y - 12, SkyTheme.TEXT_DIM, false)

        graphics.fill(box.x, box.y, box.x + box.w, box.y + box.h, 0x50000000.toInt())
        val border = SkyTheme.BTN_HOVER
        graphics.fill(box.x, box.y, box.x + box.w, box.y + 1, border)
        graphics.fill(box.x, box.y + box.h - 1, box.x + box.w, box.y + box.h, border)
        graphics.fill(box.x, box.y, box.x + 1, box.y + box.h, border)
        graphics.fill(box.x + box.w - 1, box.y, box.x + box.w, box.y + box.h, border)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
        val box = previewBox() ?: return

        val textHeight = SlayerHealthDisplay.textHeightBlocks()
        // the in-world scale is height/9 pixels per font pixel, so this is how wide it gets
        val textWidth = font.width(sampleText) * textHeight / 9.0
        val offset = SlayerHealthDisplay.textOffsetBlocks()

        // zombie is 2 blocks tall and 1 wide (arms included); the text hangs below its feet
        val heightBlocks = max(2.0, 2.0 + offset + textHeight)
        val widthBlocks = max(1.0, textWidth)
        val ppb = min(box.w * 0.9 / widthBlocks, box.h * 0.9 / heightBlocks).coerceIn(4.0, 48.0)

        val cx = box.x + box.w / 2
        val top = box.y + (box.h - heightBlocks * ppb) / 2.0
        val feet = top + 2.0 * ppb

        drawZombie(graphics, cx.toDouble(), top, ppb)

        // faint ground line under the feet, so the distance below them is readable
        graphics.fill(
            box.x + 10, feet.toInt(), box.x + box.w - 10, feet.toInt() + 1, 0x30FFFFFF,
        )

        // the real text: same size/position/colour the world renderer would use
        val scale = (textHeight * ppb / 9.0).toFloat()
        val color = SlayerColors.argb(SkyziyouConfig.slayerHealthColor)
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(cx.toFloat(), (feet + offset * ppb).toFloat())
        pose.scale(scale, scale)
        try {
            graphics.text(font, sampleText, -font.width(sampleText) / 2, 0, color, true)
        } finally {
            pose.popMatrix()
        }
    }

    /** Blocky front-view zombie: head, torso, arms and legs in block units, feet at [feet]. */
    private fun drawZombie(graphics: GuiGraphicsExtractor, cx: Double, top: Double, ppb: Double) {
        fun x(blocks: Double) = (cx + blocks * ppb).toInt()
        fun y(blocks: Double) = (top + blocks * ppb).toInt()

        // legs (0.25 wide each, 0.75 tall)
        graphics.fill(x(-0.25), y(1.25), x(0.0), y(2.0), pantsColor)
        graphics.fill(x(0.0), y(1.25), x(0.25), y(2.0), pantsColor)
        // torso (0.5 x 0.75)
        graphics.fill(x(-0.25), y(0.5), x(0.25), y(1.25), shirtColor)
        // arms (0.25 x 0.75, hanging straight down)
        graphics.fill(x(-0.5), y(0.5), x(-0.25), y(1.25), skinColor)
        graphics.fill(x(0.25), y(0.5), x(0.5), y(1.25), skinColor)
        // head (0.5 x 0.5) with two eyes
        graphics.fill(x(-0.25), y(0.0), x(0.25), y(0.5), skinColor)
        val eye = max(1.0, 0.09 * ppb)
        graphics.fill(x(-0.16), y(0.18), (x(-0.16) + eye).toInt(), (y(0.18) + eye).toInt(), eyeColor)
        graphics.fill(x(0.07), y(0.18), (x(0.07) + eye).toInt(), (y(0.18) + eye).toInt(), eyeColor)
    }

    /** Preview area between the sliders and the footer, or null when it does not fit. */
    private fun previewBox(): Box? {
        val w = pageW - 40
        val h = (height - 56) - previewTop
        if (w <= 0 || h <= 0) return null
        return Box(pageCX - w / 2, previewTop, w, h)
    }

    private data class Box(val x: Int, val y: Int, val w: Int, val h: Int)
}
