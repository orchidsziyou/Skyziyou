package com.skyziyou.features.chat

import com.skyziyou.I18n
import com.skyziyou.Keys
import com.skyziyou.SkyziyouConfig
import com.skyziyou.features.alert.ScreenAlerts
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

/**
 * In-game hotkey that flips the whole Chat Rules feature on/off, for temporarily
 * silencing auto-commands (e.g. a dungeon auto-restart rule) without opening the
 * settings screen.
 *
 * Only [SkyziyouConfig.chatRulesEnabled] (the master switch) is toggled; the per-rule
 * on/off flags are never touched, so everything comes back exactly as it was.
 * Turning it off also drops actions that are still waiting out their delay, which is
 * handled by [ChatRulesFeature].
 *
 * Polled once per client tick with press-edge detection, so holding the key toggles
 * exactly once. Screens (chat box, config menu) never trigger it.
 */
object ChatRulesToggle {

    private val mc: Minecraft get() = Minecraft.getInstance()

    /** Pressed state last tick, for edge detection. */
    private var wasDown = false

    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register { onTick() }
    }

    private fun onTick() {
        val key = SkyziyouConfig.chatRulesToggleKey
        val holding = key != Keys.UNKNOWN && mc.player != null && Keys.isDown(key)
        val justPressed = holding && !wasDown
        wasDown = holding
        if (!justPressed) return
        // the edge is consumed above, so releasing the key inside a screen cannot fire later
        //~ if < 26.2 'mc.gui.screen()' -> 'mc.screen'
        if (mc.gui.screen() != null) return
        toggle()
    }

    private fun toggle() {
        val enabled = !SkyziyouConfig.chatRulesEnabled
        SkyziyouConfig.chatRulesEnabled = enabled
        val text = I18n.t(if (enabled) "chatrules.toggle_on" else "chatrules.toggle_off")
        // local chat line is always shown; the banner additionally appears when the
        // Screen Alerts master switch is on
        mc.player?.sendSystemMessage(Component.literal(text))
        ScreenAlerts.notifyExternal(text)
    }
}
