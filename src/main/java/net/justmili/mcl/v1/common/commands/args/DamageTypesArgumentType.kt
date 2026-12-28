package net.justmili.mcl.v1.common.commands.args

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.CommandSyntaxException
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.ResourceArgument
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageType

object DamageTypesArgumentType {

    fun damageTypes(context: CommandBuildContext): ResourceArgument<DamageType> = ResourceArgument.resource(context, Registries.DAMAGE_TYPE)

    @Throws(CommandSyntaxException::class) fun getType(context: CommandContext<CommandSourceStack>, argName: String): Holder.Reference<DamageType> = ResourceArgument.getResource(context, argName, Registries.DAMAGE_TYPE)

    @Throws(CommandSyntaxException::class) fun getTypeKey(context: CommandContext<CommandSourceStack>, argName: String): ResourceKey<DamageType> = getType(context, argName).key()

    @Throws(CommandSyntaxException::class) fun getTypeId(context: CommandContext<CommandSourceStack>, argName: String): ResourceLocation = getTypeKey(context, argName).location()
}