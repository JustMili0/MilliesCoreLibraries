package net.justmili.mcl.v1.common.resources.util;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class RegistryUtil {

    public static ResourceKey<CreativeModeTab> addCreativeTab(ResourceLocation id, Supplier<ItemStack> icon, CreativeModeTab.DisplayItemsGenerator itemDisplay) {
        var key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key, FabricItemGroup.builder()
            .title(Component.translatable(id.toLanguageKey("item_group"))).icon(icon).displayItems(itemDisplay).build());
        return key;
    }

    public static Block addBlock(ResourceLocation id, Function<BlockBehaviour.Properties, Block> block) {
        return Registry.register(BuiltInRegistries.BLOCK, id,
            block.apply(BlockBehaviour.Properties.of()/*? if >= 1.21.2 {*//*.setId(ResourceKey.create(Registries.BLOCK, id))*//*?}*/));
    }

    public static Item addBlockItem(ResourceLocation id, Block block) {
        return Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block,
            new Item.Properties()/*? if >= 1.21.2 {*//*.useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id))*//*?}*/));
    }

    public static Item addBlockItemWithCustomItemName(ResourceLocation id, Block block) {
        //? if >= 1.21.2 {
        /*var item = new BlockItem(block, new Item.Properties().useItemDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id)));
         *///?} else {
        var item = new ItemNameBlockItem(block, new Item.Properties());
        //?}
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    public static Item addItem(ResourceLocation id, Function<Item.Properties, Item> item) {
        return Registry.register(BuiltInRegistries.ITEM, id,
            item.apply(new Item.Properties()/*? if >= 1.21.2 {*//*.setId(ResourceKey.create(Registries.ITEM, id))*//*?}*/));
    }

    public static void addMobEffect(ResourceLocation id, MobEffect effect) {
        Registry.register(BuiltInRegistries.MOB_EFFECT, id, effect);
    }

    public static SoundEvent addVariableRangeSoundEvent(ResourceLocation id) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static SoundEvent addFixedRangeSoundEvent(ResourceLocation id, float range) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createFixedRangeEvent(id, range));
    }

    public static ResourceKey<DamageType> addDamageType(ResourceLocation id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, id);
    }

    public static <T> HolderLookup.RegistryLookup<T> lookup(MinecraftServer server, ResourceKey<Registry<T>> registryKey) {
        return server.registryAccess().lookupOrThrow(registryKey);
    }

    public static <T> HolderLookup.RegistryLookup<T> lookup(ServerLevel level, ResourceKey<Registry<T>> registryKey) {
        return lookup(level.getServer(), registryKey);
    }

    public static <T> Optional<Holder.Reference<T>> get(MinecraftServer server, ResourceKey<Registry<T>> registryResource, ResourceKey<T> key) {
        return lookup(server, registryResource).get(key);
    }

    public static <T> Optional<Holder.Reference<T>> get(ServerLevel level, ResourceKey<Registry<T>> registryResource, ResourceKey<T> key) {
        return get(level.getServer(), registryResource, key);
    }

    public static <T> Holder.Reference<T> getOrThrow(MinecraftServer server, ResourceKey<Registry<T>> registryResource, ResourceKey<T> key) {
        return lookup(server, registryResource).getOrThrow(key);
    }

    public static <T> Holder.Reference<T> getOrThrow(ServerLevel level, ResourceKey<Registry<T>> registryResource, ResourceKey<T> key) {
        return getOrThrow(level.getServer(), registryResource, key);
    }
}