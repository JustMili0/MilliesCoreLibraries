package net.justmili.mcl.v1.common.datagen.provider

import com.google.gson.JsonObject
import com.mojang.serialization.JsonOps
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider
import net.justmili.mcl.v1.common.datagen.LenientGetter
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.*
import net.minecraft.data.worldgen.BiomeDefaultFeatures
import net.minecraft.data.worldgen.Carvers
import net.minecraft.data.worldgen.biome.OverworldBiomes
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.*
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.biome.*
import net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier
import net.minecraft.world.level.levelgen.GenerationStep
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

/**
 * Extend this class and implement [generateBiomes].
 *
 * Register an instance of the class with `FabricDataGenerator.Pack.addProvider` in a `DataGeneratorEntrypoint`.
 */
@Suppress("unused")
abstract class FabricBiomeProvider(private val output: FabricDataOutput, private val registries: CompletableFuture<HolderLookup.Provider>) : DataProvider {

    /**
     * Implement this method to register biomes to generate.
     *
     * Every [BiomeBuilder] starts with a forest's climate, colors and sounds, and empty carvers, features and spawners.
     */
    protected abstract fun generateBiomes(builder: BiomeBuilder)

    override fun run(writer: CachedOutput): CompletableFuture<*> {
        return registries.thenCompose { lookup ->
            val builder = BiomeBuilder(lookup)
            generateBiomes(builder)
            val path = output.createPathProvider(PackOutput.Target.DATA_PACK, "worldgen/biome")
            CompletableFuture.allOf(*builder.entries.map { [key, json] -> DataProvider.saveStable(writer, json, path.json(key.location())) }.toTypedArray())
        }
    }

    override fun getName(): String = "Biomes"

    class BiomeBuilder internal constructor(private val registries: HolderLookup.Provider) {
        internal val entries = HashMap<ResourceKey<Biome>, JsonObject>()
        private val ops = RegistryOps.create(JsonOps.INSTANCE, registries)
        private var state = ProviderState(registries)

        /**
         * Registers a biome. [biome] configures it, starting from a forest's defaults.
         */
        fun add(id: ResourceKey<Biome>, biome: Consumer<BiomeBuilder>) {
            state = ProviderState(registries)
            biome.accept(this)
            if (entries.put(id, build(id)) != null) throw IllegalStateException("Duplicate biome ${id.location()}")
        }

        /**
         * Sets the temperature of the biome. Vanilla uses `-0.7f`-`2f`, although there is no real limit.
         *
         * Higher values make a hotter biome, lower values make a colder biome.
         */
        fun temperature(temperature: Float): BiomeBuilder = apply { state.temperature = temperature }

        /**
         * Sets the downfall of the biome, clamped to `0`-`1f`.
         * Controls how lush the grass and foliage are.
         *
         * Can be overridden by [grassColorOverride] and [foliageColorOverride].
         */
        fun humidity(downfall: Float): BiomeBuilder = apply { state.downfall = downfall }

        /**
         * Sets whether rain and snow can fall in the biome.
         *
         * Combines with [temperature] - snows below `0.15f` and rains above.
         */
        fun hasWeatherEvents(hasPrecipitation: Boolean): BiomeBuilder = apply { state.hasPrecipitation = hasPrecipitation }

        /**
         * Optionally changes biome temperature by position.
         *
         * [Biome.TemperatureModifier.FROZEN] makes ice-free patches with a temperature of `0.2f`. [Biome.TemperatureModifier.NONE] changes nothing.
         */
        fun temperatureModifier(modifier: Biome.TemperatureModifier): BiomeBuilder = apply { state.temperatureModifier = modifier }

        /**
         * Sets the color of the sky.
         *
         * Calculates overworld sky color by [temperature] when not set.
         */
        fun skyColor(color: Int): BiomeBuilder = apply { state.skyColor = color }

        fun fogColor(color: Int): BiomeBuilder = apply { state.fogColor = color }

        fun waterColor(color: Int): BiomeBuilder = apply { state.waterColor = color }

        fun waterFogColor(color: Int): BiomeBuilder = apply { state.waterFogColor = color }

