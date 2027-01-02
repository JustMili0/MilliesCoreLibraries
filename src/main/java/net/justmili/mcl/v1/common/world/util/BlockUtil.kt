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

/*? if >= 26.3 {*//*import net.minecraft.world.phys.AABB*//*?}*/
/*? if >= 26.4 {*//*import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.sounds.BlockSoundSet*//*?}*/
import net.minecraft.world.level.block./*? if >= 26.4 {*//*sounds.BlockSoundSets as *//*?}*/SoundType

/**
 * Shorthand helpers for blocks.
 */
@Suppress("UNUSED")
object BlockUtil {

    /**
     * Shorthand helpers for block properties.
     */
    object Behavior {

        private typealias Properties = BlockBehaviour.Properties

        /**
         * Always `true` for any block behavior properties that take a predicate.
         */
        @JvmField
        val YES = BlockBehaviour.StatePredicate { _, _, _ -> true }

        /**
         * Always `false` for any block behavior properties that take a predicate.
         */
        @JvmField
        val NO = BlockBehaviour.StatePredicate { _, _, _ -> false }

        /**
         * Always `true` for any block behavior properties that take an entity-aware predicate.
         */
        @JvmField
        val YES_FOR_ENTITY = BlockBehaviour.StateArgumentPredicate<EntityType<*>> { _, _, _, _ -> true }

        /**
         * Always `false` for any block behavior properties that take an entity-aware predicate.
         */
        @JvmField
        val NO_FOR_ENTITY = BlockBehaviour.StateArgumentPredicate<EntityType<*>> { _, _, _, _ -> false }

        //? if >= 26.3 {
        /*/**
         * Always `false` for any block behavior properties that take an AABB-aware predicate.
         */
        @JvmField
        val NO_FOR_AABB = BlockBehaviour.StateArgumentPredicate<AABB> { _, _, _, _ -> false }
        *///?}

        /**
         * Creates a light emission function for blocks with the `lit` property.
         *
         * @param lightValue light level to emit while lit
         *
         * @return function returning [lightValue] when `lit` property is `true`, and `0` otherwise
         */
        @JvmStatic
        fun litBlockEmission(lightValue: Int): ToIntFunction<BlockState> = ToIntFunction { if (it.getValue(BlockStateProperties.LIT)) lightValue else 0 }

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
        fun log(endMapColor: MapColor, sideMapColor: MapColor, soundType: /*? if < 26.4 {*/SoundType/*?} else {*//*ResourceKey<BlockSoundSet>*//*?}*/ = SoundType.WOOD): Properties = nonflammableLog(endMapColor, sideMapColor, soundType).ignitedByLava()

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
        fun nonflammableLog(endMapColor: MapColor, sideMapColor: MapColor, soundType: /*? if < 26.4 {*/SoundType/*?} else {*//*ResourceKey<BlockSoundSet>*//*?}*/ = SoundType.STEM): Properties = Properties.of().mapColor { if (it.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) endMapColor else sideMapColor }.instrument(NoteBlockInstrument.BASS).strength(2f).sound(soundType)

        /**
         * Creates the base block properties of regular tree leaves.
         */
        @JvmStatic
        fun leaves(): Properties = Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion().isValidSpawn(::ocelotOrParrot).isSuffocating(NO).isViewBlocking(/*? if < 26.3 {*/NO/*?} else {*//*NO_FOR_AABB*//*?}*/).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(NO)

        /**
         * Creates the base block properties of a button.
         */
        @JvmStatic
        fun button(): Properties = Properties.of()./*? if < 1.21.9 {*/noCollission/*?} else {*//*noCollision*//*?}*/().strength(0.5f).pushReaction(PushReaction.DESTROY)

        private fun ocelotOrParrot(state: BlockState, getter: BlockGetter, pos: BlockPos, entity: EntityType<*>) = entity == EntityType.OCELOT || entity == EntityType.PARROT
    }
}