package net.justmili.mcl.v1.lib.util.client

import net.minecraft.client.resources.model.ModelResourceLocation
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

object Models {
    // TODO: double-check if all of these actually exist
    const val INVENTORY_VARIANT = "inventory"
    const val ITEM_FRAME_MAP_TRUE = "map=true"
    const val ITEM_FRAME_MAP_FALSE = "map=false"
    const val MISSING_VARIANT = "builtin/missing"
    const val NO_VARIANT = ""

    @JvmStatic fun toModelId(namespace: String, path: String, variant: String): ModelResourceLocation = ModelResourceLocation(namespace, path, variant)
    @JvmStatic fun toModelId(id: ResourceLocation, variant: String): ModelResourceLocation = ModelResourceLocation(id, variant)
    @JvmStatic fun getModelId(block: Block): ResourceLocation = ModelLocationUtils.getModelLocation(block)
    @JvmStatic fun getModelId(block: Block, suffix: String): ResourceLocation = ModelLocationUtils.getModelLocation(block, suffix)
    @JvmStatic fun getModelId(item: Item): ResourceLocation = ModelLocationUtils.getModelLocation(item)
    @JvmStatic fun getModelId(item: Item, suffix: String): ResourceLocation = ModelLocationUtils.getModelLocation(item, suffix)
}
