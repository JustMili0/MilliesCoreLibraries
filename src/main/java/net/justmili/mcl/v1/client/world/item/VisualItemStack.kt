package net.justmili.mcl.v1.client.world.item

import net.justmili.mcl.v1.common.world.util.ItemUtil
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import java.util.function.Consumer

import net.minecraft.client.gui./*? if < 26.1 {*/GuiGraphics/*?} else {*//*GuiGraphicsExtractor as GuiGraphics*//*?}*/
//? if >= 26.1.2 {
/*import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponents
*///?}

/**
 * A more version-compatible {@code ItemStackTemplate} for rendering item sprites.
 *
 * @param data edits the rendered stack's data once when it is created. Can be {@code null}
 */
@Suppress("unused")
class VisualItemStack @JvmOverloads constructor(@get:JvmName("id") val id: ResourceLocation, private val data: Consumer<ItemUtil.CustomDataBuilder>? = null, private val count: Int = 1) {
    private var stack: ItemStack? = null

    private fun createItemStack(): ItemStack {
        stack?.let { return it }

        val item = BuiltInRegistries.ITEM./*? if >= 1.21.2 {*//*getValue*//*?} else {*/get/*?}*/(id)
        val created = ItemStack(/*? if >= 26.1 {*//*Holder.direct(item, DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 64).set(DataComponents.ITEM_MODEL, id).build())*//*?} else {*/item/*?}*/, count/*? if >= 26.1.2 {*//*, DataComponentPatch.EMPTY*//*?}*/)

        data?.accept(ItemUtil.customDataOf(created))
        stack = created
        return created
    }

    fun render(graphics: GuiGraphics, x: Int, y: Int) {
        graphics/*? if < 26.1 {*/.renderItem/*?} else {*//*item*//*?}*/(createItemStack(), x, y, 0)
    }
}