        /**
         * Optionally replaces the grass color that [temperature] and [humidity] would produce.
         */
        fun grassColorOverride(color: Int): BiomeBuilder = apply { state.grassColorOverride = color }

        /**
         * Optionally replaces the foliage color that [temperature] and [humidity] would produce.
         */
        fun foliageColorOverride(color: Int): BiomeBuilder = apply { state.foliageColorOverride = color }

        /**
         * Optionally changes how the grass color is calculated.
         *
         * [GrassColorModifier.DARK_FOREST] darkens it, [GrassColorModifier.SWAMP] varies it by position and [GrassColorModifier.NONE] changes nothing.
         */
        fun grassColorModifier(modifier: GrassColorModifier): BiomeBuilder = apply { state.grassColorModifier = modifier }

        /**
         * Sets the cave ambience that plays in the dark.
         *
         * Pass `null` for none.
         */
        fun ambientMoodSounds(ambientMoodSounds: AmbientMoodSettings?): BiomeBuilder = apply { state.ambientMoodSounds = ambientMoodSounds }

        /**
         * Sets the background music of the biome.
         *
         * Pass `null` to use the game's default music.
         */
        fun music(music: Music?): BiomeBuilder = apply { state.music = music }

        /**
         * Sets the chance that creatures spawn when a chunk generates, below `1f`.
         *
         * Defaults to `0.1f`.
         */
        fun creatureSpawnProbability(probability: Float): BiomeBuilder = apply { state.mobSpawnSettings.creatureGenerationProbability(probability) }

        /**
         * Adds a spawn entry to the biome.
         *
         * @param entity   target entity
         * @param category category the entity counts towards
         * @param weight   chance of this entry compared to the others in its category
         * @param min      smallest group to spawn
         * @param max      largest group to spawn
         */
        fun spawn(entity: EntityType<*>, category: MobCategory, weight: Int, min: Int, max: Int): BiomeBuilder = apply { state.mobSpawnSettings.addSpawn(category, MobSpawnSettings.SpawnerData(entity, weight, min, max)) }

        /**
         * Limits how densely an entity spawns.
         *
         * Every spawned entity adds its charge to the area, and spawning stops when that passes the energy budget.
         *
         * @param entity       target entity
         * @param energyBudget most charge the area can hold
         * @param charge       charge every spawned entity adds
         */
        fun spawnCost(entity: EntityType<*>, energyBudget: Double, charge: Double): BiomeBuilder = apply { state.mobSpawnSettings.addMobCharge(entity, charge, energyBudget) }

        /**
         * Edits the spawn settings with vanilla's builder.
         *
         * See [spawn] and [spawnCost] to add a single entry.
         */
        fun mobSpawnSettings(settings: Consumer<MobSpawnSettings.Builder>): BiomeBuilder = apply { settings.accept(state.mobSpawnSettings) }

        /**
         * Edits the special effects with vanilla's builder.
         *
         * Runs after all other effect values, so it can overwrite them.
         *
         * Calls stack and run in order.
         */
        fun effects(effects: Consumer<BiomeSpecialEffects.Builder>): BiomeBuilder = apply { state.effects = state.effects?.andThen(effects) ?: effects }

        /**
         * Edits the generation settings with vanilla's builder.
         *
         * Features generate in the order they are added within their step.
         */
        fun generation(settings: Consumer<BiomeGenerationSettings.Builder>): BiomeBuilder = apply { settings.accept(state.generation) }

