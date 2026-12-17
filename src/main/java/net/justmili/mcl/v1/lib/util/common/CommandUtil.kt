package net.justmili.mcl.v1.lib.util.common

import com.mojang.datafixers.util.Either
import net.justmili.mcl.v1.lib.util.server.Servers
import net.justmili.mcl.v2.lib.util.common.Maths
import net.minecraft.ChatFormatting
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.MinecraftServer

//? if >= 1.21.11 {
/*import net.minecraft.server.permissions.Permission
import net.minecraft.server.permissions.PermissionLevel
*///?}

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
     * @param message      message to send
     * @param allowLogging whether the message is also sent to server operators and logs. Defaults to `true`
     */
    @JvmStatic
    @JvmOverloads
    fun sendOk(source: CommandSourceStack, message: Either<MutableComponent, String>, allowLogging: Boolean = true) {
        source.sendSuccess({ Text.toLiteral(message) }, allowLogging)
    }

    /**
     * Sends a failure message to the command source.
     *
     * @param source  target command source
     * @param message message to send
     */
    @JvmStatic
    fun sendFail(source: CommandSourceStack, message: Either<MutableComponent, String>) {
        source.sendFailure(Text.toLiteral(message).withStyle(ChatFormatting.RED))
    }

    /**
     * Sends a system message to everyone on the server.
     *
     * @param server          target server
     * @param message         message to send
     * @param overlayAboveHud whether the message appears as an overlay above the hotbar
     */
    @JvmStatic
    fun broadcast(server: MinecraftServer, message: Either<MutableComponent, String>, overlayAboveHud: Boolean = false) {
        Servers.broadcast(server, message, overlayAboveHud)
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