package net.justmili.mcl.v1.api.datagen.provider

import com.mojang.datafixers.util.Pair
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.Pools
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.levelgen.GenerationStep.Decoration
import net.minecraft.world.level.levelgen.structure.*
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.templatesystem.*
import java.util.function.Function
import net.minecraft.data.worldgen./*? if < 1.20.5 {*/BootstapContext as /*?}*/BootstrapContext

/**
 * Defines the structures, structure sets, template pools and processor lists of a mod.
 *
 * Implement it in a class with a constructor without parameters.
 *
 * Call [bootstrap] in `buildRegistry` of a `DataGeneratorEntrypoint`. See [FabricStructureProvider] to write the entries to data files.
 */
@Suppress("unused")
interface StructureBootstrap {

    /**
     * Adds [buildStructures], [buildProcessors], [buildStructureSets] and [buildPools] to [RegistrySetBuilder].
     */
    fun bootstrap(builder: RegistrySetBuilder) {
        builder.add(Registries.STRUCTURE) { buildStructures(it) }
        builder.add(Registries.PROCESSOR_LIST) { buildProcessors(it) }
        builder.add(Registries.STRUCTURE_SET) { buildStructureSets(it) }
        builder.add(Registries.TEMPLATE_POOL) { buildPools(it) }
    }

    /**
     * Implement this method to register structures. See [structure].
     */
    fun buildStructures(context: BootstrapContext<Structure>)

    /**
     * Implement this method to register processor lists.
     */
    fun buildProcessors(context: BootstrapContext<StructureProcessorList>)

    /**
     * Implement this method to register structure sets. See [structureSet].
     */
    fun buildStructureSets(context: BootstrapContext<StructureSet>)

    /**
     * Implement this method to register template pools. See [pool].
     */
    fun buildPools(context: BootstrapContext<StructureTemplatePool>)

    /**
     * Registers a template pool under [key] from weighted [elements].
     *
     * Each of the [elements] is a pair of a pool element and its weight.
     *
     * @param fallback   template pool to use when no element fits
     * @param projection how the elements adapt to the terrain
     */
    fun pool(context: BootstrapContext<StructureTemplatePool>, key: ResourceKey<StructureTemplatePool>, fallback: ResourceKey<StructureTemplatePool>, projection: StructureTemplatePool.Projection, vararg elements: Pair<Function<StructureTemplatePool.Projection, out StructurePoolElement>, Int>) {
        context.register(key, StructureTemplatePool(getPool(context, fallback), elements.toList(), projection))
    }

    /**
     * Registers a template pool with `Pools.EMPTY` as its fallback. See [pool] with a fallback.
     */
    fun pool(context: BootstrapContext<StructureTemplatePool>, key: ResourceKey<StructureTemplatePool>, projection: StructureTemplatePool.Projection, vararg elements: Pair<Function<StructureTemplatePool.Projection, out StructurePoolElement>, Int>) {
        pool(context, key, Pools.EMPTY, projection, *elements)
    }

    /**
     * Creates the settings of a structure that generates in [biomes] during world generation [step].
     *
     * @param spawnOverrides    mob spawn overrides of the biome the structure generates in
     * @param terrainAdaptation how the terrain around the structure adapts to it
     */
    fun structure(context: BootstrapContext<Structure>, biomes: TagKey<Biome>, spawnOverrides: Map<MobCategory, StructureSpawnOverride>, step: Decoration, terrainAdaptation: TerrainAdjustment): Structure.StructureSettings =
        Structure.StructureSettings(getBiome(context, biomes), spawnOverrides, step, terrainAdaptation)

    /**
     * Registers a processor list under [key] from [processors].
     *
     * The [processors] are applied in order.
     */
    fun processors(context: BootstrapContext<StructureProcessorList>, key: ResourceKey<StructureProcessorList>, vararg processors: StructureProcessor) {
        context.register(key, StructureProcessorList(processors.toList()))
    }

    /**
     * Registers a structure set under [key] that places [structure] with [placement].
     */
    fun structureSet(context: BootstrapContext<StructureSet>, key: ResourceKey<StructureSet>, placement: StructurePlacement, structure: ResourceKey<Structure>) {
        context.register(key, StructureSet(getStructure(context, structure), placement))
    }

    /**
     * Registers a structure set under [key] that places one of [entries] with [placement], picked by weight. See [structureSetEntry].
     */
    fun structureSet(context: BootstrapContext<StructureSet>, key: ResourceKey<StructureSet>, placement: StructurePlacement, vararg entries: StructureSet.StructureSelectionEntry) {
        context.register(key, StructureSet(entries.toList(), placement))
    }

    /**
     * Creates a structure set entry of [structure] with a [weight].
     *
     * A higher [weight] makes the entry more likely to be picked compared to the other entries.
     */
    fun structureSetEntry(context: BootstrapContext<StructureSet>, structure: ResourceKey<Structure>, weight: Int): StructureSet.StructureSelectionEntry =
        StructureSet.entry(getStructure(context, structure), weight)

    /**
     * Gets the biome registered under [key].
     */
    fun getBiome(context: BootstrapContext<*>, key: ResourceKey<Biome>): Holder.Reference<Biome> = context.lookup(Registries.BIOME).getOrThrow(key)

    /**
     * Gets the biomes in [tag].
     */
    fun getBiome(context: BootstrapContext<*>, tag: TagKey<Biome>): HolderSet.Named<Biome> = context.lookup(Registries.BIOME).getOrThrow(tag)

    /**
     * Gets the structure registered under [key].
     */
    fun getStructure(context: BootstrapContext<*>, key: ResourceKey<Structure>): Holder.Reference<Structure> = context.lookup(Registries.STRUCTURE).getOrThrow(key)

    /**
     * Gets the processor list registered under [key].
     */
    fun getProcessor(context: BootstrapContext<*>, key: ResourceKey<StructureProcessorList>): Holder.Reference<StructureProcessorList> = context.lookup(Registries.PROCESSOR_LIST).getOrThrow(key)

    /**
     * Gets the template pool registered under [key].
     */
    fun getPool(context: BootstrapContext<*>, key: ResourceKey<StructureTemplatePool>): Holder.Reference<StructureTemplatePool> = context.lookup(Registries.TEMPLATE_POOL).getOrThrow(key)
}