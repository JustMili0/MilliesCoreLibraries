package net.justmili.mcl.v1.lib.util.common

import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Pair
import net.minecraft.core.*
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import java.util.function.*

/**
 * Shorthand helpers for blocks.
 */
@Suppress("UNUSED")
object LevelUtil {

    /**
     * Finds the closest biome that matches [biomeTest], searching outward from [origin].
     *
     * @param level          target level
     * @param origin         search origin position
     * @param biomeTest      biome matching predicate
     * @param radius         max search radius from origin. Defaults to `6400`
     * @param horizontalStep block distance between sampled horizontal positions. Defaults to `32`
     * @param verticalStep   block distance between sampled vertical positions. Defaults to `64`
     *
     * @return position and biome of the closest match, `null` if none is found within [radius]
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, biomeTest: Predicate<Holder<Biome>>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? {
        return level.findClosestBiome3d(biomeTest, origin, radius, horizontalStep, verticalStep)
    }

    /**
     * Finds the closest biome by [idOrTag], searching outward from [origin]. See [getClosestBiome] with a predicate.
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, idOrTag: Either<ResourceKey<Biome>, TagKey<Biome>>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? {
        val biomeTest = idOrTag.map({ id -> Predicate<Holder<Biome>> { it.`is`(id) } }, { tag -> Predicate<Holder<Biome>> { it.`is`(tag) } })
        return getClosestBiome(level, origin, biomeTest, radius, horizontalStep, verticalStep)
    }

    @JvmStatic
    fun getUnobstructedGround() {

    }

    /**
     * Breaks block at [pos] with configurable loot table, experience, particles/sound effects, tool damage and correct tool requirement.
     *
     * @param player             player breaking the block. `null` for no one, which skips stats and tool wear
     * @param tool               tool used to break the block. Defaults to player's main hand item
     * @param state              block to destroy
     * @param nextState          what [state] is replaced with after breaking. Defaults to the destroyed block's fluid or air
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
    fun breakBlock(
        level: ServerLevel,
        player: ServerPlayer? = null,
        tool: ItemStack = player?.mainHandItem ?: ItemStack.EMPTY,
        state: BlockState,
        nextState: BlockState = state.fluidState.createLegacyBlock(),
        pos: BlockPos,
        drops: Consumer<List<ItemStack>>? = null,
        updateFlags: Int = Block.UPDATE_ALL,
        requireCorrectTool: Boolean = false,
        destroyUnbreakable: Boolean = false,
        damageTool: Boolean = true,
        breakEffects: Boolean = true,
        experience: Boolean = true
    ): Boolean {
        // Check states and tool stuff
        if (state.isAir || (!destroyUnbreakable && state.getDestroySpeed(level, pos) < 0)) return false
        if (requireCorrectTool && state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) return false

        // Set block and award stats
        level.setBlock(pos, nextState, updateFlags)
        if (player != null) {
            if (damageTool) tool.mineBlock(level, state, pos, player) else player.awardStat(Stats.ITEM_USED.get(tool.item))
            player.awardStat(Stats.BLOCK_MINED.get(state.block))
        }
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state))

        // Drop resources, exp, sounds, particles
        val blockEntity = level.getBlockEntity(pos)
        if (drops == null) {
            Block.dropResources(state, level, pos, blockEntity, player, tool)
        } else {
            drops.accept(Block.getDrops(state, level, pos, blockEntity, player, tool))
        }
        state.spawnAfterBreak(level, pos, tool, experience)
        if (breakEffects) level.levelEvent(2001, pos, Block.getId(state))

        return true
    }

    @JvmStatic
    @JvmOverloads
    fun setAir(level: Level, x: Double, y: Double, z: Double, updateFlags: Int = Block.UPDATE_ALL) {
        level.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), updateFlags)
    }

    @JvmStatic
    @JvmOverloads
    fun setAir(level: Level, pos: BlockPos, updateFlags: Int = Block.UPDATE_ALL) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), updateFlags)
    }

    /**
     * Shorthand helpers for block properties.
     */
    object BlockBehavior {

