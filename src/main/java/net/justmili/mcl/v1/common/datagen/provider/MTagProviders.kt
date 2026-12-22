package net.justmili.mcl.v1.common.datagen.provider

import net.minecraft.core.*
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.IntrinsicHolderTagsProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.entity.decoration.PaintingVariant
import net.minecraft.world.item.Instrument
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset
import net.minecraft.world.level.levelgen.presets.WorldPreset
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.material.Fluid
import java.util.concurrent.CompletableFuture
import java.util.function.Function

import /*? if < 26.2 {*/net.justmili.mcl.v1.common/*?} else {*//*net.minecraft*//*?}*/.reference.BlockItemId
import net.minecraft.world.entity.animal./*? if >= 1.21.11 {*//*feline.*//*?}*/CatVariant
import net.minecraft.data.tags./*? if < 1.21.6 || >= 26.2 {*/TagsProvider/*?} else {*//*KeyTagProvider*//*?}*/ as BaseTagsProvider

@Suppress("unused")
abstract class MTagProviders {

    abstract class TagsProvider<T : Any> protected constructor(output: PackOutput, key: ResourceKey<out Registry<T>>, registries: CompletableFuture<HolderLookup.Provider>, keyGetter: Function<T, ResourceKey<T>>) : IntrinsicHolderTagsProvider<T>(output, key, registries, keyGetter) {

        protected constructor(output: PackOutput, key: ResourceKey<out Registry<T>>, registries: CompletableFuture<HolderLookup.Provider>, registry: DefaultedRegistry<T>) : this(output, key, registries, { registry.getResourceKey(it).orElseThrow() })

        protected fun add(id: ResourceKey<T>, vararg tags: TagKey<T>) {
            for (tag in tags) this.tag(tag).add(id)
        }
    }

    abstract class BlockTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : TagsProvider<Block>(output, Registries.BLOCK, registries, BuiltInRegistries.BLOCK) {

        protected fun add(id: BlockItemId, vararg tags: TagKey<Block>) {
            for (tag in tags) this.tag(tag).add(id.block())
        }
    }

    abstract class FluidTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : TagsProvider<Fluid>(output, Registries.FLUID, registries, BuiltInRegistries.FLUID)

    abstract class PaintingVariantTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<PaintingVariant>(output, Registries.PAINTING_VARIANT, registries)

    abstract class ItemTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : TagsProvider<Item>(output, Registries.ITEM, registries, BuiltInRegistries.ITEM) {
        // TODO: block/item tag bullshittery from across versions. Some block-item stuff
    }

    abstract class InstrumentTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<Instrument>(output, Registries.INSTRUMENT, registries)

    // Enchantment tags only for 1.21+! Let the provider exist before so devs can prep it early
    abstract class EnchantmentTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<Enchantment>(output, Registries.ENCHANTMENT, registries)

    abstract class EntityTypeTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : TagsProvider<EntityType<*>>(output, Registries.ENTITY_TYPE, registries, BuiltInRegistries.ENTITY_TYPE)

    abstract class CatVariantTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<CatVariant>(output, Registries.CAT_VARIANT, registries)

    abstract class WorldPresetTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<WorldPreset>(output, Registries.WORLD_PRESET, registries)

    abstract class FlatLevelGenPresetTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<FlatLevelGeneratorPreset>(output, Registries.FLAT_LEVEL_GENERATOR_PRESET, registries)

    abstract class BiomeTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<Biome>(output, Registries.BIOME, registries)

    abstract class StructureTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<Structure>(output, Registries.STRUCTURE, registries)

    abstract class PoiTypeTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<PoiType>(output, Registries.POINT_OF_INTEREST_TYPE, registries)

    abstract class DamageTypeTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : BaseTagsProvider<DamageType>(output, Registries.DAMAGE_TYPE, registries)

    abstract class GameEventTags protected constructor(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : /*? if < 1.20.5 {*/TagsProvider/*?} else {*//*BaseTagsProvider*//*?}*/<GameEvent>(output, Registries.GAME_EVENT, registries/*? if < 1.20.5 {*/, { event -> event.builtInRegistryHolder().key() }/*?}*/)
}