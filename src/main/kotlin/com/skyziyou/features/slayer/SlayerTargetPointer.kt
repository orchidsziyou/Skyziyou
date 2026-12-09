package com.skyziyou.features.slayer

import com.skyziyou.SkyziyouConfig
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Vector4f
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

/**
 * Points at the slayer boss [SlayerHealthDisplay] is drawing.
 *
 * A glowing outline or a beam only helps while the boss is on screen, and the boss often
 * ends up behind the player during the fight. So this is a HUD overlay instead of world
 * geometry: the boss is projected to screen space every frame and
 *
 *  - while it is on screen, a line runs from the crosshair to it;
 *  - when it is off screen or behind the camera, the direction is clamped to the screen edge
 *    and marked with a diamond.
 *
 * Drawn with plain [GuiGraphicsExtractor.fill]/text calls, so no render-pipeline setup and
 * no mixins; the camera matrices are captured from the level render event.
 */
object SlayerTargetPointer {

    private val id: Identifier = Identifier.fromNamespaceAndPath("skyziyou", "slayer_pointer")

    /** Space kept between the marker and the screen edge, in GUI pixels. */
    private const val MARGIN = 28

    /** Dashes per segment, to keep the polyline cheap. */
    private const val DASH_STEP = 6f

    private val mc: Minecraft get() = Minecraft.getInstance()

    /** Camera state captured during level rendering, used for the HUD projection. */
    private val projection = Matrix4f()
    private val viewRotation = Matrix4f()
    private var cameraPos = Vec3.ZERO
    private var cameraReady = false

    fun register() {
        LevelRenderEvents.COLLECT_SUBMITS.register { ctx ->
            val camera = ctx.levelState().cameraRenderState
            projection.set(camera.projectionMatrix)
            viewRotation.set(camera.viewRotationMatrix)
            cameraPos = camera.pos
            cameraReady = true
        }
        HudElementRegistry.addLast(id) { graphics, _ -> render(graphics) }
    }

    private fun render(g: GuiGraphicsExtractor) {
        if (!SkyziyouConfig.slayerPointerEnabled || !cameraReady) return
        val entity = SlayerHealthDisplay.targetEntity() ?: return

        val partial = mc.deltaTracker.getGameTimeDeltaPartialTick(true)
        val pos = entity.getPosition(partial)
        val color = SlayerColors.argb(SkyziyouConfig.slayerPointerColor)
        val width = mc.window.guiScaledWidth.toFloat()
        val height = mc.window.guiScaledHeight.toFloat()
        val centerX = width / 2f
        val centerY = height / 2f

        // camera space: the offset from the camera rotated into view space (camera looks down -Z)
        val offset = Vector4f(
            (pos.x - cameraPos.x).toFloat(),
            (pos.y + entity.bbHeight * 0.5 - cameraPos.y).toFloat(),
            (pos.z - cameraPos.z).toFloat(),
            1f,
        ).mul(viewRotation)

        val inFront = offset.z < -0.05f
        var screenX = 0f
        var screenY = 0f
        var projected = false
        if (inFront) {
            val clip = Vector4f(offset.x, offset.y, offset.z, 1f).mul(projection)
            if (clip.w > 0f) {
                val ndcX = clip.x / clip.w
                val ndcY = clip.y / clip.w
                screenX = (ndcX + 1f) / 2f * width
                screenY = (1f - ndcY) / 2f * height
                projected = true
            }
        }
        val onScreen = projected &&
            screenX >= MARGIN && screenX <= width - MARGIN &&
            screenY >= MARGIN && screenY <= height - MARGIN

        // direction of the target as seen from the screen centre; behind the camera the
        // projected point flips, so the raw view offset is used instead
        val dirX = if (projected) screenX - centerX else offset.x
        var dirY = if (projected) screenY - centerY else -offset.y
        // dead centre with no usable horizontal offset: point downwards so something is drawn
        if (abs(dirX) < 0.001f && abs(dirY) < 0.001f) dirY = 1f
        val length = hypot(dirX, dirY)
        val unitX = dirX / length
        val unitY = dirY / length

        val endX: Float
        val endY: Float
        if (onScreen) {
            endX = screenX
            endY = screenY
        } else {
            val maxX = centerX - MARGIN
            val maxY = centerY - MARGIN
            val scale = min(maxX / abs(unitX).coerceAtLeast(0.0001f), maxY / abs(unitY).coerceAtLeast(0.0001f))
            endX = centerX + unitX * scale
            endY = centerY + unitY * scale
        }

        if (SkyziyouConfig.slayerPointerLine) {
            drawSegment(g, centerX, centerY, endX, endY, color)
        }

        if (onScreen) {
            drawDiamond(g, endX, endY, 3, color)
        } else if (SkyziyouConfig.slayerPointerArrow) {
            drawDiamond(g, endX, endY, 4, color)
        }
    }

    /** Line drawn as small quads; fill() is axis aligned, so stepping is the simplest way. */
    private fun drawSegment(g: GuiGraphicsExtractor, x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
        val dx = x2 - x1
        val dy = y2 - y1
        val steps = (hypot(dx, dy) / DASH_STEP).toInt().coerceIn(1, 300)
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = x1 + dx * t
            val y = y1 + dy * t
            g.fill((x - 1f).toInt(), (y - 1f).toInt(), (x + 1f).toInt(), (y + 1f).toInt(), color)
        }
    }

    /** Small filled diamond marker. */
    private fun drawDiamond(g: GuiGraphicsExtractor, x: Float, y: Float, radius: Int, color: Int) {
        for (row in -radius..radius) {
            val half = radius - abs(row)
            g.fill(
                (x - half).toInt(),
                (y + row).toInt(),
                (x + half + 1).toInt(),
                (y + row + 1).toInt(),
                color,
            )
        }
    }
}
