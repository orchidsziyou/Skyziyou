package com.skyziyou.features.slayer

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.TextColor

/**
 * Colour presets shared by the slayer health text and the target pointer.
 *
 * Names are stored in the config as the [ChatFormatting] name (e.g. "LIGHT_PURPLE"), which
 * keeps the file readable and lets the text use the style directly; the pointer converts
 * the same value to an ARGB int for its HUD quads.
 */
object SlayerColors {

    /** Click order of the settings buttons; black and the "reset" codes are left out. */
    val PRESETS: List<ChatFormatting> = listOf(
        ChatFormatting.RED,
        ChatFormatting.GOLD,
        ChatFormatting.YELLOW,
        ChatFormatting.GREEN,
        ChatFormatting.AQUA,
        ChatFormatting.BLUE,
        ChatFormatting.LIGHT_PURPLE,
        ChatFormatting.WHITE,
        ChatFormatting.DARK_RED,
        ChatFormatting.DARK_GREEN,
        ChatFormatting.DARK_AQUA,
        ChatFormatting.DARK_BLUE,
        ChatFormatting.DARK_PURPLE,
        ChatFormatting.GRAY,
    )

    /** Stored name -> formatting, falling back to red for unknown values. */
    fun format(name: String): ChatFormatting =
        PRESETS.firstOrNull { it.name == name } ?: ChatFormatting.RED

    /** Stored name -> opaque ARGB int, for HUD fill quads. */
    fun argb(name: String): Int {
        val rgb = TextColor.fromLegacyFormat(format(name))?.value ?: 0xFF5555
        return 0xFF000000.toInt() or rgb
    }

    /** Next preset name after [name], wrapping around. */
    fun next(name: String): String {
        val index = PRESETS.indexOfFirst { it.name == name }
        return PRESETS[(index + 1).mod(PRESETS.size)].name
    }
}
