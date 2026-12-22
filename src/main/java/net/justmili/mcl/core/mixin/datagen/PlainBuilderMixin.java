package net.justmili.mcl.core.mixin.datagen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(BiomeGenerationSettings.PlainBuilder.class)
public abstract class PlainBuilderMixin {

    @WrapOperation(method = "addFeature(ILnet/minecraft/core/Holder;)Lnet/minecraft/world/level/biome/BiomeGenerationSettings$PlainBuilder;", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private <E> boolean corelibs$preventFeatureReuse(List instance, E e, Operation<Boolean> original) {
        return !instance.contains(e) && original.call(instance, e); // Prevent adding duplicate features during data generation.
    }
}