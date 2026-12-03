package com.skyziyou.features.slayer

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Component

/**
 * World-space text: one short line, billboarded to face the camera like a vanilla name
 * tag, submitted through Fabric's `LevelRenderEvents.COLLECT_SUBMITS` context.
 *
 * `submitText` takes a `FormattedCharSequence`, which does not interpret legacy "§c"
 * colour codes, so callers must pass a [Component] with real styles.
 */
object WorldText {

    /** Height of one font line in GUI pixels, used to derive the world-space scale. */
    private const val LINE_PIXELS = 9.0

    /** Fully lit, so labels stay readable in caves and at night. */
    private const val FULL_BRIGHT = 0xF000F0

    /**
     * Draws [text] at the world position [x]/[y]/[z], centred horizontally. [height] is
     * the size of one text line in blocks. The anchor is the top edge used by vanilla
     * name tags, so callers should place it above the entity and add the line height.
     */
    fun draw(
        ctx: LevelRenderContext,
        x: Double,
        y: Double,
        z: Double,
        text: Component,
        height: Double,
    ) {
        val mc = Minecraft.getInstance()
        val camera = ctx.levelState().cameraRenderState
        val scale = (height / LINE_PIXELS).toFloat()
        val font = mc.font
        val matrices = ctx.poseStack()
        matrices.pushPose()
        // the pose stack handed to COLLECT_SUBMITS is already camera-relative
        matrices.translate(
            (x - camera.pos.x).toFloat(),
            (y - camera.pos.y).toFloat(),
            (z - camera.pos.z).toFloat(),
        )
        //~ if >= 26.3 'matrices.mulPose(camera.orientation)' -> 'matrices.rotate(camera.orientation)'
        matrices.mulPose(camera.orientation)
        matrices.scale(scale, -scale, scale)
        ctx.submitNodeCollector().submitText(
            matrices,
            -(font.width(text) / 2f),
            0f,
            text.visualOrderText,
            true,
            Font.DisplayMode.SEE_THROUGH,
            FULL_BRIGHT,
            -1,
            0,
            0,
        )
        matrices.popPose()
    }
}
