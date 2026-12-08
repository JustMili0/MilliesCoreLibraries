package net.justmili.mcl.v1.lib.util.client.datagen

import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.ModelTemplates
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

@Suppress("unused")
class ItemAssetDatagen(private val modelGenerators: ItemModelGenerators) {

    // Utils
    fun flatItem(item: Item) {
        modelGenerators.generateFlatItem(item, ModelTemplates.FLAT_ITEM)
    }

    fun flatBlockItem(block: Block) {
        modelGenerators.generateFlatItem(block.asItem(), ModelTemplates.FLAT_ITEM)
    }
}
