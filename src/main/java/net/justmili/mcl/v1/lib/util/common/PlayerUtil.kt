package net.justmili.mcl.v1.lib.util.common

import net.justmili.mcl.v2.lib.util.common.Maths
import net.minecraft.advancements.Advancement
import net.minecraft.advancements.AdvancementProgress
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.*
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.util.function.Predicate

//? if >= 26.3 {
/*import net.minecraft.util.Prediction
 *///?}
//? if >= 1.21.2 {
/*import net.minecraft.world.level.portal.TeleportTransition as Transition
 *///?} elif >= 1.21 {
/*import net.minecraft.world.level.portal.DimensionTransition as Transition
 *///?}

/**
 * Shorthand helpers for players.
 */
@Suppress("UNUSED")
object PlayerUtil {

    @JvmStatic
    fun give(player: ServerPlayer, stack: ItemStack) {
        player.inventory.placeItemBackInInventory(stack/*? if >= 26.3 {*//*, Prediction.PREDICTED*//*?}*/)
    }

    /**
     * Removes one item from the first stack in a player's inventory that matches [itemTest].
     *
     * Searches the hotbar and main inventory first, then armor and offhand.
     *
     * @param player   target player
     * @param itemTest [ItemStack] match predicate
     *
     * @return `true` if an item was removed, `false` if no stack matched
     */
    @JvmStatic
    fun removeFirst(player: ServerPlayer, itemTest: Predicate<ItemStack>): Boolean {
        val inventory = player.inventory
        for (slot in 0 until inventory.containerSize) {
            val stack = inventory.getItem(slot)
            if (stack.isEmpty || !itemTest.test(stack)) continue
            inventory.removeItem(slot, 1)
            return true
        }
        return false
    }

    /**
     * Teleports a player to a block position in the current level.
     *
     * Cannot change dimensions, see [EntityUtil.teleport] for that.
     *
     * Does nothing if [player] is not a [ServerPlayer].
     *
     * @param player target player
     * @param x      X coordinate of the block
     * @param y      Y coordinate of the block
     * @param z      Z coordinate of the block
     * @param yRot   horizontal view rotation after teleporting. Defaults to the player's current one
     * @param xRot   vertical view rotation after teleporting. Defaults to the player's current one
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(player: Player, x: Double, y: Double, z: Double, yRot: Float = player.yRot, xRot: Float = player.xRot) {
        if (player !is ServerPlayer) return
        player.connection.teleport(x + 0.5, y, z + 0.5, yRot, xRot)
    }


    /**
     * Teleports a player to a block position in the current level.
     *
     * See [teleport] for exact position coordinates.
     */
    @JvmStatic
    @JvmOverloads
    fun teleport(player: Player, pos: BlockPos, yRot: Float = player.yRot, xRot: Float = player.xRot) {
        teleport(player, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(), yRot, xRot)
    }

    /**
     * Teleports a player to their respawn point.
     * Goes to the world spawn if the player never set a respawn point or their respawn block isn't present.
     *
     * Does nothing if the dimension of their respawn point is not loaded.
     *
     * @param player            target player
     * @param yRot              horizontal view rotation after teleporting. Defaults to the player's current one
     * @param xRot              vertical view rotation after teleporting. Defaults to the player's current one
     * @param dischargeAnchor   whether to use up a charge of a respawn anchor after teleporting. Defaults to `false`
     * @param resetCameraToBody whether to reset the camera to the body. Defaults to `true`, only takes effect on 1.21.2+
     */
    @JvmStatic
    @JvmOverloads
    fun teleportToValidSpawn(player: ServerPlayer, yRot: Float = player.yRot, xRot: Float = player.xRot, dischargeAnchor: Boolean = false, resetCameraToBody: Boolean = true) {
        val respawnDim = player.server.getLevel(/*? if >= 1.21.5 {*//*player.respawnConfig?.dimension() ?: Level.OVERWORLD*//*?} else {*/player.respawnDimension/*?}*/) ?: return

        // Find bed, anchor or other respawn block. `null` if the player never set a spawn or the block is gone
        val respawnBlock: Vec3? = player./*? if >= 1.21.5 {*//*respawnConfig*//*?} else {*/respawnPosition/*?}*/?.let {
            //? if >= 1.21 {
            /*val transition = player.findRespawnPositionAndUseSpawnBlock(!dischargeAnchor, Transition.DO_NOTHING)
            if (transition.missingRespawnBlock()) null else transition./*? if >= 1.21.2 {*//*position*//*?} else {*/pos/*?}*/()
            *///?} else {
            Player.findRespawnPositionAndUseSpawnBlock(respawnDim, it, 0f, player.isRespawnForced, !dischargeAnchor).orElse(null)
            //?}
        }

        // Respawn block, otherwise the world spawn
        val target = if (respawnBlock != null) BlockPos.containing(respawnBlock) else respawnDim.sharedSpawnPos
        EntityUtil.teleport(player, respawnDim, target, yRot, xRot, resetCameraToBody)
    }

