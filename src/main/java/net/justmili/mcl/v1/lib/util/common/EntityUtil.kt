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
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import java.util.function.Predicate

/**
 * Shorthand helpers for entities.
 */
@Suppress("UNUSED")
object EntityUtil {

    /**
     * Shrinks the stack the entity is holding.
     *
     * @param entity        target entity
     * @param hand          hand in which the entity holds the item
     * @param count         how many items to remove from the stack. Defaults to `1`
     * @param useInCreative whether to shrink the held stack for players in creative. Defaults to `false`
     */
    @JvmStatic
    @JvmOverloads
    fun useHeld(entity: LivingEntity, hand: InteractionHand, count: Int = 1, useInCreative: Boolean = false) {
        if (entity is Player && entity.isCreative && !useInCreative) return
        entity.getItemInHand(hand).shrink(count)
    }

    /**
     * Shrinks the stack the entity is holding and gives a result item.
     * 
     * Result will either be placed in used slot, and if the entity is a player;
     * can be placed in next available slot or dropped if player's inventory is full.
     *
     * @param entity        target entity
     * @param hand          hand in which the entity holds the item
     * @param result        result of using the held stack
     * @param count         how many items to remove from the stack. Defaults to `1`
     * @param shrink        whether to shrink the held stack at all. Defaults to `true`
     * @param useInCreative whether to shrink the held stack for players in creative. Defaults to `false`
     */
    @JvmStatic
    @JvmOverloads
    fun useHeldWithResult(entity: LivingEntity, hand: InteractionHand, result: ItemLike, count: Int = 1, shrink: Boolean = true, useInCreative: Boolean = false) {
        if (entity.getItemInHand(hand).isEmpty) return

        val stack = ItemStack(result)
        if (shrink) useHeld(entity, hand, count, useInCreative)

        if (entity.getItemInHand(hand).isEmpty) {
            entity.setItemInHand(hand, stack)
        } else if (entity is Player && !entity.inventory.add(stack)) {
            entity.drop(stack, false)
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
    fun applyEffect(entity: LivingEntity, effect: MobEffect, duration: Int, power: Int, ambientSource: Boolean = false, showParticles: Boolean = true, showIcon: Boolean = true) {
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
          *///?} else {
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
     * Adds momentum to an entity's current movement.
     *
     * Practically just a [Entity.push] with every axis optional. Axes left out default to `0`.
     * Automatically marks as hurt on the server to sync.
     */
    @JvmStatic
    @JvmOverloads
    fun addMomentum(entity: Entity, xMomentum: Double = 0.0, yMomentum: Double = 0.0, zMomentum: Double = 0.0) {
        entity.push(xMomentum, yMomentum, zMomentum)
        if (!entity.level().isClientSide) entity.hurtMarked = true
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