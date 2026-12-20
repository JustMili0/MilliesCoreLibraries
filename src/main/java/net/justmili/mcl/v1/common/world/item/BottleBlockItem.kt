package net.justmili.mcl.v1.common.world.item

import net.justmili.mcl.v1.common.world.util.ItemUtil
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Items
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.block.Block

@Suppress("unused")
class BottleBlockItem(block: Block?, properties: Properties) : BlockItem(block, properties.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)) {

    override fun useOn(context: UseOnContext): InteractionResult {
        val result = super.useOn(context)
        if (!result.consumesAction()) return result

        val player = context.player
        if (player == null || player.abilities.instabuild) return result

        ItemUtil.useHeldWithResult(player, context.hand, Items.GLASS_BOTTLE)

        return result
    }
}
