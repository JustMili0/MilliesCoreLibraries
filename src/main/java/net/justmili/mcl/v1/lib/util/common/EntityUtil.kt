package net.justmili.mcl.v1.lib.util.common

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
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
import net.minecraft.world.phys.Vec3
import java.util.function.Predicate

/**
 * Shorthand helpers for entities.
 */
object EntityUtil {

    /**
     * Shrinks the stack the entity is holding.
     *
     * @param entity           target entity
     * @param hand             hand in which the entity hold the item
     * @param shrinkCount      how many items to remove from the stack
     * @param shrinkInCreative whether to shrink at all. Defaults to `false` for creative players and `true` for everything else
     */
    @JvmStatic
    @JvmOverloads
    fun useHeld(entity: LivingEntity, hand: InteractionHand = entity.usedItemHand, shrinkCount: Int = 1, shrinkInCreative: Boolean = entity !is Player || !entity.isCreative) {
        if (shrinkInCreative) entity.getItemInHand(hand).shrink(shrinkCount)
    }

    /**
     * Gives the player [result] in place of the item they are holding.
     *
     * If the hand is empty after shrinking, [result] goes in that hand. Otherwise, it goes into the inventory, or is dropped if the inventory is full.
     *
     * @param entity           target entity
     * @param hand             hand in which the entity hold the item
     * @param result           the item to give as use result
     * @param shrinkCount      how many items to remove from the held stack
     * @param shrink           whether to shrink the held stack at all
     * @param shrinkInCreative whether to shrink at all. Defaults to `false` for creative players
     */
    @JvmStatic
    @JvmOverloads
    fun useHeldWithResult(entity: LivingEntity, hand: InteractionHand = entity.usedItemHand, result: ItemLike, shrinkCount: Int = 1, shrink: Boolean = true, shrinkInCreative: Boolean = entity !is Player || !entity.isCreative) {
        val stack = ItemStack(result)
        if (shrink) useHeld(entity, hand, shrinkCount, shrinkInCreative)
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
     * Teleports an entity to a position in a level, which can be another dimension.
     *
     * Does nothing if [level] is not a [ServerLevel].
     *
     * @param entity            target entity
     * @param level             level to teleport the entity to
     * @param rotY              horizontal view rotation after teleporting. Defaults to the entity's current one
     * @param rotX              vertical view rotation after teleporting. Defaults to the entity's current one
     * @param resetCameraToBody whether to reset the camera to the body. Only has an effect on versions that support it
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(entity: LivingEntity, level: Level, x: Double, y: Double, z: Double, rotY: Float = entity.yRot, rotX: Float = entity.xRot, resetCameraToBody: Boolean = true) {
        if (level !is ServerLevel) return
        //? if >= 1.21.2 {
        /*entity.teleportTo(level, x, y, z, emptySet(), rotY, rotX, resetCameraToBody)
         */ //?} else {
        entity.teleportTo(level, x, y, z, emptySet(), rotY, rotX)
        //?}
    }

    /**
     * Teleports an entity to the corner of a block in a level. See [teleport] with coordinates.
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(entity: LivingEntity, level: Level, pos: BlockPos, rotY: Float = entity.yRot, rotX: Float = entity.xRot, resetCameraToBody: Boolean = true) {
        teleport(entity, level, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(), rotY, rotX, resetCameraToBody)
    }

    /**
     * Teleports an entity to a position in a level. See [teleport] with coordinates.
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(entity: LivingEntity, level: Level, pos: Vec3, rotY: Float = entity.yRot, rotX: Float = entity.xRot, resetCameraToBody: Boolean = true) {
        teleport(entity, level, pos.x, pos.y, pos.z, rotY, rotX, resetCameraToBody)
    }

    /**
     * Teleports a player to a position in the level they are already in.
     *
     * Does nothing if [player] is not a [ServerPlayer].
     *
     * @param rotY horizontal view rotation after teleporting. Defaults to the player's current one
     * @param rotX vertical view rotation after teleporting. Defaults to the player's current one
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(player: Player, x: Double, y: Double, z: Double, rotY: Float = player.yRot, rotX: Float = player.xRot) {
        if (player !is ServerPlayer) return
        player.connection.teleport(x, y, z, rotY, rotX)
    }

    /**
     * Teleports a player to the corner of a block in the level they are already in. See [teleport] with coordinates.
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(player: Player, pos: BlockPos, rotY: Float = player.yRot, rotX: Float = player.xRot) {
        teleport(player, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(), rotY, rotX)
    }

    /**
     * Teleports a player to a position in the level they are already in. See [teleport] with coordinates.
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(player: Player, pos: Vec3, rotY: Float = player.yRot, rotX: Float = player.xRot) {
        teleport(player, pos.x, pos.y, pos.z, rotY, rotX)
    }

    /**
     * Teleports a player to their bed or respawn anchor, or to the position they last respawned at if it is gone.
     *
     * Does nothing if the player has no respawn position or its dimension is not loaded.
     */
    @JvmStatic
    fun teleportToValidSpawn(player: ServerPlayer) {
        val respawnPos = player.respawnPosition ?: return
        val respawnDim = player.server.getLevel(player.respawnDimension) ?: return

        val bedPos = Player.findRespawnPositionAndUseSpawnBlock(respawnDim, respawnPos, 0f, player.isRespawnForced, false)
        if (bedPos.isPresent) {
            teleport(player, respawnDim, bedPos.get(), 180f, 0f)
            return
        }

        teleport(player, respawnDim, respawnPos.x + 0.5, respawnPos.y.toDouble(), respawnPos.z + 0.5, 180f, 0f)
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