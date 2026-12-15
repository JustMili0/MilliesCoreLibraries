package net.justmili.mcl.v1.api.datagen.provider

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import org.jetbrains.annotations.ApiStatus
import java.util.concurrent.CompletableFuture

/**
 * Add structures, structure sets, template pools and processor lists with a `RegistrySetBuilder` in `buildRegistry` of a `DataGeneratorEntrypoint`.
 *
 * Register an instance of the class with `FabricDataGenerator.Pack.addProvider` in the same `DataGeneratorEntrypoint`.
 */
@Suppress("unused")
@ApiStatus.Experimental
abstract class FabricStructureProvider(output: FabricDataOutput, registries: CompletableFuture<HolderLookup.Provider>) : FabricDynamicRegistryProvider(output, registries) {

    override fun configure(registries: HolderLookup.Provider, entries: Entries) {
        entries.addAll(registries.lookupOrThrow(Registries.STRUCTURE))
        entries.addAll(registries.lookupOrThrow(Registries.STRUCTURE_SET))
        entries.addAll(registries.lookupOrThrow(Registries.TEMPLATE_POOL))
        entries.addAll(registries.lookupOrThrow(Registries.PROCESSOR_LIST))
    }

    override fun getName(): String = "Structures"
}