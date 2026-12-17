package com.skyziyou

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

/**
 * Palette and custom widgets for the SkyHanni-style config UI: a flat dark theme,
 * green check / red cross toggles and left category sidebar. Everything is drawn
 * with [GuiGraphicsExtractor] primitives, so the look is identical on 26.1/26.2.
 */
object SkyTheme {
    const val SIDEBAR_W = 120

    /** Full-screen dim behind the menu (the world stays faintly visible, like SkyHanni). */
    const val BG = 0xC0101014.toInt()

    /** Slightly lighter panel for the left category sidebar. */
    const val SIDEBAR_BG = 0xF21B1B21.toInt()

    const val ROW_BG = 0xFF2A2A33.toInt()
    const val ROW_HOVER = 0xFF383845.toInt()
    const val BTN_BG = 0xFF34343F.toInt()
    const val BTN_HOVER = 0xFF474757.toInt()
    const val DANGER_BG = 0xFF5A2828.toInt()
    const val DANGER_HOVER = 0xFF743434.toInt()
    const val TAB_HOVER = 0xFF2E2E38.toInt()
    const val TEXT = 0xFFE8E8EE.toInt()
    const val TEXT_DIM = 0xFF9A9AA8.toInt()
    const val GREEN = 0xFF4CD964.toInt()
    const val RED = 0xFFFF5A52.toInt()
}

/**
 * Flat dark button replacing the vanilla grey [Button]. [style] selects the colour
 * scheme (normal / red delete / sidebar tab); [accent] draws the green edge of the
 * currently active sidebar tab. Labels may contain § colour codes.
 */
open class SkyButton(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
    message: Component,
    private val style: Style = Style.NORMAL,
    private val accent: Boolean = false,
    onPress: Button.OnPress,
) : Button(x, y, width, height, message, onPress, DEFAULT_NARRATION) {

    enum class Style { NORMAL, DANGER, TAB }

    override fun extractContents(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
    ) {
        if (!visible) return
        val hover = active && isHoveredOrFocused
        val bg = when {
            !active -> SkyTheme.ROW_BG
            style == Style.DANGER -> if (hover) SkyTheme.DANGER_HOVER else SkyTheme.DANGER_BG
            style == Style.TAB -> if (hover) SkyTheme.TAB_HOVER else 0
            else -> if (hover) SkyTheme.BTN_HOVER else SkyTheme.BTN_BG
        }
        if (bg != 0) graphics.fill(x, y, x + width, y + height, bg)
        if (accent) graphics.fill(x, y, x + 2, y + height, SkyTheme.GREEN)
        val textColor = if (active) SkyTheme.TEXT else SkyTheme.TEXT_DIM
        graphics.centeredText(
            Minecraft.getInstance().font,
            message,
            x + width / 2,
            y + (height - 8) / 2,
            textColor,
        )
    }
}

/**
 * SkyHanni-style toggle: label on the left and a green ✓ / red ✕ on the right.
 * With an empty label it collapses to a compact check/cross box for list rows.
 */
class SkyToggle(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
    private val label: String,
    initial: Boolean,
    private val onChange: (Boolean) -> Unit,
) : Button(
    x,
    y,
    width,
    height,
    Component.empty(),
    Button.OnPress { btn -> (btn as SkyToggle).onClick() },
    DEFAULT_NARRATION,
) {
    var value: Boolean = initial
        private set

    private fun onClick() {
        value = !value
        onChange(value)
    }

    override fun extractContents(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
    ) {
        if (!visible) return
        val hover = active && isHoveredOrFocused
        graphics.fill(x, y, x + width, y + height, if (hover) SkyTheme.ROW_HOVER else SkyTheme.ROW_BG)
        val font = Minecraft.getInstance().font
        if (label.isNotEmpty()) {
            graphics.text(font, Component.literal(label), x + 6, y + (height - 8) / 2, SkyTheme.TEXT, false)
        }
        val glyph = if (value) "§a✓" else "§c✕"
        val glyphX = if (label.isEmpty()) x + width / 2 else x + width - 12
        graphics.centeredText(font, Component.literal(glyph), glyphX, y + (height - 8) / 2, -1)
    }
}

/**
 * Flat dark slider for the detailed appearance pages: vanilla drag/click handling is
 * kept, only the track, knob and label are drawn by hand. [label] is re-read on every
 * value change, so readouts and live previews follow the drag; [swatch] paints a colour
 * chip at the left edge for colour sliders.
 */
