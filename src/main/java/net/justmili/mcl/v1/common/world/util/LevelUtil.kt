package net.justmili.mcl.v1.common.world.util

import com.mojang.datafixers.util.Pair
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.tags.TagKey
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.levelgen.Heightmap
import java.util.function.Consumer
import java.util.function.Predicate

/**
 * Shorthand helpers for worlds.
 */
@Suppress("UNUSED")
object LevelUtil {

    /**
     * Finds the closest biome that matches [biomeTest], searching outward from [origin].
     *
     * @param level          target level
     * @param origin         search origin position
     * @param biomeTest      match predicate for biome to search for
     * @param radius         max search radius from origin. Defaults to `6400`
     * @param horizontalStep block distance between sampled horizontal positions. Defaults to `32`
     * @param verticalStep   block distance between sampled vertical positions. Defaults to `64`
     *
     * @return position and biome of the closest match, `null` if none is found within [radius]
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, biomeTest: Predicate<Holder<Biome>>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? =
        level.findClosestBiome3d(biomeTest, origin, radius, horizontalStep, verticalStep)

    /**
     * Finds the closest biome that matches [key], searching outward from [origin]. See [getClosestBiome] with a predicate.
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, key: ResourceKey<Biome>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? =
        getClosestBiome(level, origin, { it.`is`(key) }, radius, horizontalStep, verticalStep)

    /**
     * Finds the closest biome that matches [tag], searching outward from [origin]. See [getClosestBiome] with a predicate.
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, tag: TagKey<Biome>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? =
        getClosestBiome(level, origin, { it.`is`(tag) }, radius, horizontalStep, verticalStep)

    /**
     * Finds the first Y coordinate that is unobstructed with enough space for a player.
     */
    @JvmStatic
    fun Level.getUnobstructedGround(x: Int, z: Int): BlockPos {
        if (!dimensionType().hasCeiling()) return BlockPos(x, getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z)
        val pos = BlockPos.MutableBlockPos(x, 0, z)
        val bottom = minBuildHeight + 1
        var y = minBuildHeight + dimensionType().logicalHeight() - 1

        while (y >= bottom) {
            pos.y = y - 1
            val floor = getBlockState(pos)
            if (floor.fluidState.isEmpty && floor.isFaceSturdy(this, pos, Direction.UP)) {
                pos.y = y
                val feet = getBlockState(pos)
                pos.y = y + 1
                val head = getBlockState(pos)
                if (feet.getCollisionShape(this, pos.setY(y)).isEmpty && feet.fluidState.isEmpty
                    && head.getCollisionShape(this, pos.setY(y + 1)).isEmpty && head.fluidState.isEmpty) return BlockPos(x, y, z)
            }
            y--
        }

        return BlockPos(x, getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z)
    }

    /**
     * Finds the first Y coordinate that is unobstructed with enough space for a player.
     */
    @JvmStatic
    fun ServerPlayer.getUnobstructedGround(x: Int, z: Int): BlockPos = level().getUnobstructedGround(x, z)

    /**
     * Breaks block at [pos] with configurable loot table, experience, particles/sound effects, tool damage and correct tool requirement.
     *
     * @param player             player breaking the block. Use `null` for no one or to skips stats and tool wear
     * @param tool               tool used to break the block. Defaults to an empty stack
     * @param state              block to destroy
     * @param nextState          what [state] is replaced with after breaking.
     * @param drops              what to do with the drops instead of just dropping them where the block was
     * @param updateFlags        neighbor update flags for placing [nextState], see [Block.UPDATE_ALL]
     * @param requireCorrectTool whether [tool] needs to be a correct tool for drops of the block
     * @param destroyUnbreakable whether to allow destroying unbreakable blocks
     * @param damageTool         whether to damage [tool]. Ignored without a [player]
     * @param breakEffects       whether to play the block's break sound and show break particles
     * @param experience         whether the block should drop experience if it can
     *
     * @return `true` if the block was broken
     */
    @JvmStatic
    @JvmOverloads
    fun ServerLevel.breakBlock(player: ServerPlayer? = null, tool: ItemStack = ItemStack.EMPTY, state: BlockState, nextState: BlockState = state.fluidState.createLegacyBlock(), pos: BlockPos, drops: Consumer<List<ItemStack>>? = null,
                               updateFlags: Int = Block.UPDATE_ALL, requireCorrectTool: Boolean = false, destroyUnbreakable: Boolean = false, damageTool: Boolean = true, breakEffects: Boolean = true, experience: Boolean = true): Boolean {
        // Check states and tool stuff
        if (state.isAir || (!destroyUnbreakable && state.getDestroySpeed(this, pos) < 0)) return false
        if (requireCorrectTool && state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) return false

        // Set block and award stats
        val blockEntity = this.getBlockEntity(pos)
        this.setBlock(pos, if (nextState.isAir || !nextState.fluidState.isEmpty) state.fluidState.createLegacyBlock() else nextState, updateFlags)
        if (player != null) {
            if (damageTool) tool.mineBlock(this, state, pos, player) else player.awardStat(Stats.ITEM_USED.get(tool.item))
            player.awardStat(Stats.BLOCK_MINED.get(state.block))
        }
        this.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state))

        // Drop resources, exp, sounds, particles
        if (drops == null) {
            Block.dropResources(state, this, pos, blockEntity, player, tool)
        } else {
            drops.accept(Block.getDrops(state, this, pos, blockEntity, player, tool))
        }
        state.spawnAfterBreak(this, pos, tool, experience/*? if >= 26.4 {*//*, player*//*?}*/)
        if (breakEffects) this.levelEvent(2001, pos, Block.getId(state))

        return true
    }

    @JvmStatic
    @JvmOverloads
    fun Level.setAir(x: Double, y: Double, z: Double, updateFlags: Int = Block.UPDATE_ALL) {
        this.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), updateFlags)
    }

    @JvmStatic
    @JvmOverloads
    fun Level.setAir(pos: BlockPos, updateFlags: Int = Block.UPDATE_ALL) {
        this.setBlock(pos, Blocks.AIR.defaultBlockState(), updateFlags)
    }
}