    /**
     * Resends a player's abilities and active effects to their client.
     *
     * Needed after changing either on the server outside of vanilla's own syncing.
     */
    @JvmStatic
    fun syncState(player: ServerPlayer) {
        player.onUpdateAbilities()
        for (effect in player.activeEffects) {
            player.connection.send(ClientboundUpdateMobEffectPacket(player.id, effect/*? if >= 1.21.2 {*//*, false*//*?}*/))
        }
    }

    /**
     * Selects a random player from a list.
     */
    @JvmStatic
    fun getRandom(players: List<ServerPlayer>): ServerPlayer? = players.shuffled().randomOrNull()

    /**
     * Selects a random player from a list, only if a chance roll succeeds.
     */
    @JvmStatic
    fun getRandom(players: List<ServerPlayer>, chance: Float): ServerPlayer? = if (Maths.chance(chance)) getRandom(players) else null

    /**
     * Sends a message as [player] to everyone on the server.
     *
     * @param player        source player
     * @param component     message component
     * @param boundChatType how the message is formatted and named, see [ChatType.bind]. Defaults to normal chat, named after [player]
     * @param filter        decides per receiving player whether they get the filtered version of the message. Defaults to vanilla's rule, which is text filtering enabled
     */
    @JvmStatic
    @JvmOverloads
    fun sendChatMessage(player: ServerPlayer, component: Component, boundChatType: ChatType.Bound = ChatType.bind(ChatType.CHAT, player), filter: Predicate<ServerPlayer> = Predicate { player.shouldFilterMessageTo(it) }) {
        val chatMessage = PlayerChatMessage.unsigned(player.uuid, component.string).withUnsignedContent(component)
        player.server.playerList.broadcastChatMessage(chatMessage, filter, player, boundChatType)
    }

    /**
     * Sends a plain text message as [player] to everyone on the server.
     *
     * @param player        source player
     * @param string        message string
     * @param boundChatType how the message is formatted and named, see [ChatType.bind]. Defaults to normal chat, named after [player]
     * @param filter        decides per receiving player whether they get the filtered version of the message. Defaults to vanilla's rule, which is text filtering enabled
     */
    @JvmStatic
    @JvmOverloads
    fun sendChatMessage(player: ServerPlayer, string: String, boundChatType: ChatType.Bound = ChatType.bind(ChatType.CHAT, player), filter: Predicate<ServerPlayer> = Predicate { player.shouldFilterMessageTo(it) }) {
        sendChatMessage(player, Component.literal(string), boundChatType, filter)
    }

    /**
     * Checks if a player has completed an advancement.
     *
     * @return `true` if the player has the advancement, `false` if not. Or `false` if the advancement can't be read or doesn't exist
     */
    @JvmStatic
    fun hasAdvancement(player: ServerPlayer, id: ResourceLocation): Boolean {
        val advancement = getAdvancement(player.server, id) ?: return false
        return player.advancements.getOrStartProgress(advancement).isDone
    }

    /**
     * Completes every remaining criterion of an advancement for a player.
     *
     * Does nothing if the advancement does not exist or is already completed.
     */
    @JvmStatic
    fun grantAdvancement(player: ServerPlayer, id: ResourceLocation) {
        if (hasAdvancement(player, id)) return
        val advancement = getAdvancement(player.server, id) ?: return
        val progress = getAdvancementProgress(player, id)
        if (!progress.isDone) {
            for (criteria in progress.remainingCriteria) {
                player.advancements.award(advancement, criteria)
            }
        }
    }

    /**
     * Revokes every completed criterion of an advancement from a player.
     *
     * Does nothing if the advancement does not exist or is not completed.
     */
    @JvmStatic
    fun revokeAdvancement(player: ServerPlayer, id: ResourceLocation) {
        val advancement = getAdvancement(player.server, id) ?: return
        val progress = getAdvancementProgress(player, id)
        if (progress.isDone) {
            for (criteria in progress.completedCriteria) {
                player.advancements.revoke(advancement, criteria)
            }
        }
    }

    /**
     * Gets player advancement completion progress by advancement id.
     *
     * @return the progress of the advancement, or an empty progress if the advancement doesn't exist
     */
    @JvmStatic
    fun getAdvancementProgress(player: ServerPlayer, id: ResourceLocation): AdvancementProgress {
        // Get advancement by id from server, return empty AdvancementProgress if advancement isn't found (if null)
        val advancement = getAdvancement(player.server, id) ?: return AdvancementProgress()
        return player.advancements.getOrStartProgress(advancement)
    }

    // Gets advancement by id from server, nullable
    private fun getAdvancement(server: MinecraftServer, id: ResourceLocation): Advancement? {
        return server.advancements.getAdvancement(id)
    }
}