        /**
         * Always `true` for any block behavior properties that take a predicate.
         *
         * @param state  block state
         * @param getter level the block is in
         * @param pos    position of the block
         *
         * @return `true`
         */
        @JvmStatic
        fun yes(state: BlockState, getter: BlockGetter, pos: BlockPos) = true

        /**
         * Always `true` for any block behavior properties that take an entity-aware predicate.
         *
         * @param state  block state
         * @param getter level the block is in
         * @param pos    position of the block
         * @param entity entity type that is checked
         *
         * @return `true`
         */
        @JvmStatic
        fun yes(state: BlockState, getter: BlockGetter, pos: BlockPos, entity: EntityType<*>) = true

        /**
         * Always `false` for any block behavior properties that take a predicate.
         *
         * @param state  block state
         * @param getter level the block is in
         * @param pos    position of the block
         *
         * @return `false`
         */
        @JvmStatic
        fun no(state: BlockState, getter: BlockGetter, pos: BlockPos) = false

        /**
         * Always `false` for any block behavior properties that take an entity-aware predicate.
         *
         * @param state  block state
         * @param getter level the block is in
         * @param pos    position of the block
         * @param entity entity type that is checked
         *
         * @return `false`
         */
        @JvmStatic
        fun no(state: BlockState, getter: BlockGetter, pos: BlockPos, entity: EntityType<*>) = false

        /**
         * Creates a light emission function for blocks with the `lit` property.
         *
         * @param lightValue light level to emit while lit
         *
         * @return function returning [lightValue] when `lit` property is `true`, and `0` otherwise
         */
        @JvmStatic
        fun litBlockEmission(lightValue: Int): ToIntFunction<BlockState> =
            ToIntFunction { state -> if (state.getValue(BlockStateProperties.LIT)) lightValue else 0 }

        /**
         * Creates the base block properties of a regular flammable log.
         *
         * Map color depends on the axis placement.
         *
         * @param endMapColor  map color of the ends
         * @param sideMapColor map color of the sides
         * @param soundType    sound type of the block. Defaults to [SoundType.WOOD]
         */
        @JvmStatic
        @JvmOverloads
        fun log(endMapColor: MapColor, sideMapColor: MapColor, soundType: SoundType = SoundType.WOOD): BlockBehaviour.Properties =
            nonflammableLog(endMapColor, sideMapColor, soundType).ignitedByLava()

        /**
         * Creates the base block properties of a regular nonflammable log.
         *
         * Map color depends on the axis placement.
         *
         * @param endMapColor  map color of the ends
         * @param sideMapColor map color of the sides
         * @param soundType    sound type of the block. Defaults to [SoundType.STEM]
         */
        @JvmStatic
        @JvmOverloads
        fun nonflammableLog(endMapColor: MapColor, sideMapColor: MapColor, soundType: SoundType = SoundType.STEM): BlockBehaviour.Properties =
            BlockBehaviour.Properties.of().mapColor { state -> if (state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) endMapColor else sideMapColor }
                .instrument(NoteBlockInstrument.BASS).strength(2f).sound(soundType)

        /**
         * Creates the base block properties of regular tree leaves.
         */
        @JvmStatic
        fun leaves(): BlockBehaviour.Properties =
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion()
                .isValidSpawn(BlockBehavior::ocelotOrParrot).isSuffocating(BlockBehavior::no).isViewBlocking(BlockBehavior::no)
                .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(BlockBehavior::no)

        /**
         * Creates the base block properties of a button.
         */
        @JvmStatic
        fun button(): BlockBehaviour.Properties = BlockBehaviour.Properties.of().noCollission().strength(0.5f).pushReaction(PushReaction.DESTROY)

        private fun ocelotOrParrot(state: BlockState, getter: BlockGetter, pos: BlockPos, entity: EntityType<*>) =
            entity == EntityType.OCELOT || entity == EntityType.PARROT
    }
}