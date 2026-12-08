package net.justmili.mcl.v1.lib.util.common

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import java.util.function.Predicate

//? if >= 1.20.5 {
/*import net.minecraft.core.Holder
 *///?}

/**
 * Shorthand helpers for entities.
 */
@Suppress("UNUSED")
object EntityUtil {

    /**
     * Shrinks the stack the entity is holding.
     *
     * Does nothing for players in creative.
     *
     * @param entity target entity
     * @param hand   hand in which the entity holds the item
     * @param count  how many items to remove from the stack. Defaults to `1`
     */
    @JvmStatic
    @JvmOverloads
    fun useHeld(entity: LivingEntity, hand: InteractionHand, count: Int = 1) {
        val stack = entity.getItemInHand(hand)
        //? if >= 1.20.5 {
        /*stack.consume(count, entity)
        *///?} else {
        if (entity is Player && entity.abilities.instabuild) return
        stack.shrink(count)
        //?}
    }

    /**
     * Shrinks the stack the entity is holding by one and gives a result item.
     *
     * For players the result is placed in the used slot if it empties,
     * otherwise in the next available slot or dropped if the inventory is full.
     * Other entities only receive the result if the used slot empties, unless [dropIfHandOccupied] is set.
     *
     * @param entity             target entity
     * @param hand               hand in which the entity holds the item
     * @param result             result of using the held stack
     * @param dropIfHandOccupied whether non-player entities drop the result if the used slot doesn't empty. Defaults to `false`
     */
    @JvmStatic
    @JvmOverloads
    fun useHeldWithResult(entity: LivingEntity, hand: InteractionHand, result: ItemLike, dropIfHandOccupied: Boolean = false) {
        val held = entity.getItemInHand(hand)
        if (held.isEmpty) return

        val stack = ItemStack(result)
        if (entity is Player) {
            entity.setItemInHand(hand, ItemUtils.createFilledResult(held, entity, stack))
            return
        }

        held./*? if >= 1.20.5 {*//*consume(1, entity)*//*?} else {*/shrink(1)/*?}*/
        if (held.isEmpty) {
            entity.setItemInHand(hand, stack)
        } else if (dropIfHandOccupied) {
            //? if >= 1.21.2 {
            /*(entity.level() as? ServerLevel)?.let { entity.spawnAtLocation(it, stack) }
            *///?} else {
            entity.spawnAtLocation(stack)
            //?}
        }
    }

    /**
     * Applies an effect to the target entity.
     *
     * @param entity        target entity
     * @param effect        mob effect
     * @param duration      duration of the effect
     * @param power         power of the effect. Calculated as `n+1` by the game. Defaults to `0`
     * @param ambientSource whether the effect shows up as coming from an ambient source like a beacon or conduit. Defaults to `false`
     * @param showParticles whether to show effect particles or not. Defaults to `true`
     * @param showIcon      whether to show effect icon in HUD and GUI. Defaults to `true`
     */
    @JvmStatic
    @JvmOverloads
    fun applyEffect(entity: LivingEntity, effect: /*? if >= 1.20.5 {*//*Holder<MobEffect>*//*?} else {*/MobEffect/*?}*/, duration: Int, power: Int, ambientSource: Boolean = false, showParticles: Boolean = true, showIcon: Boolean = true) {
        entity.addEffect(MobEffectInstance(effect, duration, power, ambientSource, showParticles, showIcon))
    }

    /**
     * Teleports an entity to a block position in the current or new level.
     *
     * Does nothing if [level] is not a [ServerLevel].
     *
     * @param entity            target entity
     * @param level             level to teleport the entity to
     * @param x                 X coordinate of the block
     * @param y                 Y coordinate of the block
     * @param z                 Z coordinate of the block
     * @param yRot              horizontal view rotation after teleporting. Defaults to the entity's current one
     * @param xRot              vertical view rotation after teleporting. Defaults to the entity's current one
     * @param resetCameraToBody whether to reset the camera to the body. Only takes effect on 1.21.2+
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(entity: LivingEntity, level: Level, x: Double, y: Double, z: Double, yRot: Float = entity.yRot, xRot: Float = entity.xRot, resetCameraToBody: Boolean = true) {
        if (level !is ServerLevel) return
        //? if >= 1.21.2 {
        /*entity.teleportTo(level, x + 0.5, y, z + 0.5, emptySet(), yRot, xRot, resetCameraToBody)
           */ //?} else {
        entity.teleportTo(level, x + 0.5, y, z + 0.5, emptySet(), yRot, xRot)
        //?}
    }

    /**
     * Teleports an entity to a block position in the current or new level.
     *
     * See [teleport] for exact position coordinates
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(entity: LivingEntity, level: Level, pos: BlockPos, yRot: Float = entity.yRot, xRot: Float = entity.xRot, resetCameraToBody: Boolean = true) {
        teleport(entity, level, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(), yRot, xRot, resetCameraToBody)
    }

    /**
     * Checks if an entity is touching a wall on the X or Z axis.
     */
    @JvmStatic
    fun isTouchingWall(entity: Entity): Boolean {
        val boundingBox = entity.boundingBox
        return hasBlockCollision(entity, boundingBox, 0.01, 0.0, 0.01)
            || hasBlockCollision(entity, boundingBox, -0.01, 0.0, -0.01)
    }

    /**
     * Checks if an entity is touching a ceiling.
     */
    @JvmStatic
    fun isTouchingCeiling(entity: Entity): Boolean {
        return hasBlockCollision(entity, entity.boundingBox, 0.0, 0.01, 0.0)
    }

    /**
     * Checks if a block would collide with [boundingBox] after moving it.
     *
     * The offsets are fractions of the box's size on that axis, not blocks.
     *
     * @param entity      the entity the collisions are checked for
     * @param boundingBox the box to check
     * @param offsetX     the offset along X, as a fraction of the box's width
     * @param offsetY     the offset along Y, as a fraction of the box's height
     * @param offsetZ     the offset along Z, as a fraction of the box's depth
     */
    @JvmStatic
    fun hasBlockCollision(entity: Entity, boundingBox: AABB, offsetX: Double, offsetY: Double, offsetZ: Double): Boolean {
        return entity.level().getBlockCollisions(entity, boundingBox.move(offsetX * boundingBox.xsize, offsetY * boundingBox.ysize, offsetZ * boundingBox.zsize)).iterator().hasNext()
    }

    /**
     * Gets the entities inside a box around [entity] that match [keepPredicate].
     *
     * The box is the center entity's bounding box grown by [radius] blocks on every side, so it is a cube and not a sphere.
     *
     * @param entity        target entity
     * @param except        entity to leave out of the result, usually [entity] itself
     * @param keepPredicate decides which entities are kept. Only entities it returns `true` for are kept
     * @param radius        radius in which entities are included
     */
    @JvmStatic
    fun getNearbyOf(entity: Entity, except: Entity, keepPredicate: Predicate<in Entity>, radius: Double): List<Entity> {
        return entity.level().getEntities(except, entity.boundingBox.inflate(radius), keepPredicate)
    }
}