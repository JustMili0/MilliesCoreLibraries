package net.justmili.mcl.v1.common.world.util

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.server.MinecraftServer
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Shorthand helpers for timed code execution.
 */
object TickUtil {
    @Environment(EnvType.CLIENT)
    private val clientQueue = ConcurrentLinkedQueue<WorkItem>()
    private val serverQueue = ConcurrentLinkedQueue<WorkItem>()

    @Environment(EnvType.CLIENT)
    internal fun initClientQueue() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvents.EndTick {
            clientQueue.removeIf { item: WorkItem ->
                if (--item.waitTicks <= 0) {
                    item.task.run()
                    return@removeIf true
                }
                false
            }
        })
    }

    internal fun initServerQueue() {
        ServerTickEvents.END_SERVER_TICK.register(ServerTickEvents.EndTick {
            serverQueue.removeIf { item: WorkItem ->
                if (--item.waitTicks <= 0) {
                    item.task.run()
                    return@removeIf true
                }
                false
            }
        })
    }

    /**
     * Allows running code on the client after a certain amount of ticks.
     *
     * @param ticks  ticks to wait
     * @param task runnable code
     */
    @JvmStatic
    @Environment(EnvType.CLIENT)
    fun runAfterClientTicks(ticks: Int, task: Runnable) {
        clientQueue.add(WorkItem(task, ticks))
    }

    /**
     * Allows running code on the server after a certain amount of ticks.
     *
     * @param ticks  ticks to wait
     * @param task runnable code
     */
    @JvmStatic
    fun runAfterServerTicks(ticks: Int, task: Runnable) {
        serverQueue.add(WorkItem(task, ticks))
    }

    /**
     * Runs code on the next client tick.
     *
     * @param client target client
     * @param task   runnable code
     */
    @JvmStatic
    @Environment(EnvType.CLIENT)
    fun runNextClientTick(client: Minecraft?, task: Runnable) {
        client?.execute(task)
    }

    /**
     * Runs code on the next server tick.
     *
     * @param server target client
     * @param task   runnable code
     */
    @JvmStatic
    fun runNextServerTick(server: MinecraftServer?, task: Runnable) {
        server?.execute(task)
    }

    private class WorkItem(var task: Runnable, var waitTicks: Int)
}