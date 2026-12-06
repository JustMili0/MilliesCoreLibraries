package net.justmili.mcl.v1.lib.util.common

import net.justmili.mcl.v1.lib.util.server.Servers
import net.justmili.mcl.v2.lib.util.common.Maths
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer

//? if >= 1.21.11 {
/*import net.minecraft.server.permissions.Permission
import net.minecraft.server.permissions.PermissionLevel
   */ //?}

/**
 * Shorthand helpers for commands.
 */
@Suppress("UNUSED")
object CommandUtil {

    /**
     * Checks numerical permission levels the same way before and after 1.21.11.
     *
     * @param source target command source
     * @param level  permission level, from `0`-`4`
     *
     * @return `true` if the source has the permission level
     */
    @JvmStatic
    fun hasPerms(source: CommandSourceStack, level: Int) = source/*? if >= 1.21.11 {*//*.permissions()*//*?}*/.hasPermission(/*? if >= 1.21.11 {*//*Permission.HasCommandLevel(PermissionLevel.byId(level))*//*?} else {*/Maths.clamp(level, 0, 4)/*?}*/)

    /**
     * Sends a message to the command source.
     *
     * @param source       target command source
     * @param component    message component
     * @param allowLogging whether the message is also sent to server operators and logs. Defaults to `true`
     */
    @JvmStatic
    @JvmOverloads
    fun sendOk(source: CommandSourceStack, component: Component, allowLogging: Boolean = true) {
        source.sendSuccess({ component }, allowLogging)
    }

    /**
     * Sends a plain text message to the command source.
     *
     * @param source       target command source
     * @param string       message string
     * @param allowLogging whether the message is also sent to server operators and logs. Defaults to `true`
     */
    @JvmStatic
    @JvmOverloads
    fun sendOk(source: CommandSourceStack, string: String, allowLogging: Boolean = true) {
        sendOk(source, Component.literal(string), allowLogging)
    }

    /**
     * Sends a failure message to the command source.
     *
     * @param source    target command source
     * @param component message component
     */
    @JvmStatic
    fun sendFail(source: CommandSourceStack, component: Component) {
        source.sendFailure(component)
    }

    /**
     * Sends a plain text failure message to the command source.
     *
     * @param source target command source
     * @param string message string
     */
    @JvmStatic
    fun sendFail(source: CommandSourceStack, string: String) {
        sendFail(source, Component.literal(string))
    }

    /**
     * Sends a system message to everyone on the server.
     *
     * @param server          target server
     * @param component       message component
     * @param overlayAboveHud whether the message appears as an overlay above the hotbar
     */
    @JvmStatic
    fun broadcast(server: MinecraftServer, component: Component, overlayAboveHud: Boolean = false) {
        Servers.broadcast(server, component, overlayAboveHud)
    }

    /**
     * Sends a plain text system message to everyone on the server.
     *
     * @param server          target server
     * @param string          message string
     * @param overlayAboveHud whether the message appears as an overlay above the hotbar
     */
    @JvmStatic
    fun broadcast(server: MinecraftServer, string: String, overlayAboveHud: Boolean = false) {
        broadcast(server, Component.literal(string), overlayAboveHud)
    }

    /**
     * Runs a command as the command source.
     *
     * @param source  target command source to run as
     * @param command command to run
     */
    @JvmStatic
    fun runAs(source: CommandSourceStack, command: String) {
        Servers.runCommandAs(source, command)
    }

    /**
     * Runs a command as the server.
     *
     * @param server  target server
     * @param command command to run
     */
    @JvmStatic
    fun runAsServer(server: MinecraftServer, command: String) {
        Servers.runCommandAsServer(server, command)
    }
}