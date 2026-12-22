package net.justmili.mcl.core.mixin.datagen;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.justmili.mcl.v1.common.datagen.provider.MLootProviders;
import net.minecraft.data.loot.BlockLootSubProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;

@Mixin(BlockLootSubProvider.class)
public class BlockLootSubProviderMixin {

    @Definition(id = "BLOCK", field = "Lnet/minecraft/core/registries/BuiltInRegistries;BLOCK:Lnet/minecraft/core/DefaultedRegistry;")
    @Definition(id = "iterator", method = "Lnet/minecraft/core/DefaultedRegistry;iterator()Ljava/util/Iterator;")
    @Expression("BLOCK.iterator()")
    @ModifyExpressionValue(method = {"generate(Ljava/util/function/BiConsumer;)V", "run()V"}, at = @At("MIXINEXTRAS:EXPRESSION"), require = 0)
    private Iterator corelibs$knownBlocks(Iterator original) {
        return (Object) this instanceof MLootProviders.KnownBlocksLootProvider provider ? provider.getKnownBlocks().iterator() : original;
    }
}
