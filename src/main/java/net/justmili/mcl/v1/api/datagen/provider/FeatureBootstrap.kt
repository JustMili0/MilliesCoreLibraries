package net.justmili.mcl.v1.api.datagen.provider

import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.features.FeatureUtils
import net.minecraft.data.worldgen.placement.PlacementUtils
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.minecraft.world.level.levelgen.placement.PlacementModifier
import org.jetbrains.annotations.ApiStatus

import net.minecraft.data.worldgen./*? if < 1.20.5 {*/BootstapContext as /*?}*/BootstrapContext

/**
 * Defines the configured features and placed features of a mod.
 *
 * Implement it in a class with a constructor without parameters.
 *
 * Call [bootstrap] in `buildRegistry` of a `DataGeneratorEntrypoint`. See [FabricFeatureProvider] to write the entries to data files.
 */
@Suppress("unused")
@ApiStatus.Experimental
interface FeatureBootstrap {

    /**
     * Adds [buildConfigured] and [buildPlaced] to [RegistrySetBuilder].
     */
    fun bootstrap(builder: RegistrySetBuilder) {
        builder.add(Registries.CONFIGURED_FEATURE) { buildConfigured(it) }
        builder.add(Registries.PLACED_FEATURE) { buildPlaced(it) }
    }

    /**
     * Implement this method to register configured features. See [configuredFeature].
     */
    fun buildConfigured(context: BootstrapContext<ConfiguredFeature<*, *>>)

    /**
     * Implement this method to register placed features. See [placedFeature].
     */
    fun buildPlaced(context: BootstrapContext<PlacedFeature>)

    /**
     * Registers a configured feature under [key] from a [feature] and its [config].
     */
    fun <FC : FeatureConfiguration, F : Feature<FC>> configuredFeature(context: BootstrapContext<ConfiguredFeature<*, *>>, key: ResourceKey<ConfiguredFeature<*, *>>, feature: F, config: FC) {
        FeatureUtils.register(context, key, feature, config)
    }

    /**
     * Registers a placed feature under [key] from a configured [feature] and its [modifiers].
     *
     * The [modifiers] are applied in order.
     */
    fun placedFeature(context: BootstrapContext<PlacedFeature>, key: ResourceKey<PlacedFeature>, feature: ResourceKey<ConfiguredFeature<*, *>>, vararg modifiers: PlacementModifier) {
        PlacementUtils.register(context, key, context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(feature), *modifiers)
    }
}