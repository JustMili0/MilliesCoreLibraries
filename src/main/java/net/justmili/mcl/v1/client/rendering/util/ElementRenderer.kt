package net.justmili.mcl.v1.client.rendering.util

import net.justmili.mcl.v1.client.util.GameUtil.font
import net.justmili.mcl.v1.client.world.item.VisualItemStack
import net.justmili.mcl.v1.common.util.Maths
import net.justmili.mcl.v1.common.world.util.ItemUtil
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import java.util.function.Consumer


/**
 * Shorthand helpers for rendering text, sprites and other UI and GUI elements on screen.
 */
@Suppress("unused")
object ElementRenderer {

    @JvmStatic
    @JvmOverloads
    fun drawText(graphics: GuiGraphics, text: String, size: Int = 8, x: Int, y: Int, color: Int): Boolean {
        if (text.isEmpty()) return false

        // Get proper scale
        val scale = Maths.max(1, Maths.round(Maths.max(2, size / 2 * 2) / font.lineHeight.toDouble())).toFloat()

        // Render
        val pose = graphics.pose()
        pose.pushPose()
        pose.translate(x.toFloat(), y.toFloat(), 0f)
        pose.scale(scale, scale, 1f)
        graphics.drawString(font, text, 0, 0, color, true)
        pose.popPose()
        return true
    }

    @JvmStatic
    fun drawItem(graphics: GuiGraphics, id: ResourceLocation, data: Consumer<ItemUtil.CustomDataBuilder>, count: Int, x: Int, y: Int): Boolean {
        val sprite = VisualItemStack(id, data, count)
        sprite.render(graphics, x, y)
        return true
    }

    // TODO: Add drawSprite, as well as flipping sprites and sprite rows or whatever. Pretty much the thing done in Left Forgotten for HUD modification
}
