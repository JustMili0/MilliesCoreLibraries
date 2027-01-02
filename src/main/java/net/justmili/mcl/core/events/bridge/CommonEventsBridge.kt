package net.justmili.mcl.core.events.bridge

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.player.*
import net.justmili.mcl.v1.common.configlib.MConfigLoader
import net.justmili.mcl.v1.common.events.*
import net.minecraft.world.InteractionResultHolder

object CommonEventsBridge {

    fun init() {

        // Configs
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register { server, _, _ -> MConfigLoader.reloadFiles(server) }

        // Server Ticks
        ServerTickEvents.START_WORLD_TICK.register { TickEvents.LEVEL_PRE.invoker().onStartTick(it) }
        ServerTickEvents.END_WORLD_TICK.register { TickEvents.LEVEL_POST.invoker().onEndTick(it) }

        // PlayerEvents
        ServerPlayerEvents.AFTER_RESPAWN.register { oldPlayer, newPlayer, alive -> PlayerEvents.RESPAWN.invoker().onRespawn(oldPlayer, newPlayer, alive) }
        ServerPlayerEvents.COPY_FROM.register { oldPlayer, newPlayer, alive -> PlayerEvents.CLONE.invoker().onClone(oldPlayer, newPlayer, alive) }
        AttackEntityCallback.EVENT.register { player, level, hand, entity, hitResult -> PlayerEvents.ATTACK_ENTITY.invoker().onAttackedEntity(player, level, entity, hand, hitResult) }
        // TODO: finish hooking up PlayerEvents

        // Use Events
        UseItemCallback.EVENT.register { player, level, hand ->
            val stack = player.getItemInHand(hand)
            InteractionResultHolder(UseEvents.ITEM_POST.invoker().onUseItemPost(level, player, hand, stack), stack)
        }
        UseBlockCallback.EVENT.register { player, level, hand, hitResult ->
            val pos = hitResult.blockPos
            UseEvents.BLOCK_POST.invoker().onUseBlockPost(level, player, hand, hitResult, level.getBlockState(pos), pos)
        }
        UseEntityCallback.EVENT.register { player, level, hand, entity, hitResult -> UseEvents.ENTITY_POST.invoker().onUseEntityPost(level, player, hand, hitResult, entity) }
    }
}