        /**
         * Adds the generation every vanilla overworld biome shares.
         *
         * Call it before [generation], like vanilla does.
         */
        fun sharedOverworldGeneration(
            surfaceFreezing: Boolean,
            lavaLakesSurface: Boolean,
            lavaLakesUnderground: Boolean,
            waterSprings: Boolean,
            lavaSprings: Boolean,
            canyons: Boolean,
            caves: Boolean,
            extraCaves: Boolean,
            crystalFormations: Boolean,
            monsterRooms: Boolean,
            undergroundVariety: Boolean
        ): BiomeBuilder =
            apply {
                val gen = state.generation
                if (caves) gen.addCarver(/*? if < 1.21.2 {*/GenerationStep.Carving.AIR, /*?}*/Carvers.CAVE)
                if (extraCaves) gen.addCarver(/*? if < 1.21.2 {*/GenerationStep.Carving.AIR, /*?}*/Carvers.CAVE_EXTRA_UNDERGROUND)
                if (canyons) gen.addCarver(/*? if < 1.21.2 {*/GenerationStep.Carving.AIR, /*?}*/Carvers.CANYON)
                if (lavaLakesUnderground) gen.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND)
                if (lavaLakesSurface) gen.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_SURFACE)
                if (crystalFormations) BiomeDefaultFeatures.addDefaultCrystalFormations(gen)
                if (monsterRooms) BiomeDefaultFeatures.addDefaultMonsterRoom(gen)
                if (undergroundVariety) BiomeDefaultFeatures.addDefaultUndergroundVariety(gen)
                if (waterSprings) gen.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, MiscOverworldPlacements.SPRING_WATER)
                if (lavaSprings) gen.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, MiscOverworldPlacements.SPRING_LAVA)
                if (surfaceFreezing) BiomeDefaultFeatures.addSurfaceFreezing(gen)
            }

        /**
         * Makes the biome load only when all [conditions] pass.
         *
         * Replaces conditions set earlier.
         */
        fun conditions(vararg conditions: ConditionJsonProvider): BiomeBuilder = apply { state.conditions = conditions }

        private fun build(id: ResourceKey<Biome>): JsonObject {
            val effects = BiomeSpecialEffects.Builder()
                .fogColor(state.fogColor)
                .waterColor(state.waterColor)
                .waterFogColor(state.waterFogColor)
                .skyColor(state.skyColor ?: OverworldBiomes.calculateSkyColor(state.temperature))
                .grassColorModifier(state.grassColorModifier)
            state.grassColorOverride?.let { effects.grassColorOverride(it) }
            state.foliageColorOverride?.let { effects.foliageColorOverride(it) }
            state.ambientMoodSounds?.let { effects.ambientMoodSound(it) }
            state.music?.let { effects.backgroundMusic(it) }
            state.effects?.accept(effects)

            val biome = Biome.BiomeBuilder()
                .hasPrecipitation(state.hasPrecipitation)
                .temperature(state.temperature)
                .downfall(state.downfall)
                .temperatureAdjustment(state.temperatureModifier)
                .specialEffects(effects.build())
                .mobSpawnSettings(state.mobSpawnSettings.build())
                .generationSettings(state.generation.build())
                .build()

            val result = Biome.DIRECT_CODEC.encodeStart(ops, biome)
            val json = result.result().orElseThrow { IllegalStateException("Could not encode biome ${id.location()}: ${result.error().map { it.message() }.orElse("unknown error")}") }.asJsonObject
            if (state.conditions.isNotEmpty()) ConditionJsonProvider.write(json, *state.conditions)
            return json
        }

        private class ProviderState(registries: HolderLookup.Provider) {
            var temperature = 0.6f
            var downfall = 0.6f
            var hasPrecipitation = true
            var temperatureModifier = Biome.TemperatureModifier.NONE
            var skyColor: Int? = null
            var fogColor = 0xC0D8FF
            var waterColor = 0x3F76E4
            var waterFogColor = 0x050533
            var grassColorOverride: Int? = null
            var foliageColorOverride: Int? = null
            var grassColorModifier = GrassColorModifier.NONE
            var ambientMoodSounds: AmbientMoodSettings? = AmbientMoodSettings.LEGACY_CAVE_SETTINGS
            var music: Music? = Musics.createGameMusic(SoundEvents.MUSIC_BIOME_FOREST)
            val mobSpawnSettings = MobSpawnSettings.Builder()
            var effects: Consumer<BiomeSpecialEffects.Builder>? = null
            val generation = BiomeGenerationSettings.Builder(LenientGetter(registries.lookupOrThrow(Registries.PLACED_FEATURE)), LenientGetter(registries.lookupOrThrow(Registries.CONFIGURED_CARVER)))
            var conditions: Array<out ConditionJsonProvider> = emptyArray<ConditionJsonProvider>()
        }
    }
}