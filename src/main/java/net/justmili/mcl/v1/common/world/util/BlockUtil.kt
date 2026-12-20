package net.justmili.mcl.v1.common.world.util

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import java.util.function.ToIntFunction

/**
 * Shorthand helpers for blocks.
 */
@Suppress("UNUSED")
object BlockUtil {

    /**
     * Shorthand helpers for block properties.
     */
    object Behavior {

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
                .isValidSpawn(Behavior::ocelotOrParrot).isSuffocating(Behavior::no).isViewBlocking(Behavior::no)
                .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(Behavior::no)

        /**
         * Creates the base block properties of a button.
         */
        @JvmStatic
        fun button(): BlockBehaviour.Properties = BlockBehaviour.Properties.of().noCollission().strength(0.5f).pushReaction(PushReaction.DESTROY)

        private fun ocelotOrParrot(state: BlockState, getter: BlockGetter, pos: BlockPos, entity: EntityType<*>) =
            entity == EntityType.OCELOT || entity == EntityType.PARROT
    }
}