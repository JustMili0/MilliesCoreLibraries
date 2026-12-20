package net.justmili.mcl.v1.client.resources.util

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.justmili.mcl.v1.client.util.GameUtil
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.client.resources.model.ModelResourceLocation
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

@Suppress("UNUSED")
@Environment(EnvType.CLIENT)
object Models {
    const val INVENTORY_VARIANT = "inventory"
    const val FRAME_MAP_TRUE = "map=true"
    const val FRAME_MAP_FALSE = "map=false"
    const val MISSING_VARIANT = "builtin/missing"

    @JvmStatic @JvmOverloads fun toModelId(namespace: String, path: String, variant: String = ""): ModelResourceLocation = ModelResourceLocation(namespace, path, variant)
    @JvmStatic @JvmOverloads fun toModelId(id: ResourceLocation, variant: String = ""): ModelResourceLocation = ModelResourceLocation(id, variant)

    @JvmStatic @JvmOverloads fun getModelById(id: ModelResourceLocation, fallback: BakedModel? = null): BakedModel? {
        val manager = GameUtil.modelManager
        val model = manager.getModel(id)
        return if (model === manager.missingModel) fallback else model
    }

    @JvmStatic fun getId(block: Block): ResourceLocation = ModelLocationUtils.getModelLocation(block)
    @JvmStatic fun getId(block: Block, suffix: String): ResourceLocation = ModelLocationUtils.getModelLocation(block, suffix)
    @JvmStatic fun getId(item: Item): ResourceLocation = ModelLocationUtils.getModelLocation(item)
    @JvmStatic fun getId(item: Item, suffix: String): ResourceLocation = ModelLocationUtils.getModelLocation(item, suffix)
}