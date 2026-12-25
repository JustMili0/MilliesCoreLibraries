//? if < 26.2 {
package net.justmili.mcl.v1.common.reference

import net.justmili.mcl.v1.common.resources.util.IdUtil.parse
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

/**
 * Backport of 26.2's `BlockItemId` record class. Replaced with the original in 26.2 and later.
 */
@JvmRecord
data class BlockItemId(val block: ResourceKey<Block>, val item: ResourceKey<Item>) {

    companion object {
        @JvmStatic fun create(blockId: ResourceLocation, itemId: ResourceLocation): BlockItemId = BlockItemId(ResourceKey.create(Registries.BLOCK, blockId), ResourceKey.create(Registries.ITEM, itemId))
        @JvmStatic fun create(blockName: String, itemName: String): BlockItemId = create(parse(blockName), parse(itemName))
        @JvmStatic fun create(name: String): BlockItemId {
            val id = parse(name)
            return create(id, id)
        }
    }
}
//?}