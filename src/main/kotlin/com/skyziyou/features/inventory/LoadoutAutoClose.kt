package com.skyziyou.features.inventory

import com.skyziyou.SkyziyouConfig
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import kotlin.math.roundToInt

/**
 * Closes SkyBlock's Loadouts menu right after a loadout was equipped, so switching
 * loadouts does not cost an extra Esc every time.
 *
 * The trigger is the server's own confirmation ("You equipped ...!"), not the click:
 * the loadout menu does not reliably expose the loadout icon in the clicked slot on
 * the client, so reading the clicked item's lore silently never matches. The chat line
 * is authoritative, and the menu title is checked again so only that page is closed.
 */
object LoadoutAutoClose {

    /** Menus are titled "Loadouts" or "(1/3) Loadouts" depending on the page. */
    private val TITLE = Regex("loadouts", RegexOption.IGNORE_CASE)

    /** SkyBlock's confirmation for an equipped loadout, e.g. "You equipped fishing!". */
    private const val EQUIPPED = "You equipped"

    /** Adjustable fixed delay bounds/steps in ms; the settings slider offers the same values. */
    const val MIN_DELAY_MS = 100
    const val MAX_DELAY_MS = 1000
    const val DELAY_STEP_MS = 50

    /** Random mode picks a tick count inside this inclusive range on every close. */
    const val RANDOM_MIN_TICKS = 1
    const val RANDOM_MAX_TICKS = 20

    private var ticksLeft = 0
    private var pending: Screen? = null

    fun register() {
        ClientReceiveMessageEvents.GAME.register { message, overlay ->
            if (!overlay) onChat(message.string)
        }
        ClientTickEvents.END_CLIENT_TICK.register { onTick() }
    }

    /** Arms the close timer when a loadout equip is confirmed while the menu is open. */
    private fun onChat(message: String) {
        if (!SkyziyouConfig.loadoutAutoClose) return
        if (!message.trim().startsWith(EQUIPPED, ignoreCase = true)) return
        val screen = Minecraft.getInstance().gui.screen() ?: return
        if (!TITLE.containsMatchIn(screen.title.string)) return
        pending = screen
        ticksLeft = delayTicks()
    }

    /** Configured delay in ticks (1 tick = 50 ms); at least one tick so the flag never skips. */
    private fun delayTicks(): Int {
        if (SkyziyouConfig.loadoutRandomDelay) {
            val low = SkyziyouConfig.loadoutRandomDelayMinTicks.coerceIn(RANDOM_MIN_TICKS, RANDOM_MAX_TICKS)
            val high = SkyziyouConfig.loadoutRandomDelayMaxTicks.coerceIn(low, RANDOM_MAX_TICKS)
            return kotlin.random.Random.nextInt(low, high + 1)
        }
        val ms = SkyziyouConfig.loadoutCloseDelayMs.coerceIn(MIN_DELAY_MS, MAX_DELAY_MS)
        return (ms / 50.0).roundToInt().coerceAtLeast(1)
    }

    private fun onTick() {
        if (ticksLeft <= 0) return
        if (--ticksLeft > 0) return
        val target = pending
        pending = null
        val mc = Minecraft.getInstance()
        // the player may have closed the menu (or opened another one) in the meantime
        if (target != null && mc.gui.screen() === target) {
            //~ if < 26.2 'mc.gui.setScreen' -> 'mc.setScreen'
            mc.gui.setScreen(null)
        }
    }
}
