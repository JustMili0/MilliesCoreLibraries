package net.justmili.mcl.v1.lib.util.client

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.resources.model.ModelResourceLocation
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

@Environment(EnvType.CLIENT)
object Models {
    const val INVENTORY_VARIANT = "inventory"
    const val FRAME_MAP_TRUE = "map=true"
    const val FRAME_MAP_FALSE = "map=false"
    const val MISSING_VARIANT = "builtin/missing"

    @JvmStatic @JvmOverloads fun toModelId(namespace: String, path: String, variant: String = ""): ModelResourceLocation = ModelResourceLocation(namespace, path, variant)
    @JvmStatic @JvmOverloads fun toModelId(id: ResourceLocation, variant: String = ""): ModelResourceLocation = ModelResourceLocation(id, variant)
    @JvmStatic fun getModelId(block: Block): ResourceLocation = ModelLocationUtils.getModelLocation(block)
    @JvmStatic fun getModelId(block: Block, suffix: String): ResourceLocation = ModelLocationUtils.getModelLocation(block, suffix)
    @JvmStatic fun getModelId(item: Item): ResourceLocation = ModelLocationUtils.getModelLocation(item)
    @JvmStatic fun getModelId(item: Item, suffix: String): ResourceLocation = ModelLocationUtils.getModelLocation(item, suffix)
}