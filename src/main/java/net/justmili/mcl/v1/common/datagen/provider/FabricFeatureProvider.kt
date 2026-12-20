package net.justmili.mcl.v1.common.datagen.provider

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import java.util.concurrent.CompletableFuture

/**
 * Add configured features and placed features with a [FeatureBootstrap] in `buildRegistry` of a `DataGeneratorEntrypoint`.
 *
 * Register an instance of the class with `FabricDataGenerator.Pack.addProvider` in the same `DataGeneratorEntrypoint`.
 */
@Suppress("unused")
abstract class FabricFeatureProvider(output: FabricDataOutput, registries: CompletableFuture<HolderLookup.Provider>) : FabricDynamicRegistryProvider(output, registries) {

    override fun configure(registries: HolderLookup.Provider, entries: Entries) {
        entries.addAll(registries.lookupOrThrow(Registries.CONFIGURED_FEATURE))
        entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE))
    }

    override fun getName(): String = "Features"
}