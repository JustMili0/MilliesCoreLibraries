package net.justmili.mcl.v1.lib.util.common

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3
import java.util.function.Consumer

/**
 * Shorthand helpers for blocks.
 */
object BlockUtil {

    /**
     * Breaks block at [pos]. Loot table drops, experience, particles/break sound, tool wear and correct tool requirement can be configured.
     *
     * @param player             the player that breaks the block. Use `null` for no one. Only needed for tool wear stat rewards
     * @param tool               the tool the block is broken with. Defaults to the player's main hand item
     * @param replacement        what is left behind. Defaults to the block's fluid, or air
     * @param drops              what to do with the drops instead of just dropping them where the block was
     * @param updateFlags        the flags for placing [replacement], see [Block.UPDATE_ALL]
     * @param requireCorrectTool whether to refuse blocks that [tool] is not the correct tool for
     * @param destroyUnbreakable whether to also break blocks with destroy speed less than 0 (unbreakable)
     * @param damageTool         whether to wear down [tool]. Ignored without a [player]
     * @param breakEffects       whether to play the block's break sound and show break particles
     * @param experience         whether the block should drop experience after breaking if it can
     * @return `true` if the block was broken
     */
    @JvmStatic
    @JvmOverloads
    fun destroy(
        level: ServerLevel,
        player: ServerPlayer? = null,
        tool: ItemStack = player?.mainHandItem ?: ItemStack.EMPTY,
        state: BlockState,
        replacement: BlockState = state.fluidState.createLegacyBlock(),
        pos: BlockPos,
        drops: Consumer<List<ItemStack>>? = null,
        updateFlags: Int = Block.UPDATE_ALL,
        requireCorrectTool: Boolean = false,
        destroyUnbreakable: Boolean = false,
        damageTool: Boolean = true,
        breakEffects: Boolean = true,
        experience: Boolean = true
    ): Boolean {
        if (state.isAir || (!destroyUnbreakable && state.getDestroySpeed(level, pos) < 0)) return false
        if (requireCorrectTool && state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) return false

        val blockEntity = level.getBlockEntity(pos)
        if (drops == null) {
            Block.dropResources(state, level, pos, blockEntity, player, tool)
        } else {
            drops.accept(Block.getDrops(state, level, pos, blockEntity, player, tool))
        }
        state.spawnAfterBreak(level, pos, tool, experience)
        if (breakEffects) level.levelEvent(2001, pos, Block.getId(state))

        level.setBlock(pos, replacement, updateFlags)
        if (player != null) {
            if (damageTool) tool.mineBlock(level, state, pos, player) else player.awardStat(Stats.ITEM_USED.get(tool.item))
            player.awardStat(Stats.BLOCK_MINED.get(state.block))
        }
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state))
        return true
    }

    @JvmStatic
    @JvmOverloads
    fun setAir(level: Level, pos: BlockPos, updateFlags: Int = Block.UPDATE_ALL) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), updateFlags)
    }

    @JvmStatic
    @JvmOverloads
    fun setAir(level: Level, x: Int, y: Int, z: Int, updateFlags: Int = Block.UPDATE_ALL) {
        level.setBlock(BlockPos.containing(x.toDouble(), y.toDouble(), z.toDouble()), Blocks.AIR.defaultBlockState(), updateFlags)
    }

    @JvmStatic
    @JvmOverloads
    fun setAir(level: Level, pos: Vec3, updateFlags: Int = Block.UPDATE_ALL) {
        level.setBlock(BlockPos.containing(pos.x, pos.y, pos.z), Blocks.AIR.defaultBlockState(), updateFlags)
    }
}