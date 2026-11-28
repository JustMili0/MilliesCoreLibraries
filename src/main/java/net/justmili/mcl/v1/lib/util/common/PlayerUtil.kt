package net.justmili.mcl.v1.lib.util.common

import net.minecraft.advancements.Advancement
import net.minecraft.advancements.AdvancementProgress
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

/**
 * Shorthand helpers for players.
 */
object PlayerUtil {

    /**
     * Checks if a player has completed an advancement.
     *
     * @param player target player
     * @param id     advancement id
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
     * Does nothing if the advancement does not exist or is already completed.
     *
     * @param player target player
     * @param id     advancement id
     */
    @JvmStatic
    fun grantAdvancement(player: ServerPlayer, id: ResourceLocation) {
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
     * Does nothing if the advancement does not exist or is not completed.
     *
     * @param player target player
     * @param id     advancement id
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