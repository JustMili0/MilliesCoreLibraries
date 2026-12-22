package net.justmili.mcl.v1.common.datagen.provider

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.loot.*
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import java.util.concurrent.CompletableFuture
import java.util.stream.Stream

@Suppress("unused")
abstract class MLootProviders {

    interface KnownBlocksLootProvider {
        val knownBlocks: Iterable<Block>
            get() = emptyList()
    }

    abstract class MLootProvider(packOutput: PackOutput, registries: CompletableFuture<HolderLookup.Provider>, list: List<SubProviderEntry>) : LootTableProvider(packOutput, emptySet(), list/*? if >= 1.20.5 {*//*, registries*//*?}*/) {

        companion object {
            @JvmField val EMPTY_LOOKUP: HolderLookup.Provider = HolderLookup.Provider.create(Stream.empty())
        }
    }

    abstract class BlockLoot protected constructor(lookup: HolderLookup.Provider) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS/*? if >= 1.21 {*//*, lookup*//*?}*/), KnownBlocksLootProvider {

        // Replicates Forge patch so it doesn't generate vanilla loot tables on Forge/Neo port
        override val knownBlocks: Iterable<Block>
            get() = emptyList()

        companion object {
            @JvmField val PARAM_SET: LootContextParamSet = LootContextParamSets.BLOCK
        }
    }

    abstract class EntityLoot protected constructor(lookup: HolderLookup.Provider) : EntityLootSubProvider(FeatureFlags.REGISTRY.allFlags()/*? if >= 1.21 {*//*, lookup*//*?}*/) {

        companion object {
            @JvmField val PARAM_SET: LootContextParamSet = LootContextParamSets.ENTITY
        }
    }

    abstract class ChestLoot protected constructor(lookup: HolderLookup.Provider) : LootTableSubProvider {

        companion object {
            @JvmField val PARAM_SET: LootContextParamSet = LootContextParamSets.CHEST
        }
    }

    abstract class FishingLoot protected constructor(lookup: HolderLookup.Provider) : LootTableSubProvider {

        companion object {
            @JvmField val PARAM_SET: LootContextParamSet = LootContextParamSets.FISHING
        }
    }

    abstract class GiftLoot protected constructor(lookup: HolderLookup.Provider) : LootTableSubProvider {

        companion object {
            @JvmField val PARAM_SET: LootContextParamSet = LootContextParamSets.GIFT
        }
    }

    abstract class PiglinBarterLoot protected constructor(lookup: HolderLookup.Provider) : LootTableSubProvider {

        companion object {
            @JvmField val PARAM_SET: LootContextParamSet = LootContextParamSets.PIGLIN_BARTER
        }
    }

    // TODO: shearing loot
}