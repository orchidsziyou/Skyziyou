package com.skyziyou

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.Minecraft

/**
 * Key codes and input polling shared by the wheel and the custom shortcuts.
 *
 * Minecraft 26.3 removed LWJGL from its compile classpath, so the numeric constants
 * (identical to the old GLFW values) live here instead of `org.lwjgl.glfw.GLFW`.
 *
 * Everything stored in the config stays in the GLFW numbering on every version:
 * 26.3 switched keyboard input from GLFW to SDL, where `KeyEvent.key()` and
 * `InputConstants.isKeyDown(int)` work on SDL scancodes (A = 4, F10 = 67) while the
 * config holds GLFW key codes (A = 65, F10 = 299). [fromRawKey] / [toRawKey] translate
 * at the two boundaries — capturing a binding and polling it — so one config file
 * stays valid across all three versions.
 */
object Keys {

    /** Stored value meaning "no key bound". */
    const val UNKNOWN = -1

    /** GLFW key code of ESCAPE, used to cancel a key-binding capture. */
    const val ESCAPE = 256

    /** Action codes delivered by the input handler. */
    const val PRESS = 1
    const val RELEASE = 0

    /** Mouse buttons as stored in the config (0-7 are reserved for them). */
    const val MOUSE_LEFT = 0
    const val MOUSE_RIGHT = 1

    /**
     * Minecraft 26.3 switched window input from GLFW to SDL, so mouse buttons arrive as
     * SDL codes (1 = left, 2 = middle, 3 = right, 4+ side buttons) instead of the GLFW
     * numbering stored in the config (0 = left, 1 = right, 2 = middle, 3+ side buttons).
     */
    //~ if >= 26.3 'private const val SDL_MOUSE = false' -> 'private const val SDL_MOUSE = true'
    private const val SDL_MOUSE = false

    /** Same switch for the keyboard: 26.3 delivers SDL scancodes instead of GLFW key codes. */
    //~ if >= 26.3 'private const val SDL_KEYBOARD = false' -> 'private const val SDL_KEYBOARD = true'
    private const val SDL_KEYBOARD = false

    /**
     * GLFW key code -> SDL scancode. Both sides are positional (independent of the
     * keyboard layout), so this is a fixed table; only the common keys are listed and
     * anything missing is passed through unchanged.
     */
    private val GLFW_TO_SDL: Map<Int, Int> = buildMap {
        for (i in 0..25) put(65 + i, 4 + i)          // A-Z
        for (i in 0..8) put(49 + i, 30 + i)          // 1-9
        put(48, 39)                                  // 0
        for (i in 0..11) put(290 + i, 58 + i)        // F1-F12
        for (i in 0..11) put(302 + i, 104 + i)       // F13-F24
        put(320, 98)                                 // keypad 0
        for (i in 1..9) put(320 + i, 88 + i)         // keypad 1-9
        put(32, 44)                                  // space
        put(39, 52)                                  // apostrophe
        put(44, 54)                                  // comma
        put(45, 45)                                  // minus
        put(46, 55)                                  // period
        put(47, 56)                                  // slash
        put(59, 51)                                  // semicolon
        put(61, 46)                                  // equal
        put(91, 47)                                  // left bracket
        put(92, 49)                                  // backslash
        put(93, 48)                                  // right bracket
        put(96, 53)                                  // grave accent
        put(161, 100)                                // world 1 (ISO key next to left shift)
        put(162, 50)                                 // world 2 (ISO key next to enter)
        put(256, 41)                                 // escape
        put(257, 40)                                 // enter
        put(258, 43)                                 // tab
        put(259, 42)                                 // backspace
        put(260, 73)                                 // insert
        put(261, 76)                                 // delete
        put(262, 79)                                 // right arrow
        put(263, 80)                                 // left arrow
        put(264, 81)                                 // down arrow
        put(265, 82)                                 // up arrow
        put(266, 75)                                 // page up
        put(267, 78)                                 // page down
        put(268, 74)                                 // home
        put(269, 77)                                 // end
        put(280, 57)                                 // caps lock
        put(281, 71)                                 // scroll lock
        put(282, 83)                                 // num lock
        put(283, 70)                                 // print screen
        put(284, 72)                                 // pause
        put(330, 220)                                // keypad decimal
        put(331, 84)                                 // keypad divide
        put(332, 85)                                 // keypad multiply
        put(333, 86)                                 // keypad subtract
        put(334, 87)                                 // keypad add
        put(335, 88)                                 // keypad enter
        put(336, 103)                                // keypad equal
        put(340, 225)                                // left shift
        put(341, 224)                                // left control
        put(342, 226)                                // left alt
        put(343, 227)                                // left super
        put(344, 229)                                // right shift
        put(345, 228)                                // right control
        put(346, 230)                                // right alt
        put(347, 231)                                // right super
        put(348, 118)                                // menu
    }

    private val SDL_TO_GLFW: Map<Int, Int> =
        GLFW_TO_SDL.entries.associate { (glfw, sdl) -> sdl to glfw }

    /** Converts a mouse button as delivered by the game into the stored (GLFW) numbering. */
    fun fromRawMouse(button: Int): Int {
        if (!SDL_MOUSE) return button
        return when (button) {
            1 -> MOUSE_LEFT
            2 -> 2                    // middle
            3 -> MOUSE_RIGHT
            else -> if (button > 3) button - 1 else button
        }
    }

    /** Converts a stored (GLFW) mouse button back to the raw numbering of this version. */
    fun toRawMouse(button: Int): Int {
        if (!SDL_MOUSE) return button
        return when (button) {
            MOUSE_LEFT -> 1
            MOUSE_RIGHT -> 3
            2 -> 2
            else -> button + 1
        }
    }

    /**
     * Converts a keyboard key as delivered by the game into the stored (GLFW) numbering.
     * Call this on every `KeyEvent.key()` before saving it to the config.
     */
    fun fromRawKey(key: Int): Int {
        if (!SDL_KEYBOARD || key == UNKNOWN) return key
        return SDL_TO_GLFW[key] ?: key
    }

    /** Converts a stored (GLFW) key code back to the raw numbering of this version. */
    fun toRawKey(key: Int): Int {
        if (!SDL_KEYBOARD || key == UNKNOWN) return key
        return GLFW_TO_SDL[key] ?: key
    }

    private val mc: Minecraft get() = Minecraft.getInstance()

    /** True while [key] is held down; 0-7 are mouse buttons, anything else a key code. */
    fun isDown(key: Int): Boolean {
        if (key == UNKNOWN) return false
        if (key in 0..7) return WheelState.isMouseButtonDown(key)
        // 26.3 dropped the Window parameter from the polling helper
        //~ if >= 26.3 'InputConstants.isKeyDown(mc.window, toRawKey(key))' -> 'InputConstants.isKeyDown(toRawKey(key))'
        return InputConstants.isKeyDown(mc.window, toRawKey(key))
    }

    /** Human readable name of a stored key code, or null when it is unbound. */
    fun displayNameOrNull(key: Int): String? {
        if (key == UNKNOWN) return null
        //~ if >= 26.3 'InputConstants.Type.KEYSYM' -> 'InputConstants.Type.KEYBOARD'
        val type = if (key in 0..7) InputConstants.Type.MOUSE else InputConstants.Type.KEYSYM
        val code = if (key in 0..7) toRawMouse(key) else toRawKey(key)
        return type.getOrCreate(code).displayName.string
    }
}