class SkySlider(
    x: Int,
    y: Int,
    width: Int,
    private val label: () -> String,
    initial: Float,
    private val swatch: (() -> Int)? = null,
    private val onChange: (Float) -> Unit,
) : AbstractSliderButton(x, y, width, 20, Component.empty(), initial.coerceIn(0f, 1f).toDouble()) {

    init {
        updateMessage()
    }

    override fun updateMessage() {
        setMessage(Component.literal(label()))
    }

    override fun applyValue() {
        onChange(value.toFloat())
    }

    override fun extractWidgetRenderState(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
    ) {
        graphics.fill(x, y, x + width, y + height, SkyTheme.BTN_BG)
        swatch?.let { graphics.fill(x + 5, y + 5, x + 13, y + height - 5, it()) }
        val knobCenter = x + 4 + (value * (width - 8)).toInt()
        graphics.fill(
            knobCenter - 4, y + 1, knobCenter + 4, y + height - 1,
            if (active && isHoveredOrFocused) SkyTheme.ROW_HOVER else SkyTheme.BTN_HOVER,
        )
        graphics.centeredText(
            Minecraft.getInstance().font,
            message,
            x + width / 2,
            y + (height - 8) / 2,
            if (active) SkyTheme.TEXT else SkyTheme.TEXT_DIM,
        )
    }
}

/**
 * Dual-handle integer range slider: one track with two draggable knobs selecting an
 * inclusive [minValue]..[maxValue] range. The low knob cannot pass the high one.
 * [label] is re-read with the current bounds on every render; [onChange] receives the
 * new pair whenever a drag moves a knob.
 */
class SkyRangeSlider(
    x: Int,
    y: Int,
    width: Int,
    private val minValue: Int,
    private val maxValue: Int,
    initialLow: Int,
    initialHigh: Int,
    private val label: (Int, Int) -> String,
    private val onChange: (Int, Int) -> Unit,
) : AbstractWidget(x, y, width, 20, Component.empty()) {

    private enum class Handle { LOW, HIGH }

    private var low = initialLow.coerceIn(minValue, maxValue)
    private var high = initialHigh.coerceIn(low, maxValue)
    private var dragging: Handle? = null

    override fun onClick(event: MouseButtonEvent, doubleClick: Boolean) {
        dragging = nearestHandle(event.x())
        setFromMouse(event.x())
    }

    override fun onDrag(event: MouseButtonEvent, dragX: Double, dragY: Double) {
        if (dragging != null) setFromMouse(event.x())
    }

    override fun onRelease(event: MouseButtonEvent) {
        dragging = null
    }

    /** Picks the knob closest to the mouse; ties go to the low knob. */
    private fun nearestHandle(mouseX: Double): Handle {
        val lowDist = kotlin.math.abs(mouseX - knobX(low))
        val highDist = kotlin.math.abs(mouseX - knobX(high))
        return if (lowDist <= highDist) Handle.LOW else Handle.HIGH
    }

    /** Moves the dragged knob to the value under the mouse, clamping against the other knob. */
    private fun setFromMouse(mouseX: Double) {
        val steps = maxValue - minValue
        if (steps <= 0) return
        val ratio = ((mouseX - (x + 4)) / (width - 8)).coerceIn(0.0, 1.0)
        val value = minValue + kotlin.math.round(ratio * steps).toInt()
        when (dragging) {
            Handle.LOW -> low = value.coerceIn(minValue, high)
            Handle.HIGH -> high = value.coerceIn(low, maxValue)
            null -> return
        }
        onChange(low, high)
    }

    private fun knobX(value: Int): Int {
        val steps = (maxValue - minValue).coerceAtLeast(1)
        return x + 4 + ((value - minValue).toDouble() / steps * (width - 8)).toInt()
    }

    override fun extractWidgetRenderState(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
    ) {
        graphics.fill(x, y, x + width, y + height, SkyTheme.BTN_BG)
        val trackTop = y + height / 2 - 3
        val trackBottom = y + height / 2 + 3
        graphics.fill(x + 4, trackTop, x + width - 4, trackBottom, SkyTheme.ROW_BG)
        val lowX = knobX(low)
        val highX = knobX(high)
        graphics.fill(
            lowX, trackTop, highX, trackBottom,
            if (active) 0xFF3F7A4E.toInt() else SkyTheme.ROW_HOVER,
        )
        val knobColor = if (active && (isHoveredOrFocused || dragging != null)) {
            SkyTheme.TEXT
        } else {
            SkyTheme.BTN_HOVER
        }
        graphics.fill(lowX - 4, y + 1, lowX + 4, y + height - 1, knobColor)
        graphics.fill(highX - 4, y + 1, highX + 4, y + height - 1, knobColor)
        graphics.centeredText(
            Minecraft.getInstance().font,
            Component.literal(label(low, high)),
            x + width / 2,
            y + (height - 8) / 2,
            if (active) SkyTheme.TEXT else SkyTheme.TEXT_DIM,
        )
    }

    override fun updateWidgetNarration(output: NarrationElementOutput) {
        defaultButtonNarrationText(output)
    }
}
