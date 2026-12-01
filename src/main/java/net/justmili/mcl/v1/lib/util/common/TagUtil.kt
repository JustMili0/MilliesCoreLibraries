package net.justmili.mcl.v1.lib.util.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.function.Predicate;

public class TagUtil {

    public static <T> TagKey<T> create(ResourceKey<? extends Registry<T>> registries, ResourceLocation id) {
        return TagKey.create(registries, id);
    }

    public static TagKey<Block> block(ResourceLocation id) {
        return create(Registries.BLOCK, id);
    }

    public static TagKey<Item> item(ResourceLocation id) {
        return create(Registries.ITEM, id);
    }

    public static TagKey<Biome> biome(ResourceLocation id) {
        return create(Registries.BIOME, id);
    }

    public static TagKey<EntityType<?>> entityType(ResourceLocation id) {
        return create(Registries.ENTITY_TYPE, id);
    }

    public static TagKey<Enchantment> enchant(ResourceLocation id) {
        return create(Registries.ENCHANTMENT, id);
    }

    public static Predicate<BlockState> hasSimilarBlockTags(BlockState state, TagKey<Block> tag) {
        var tagId = tag.location();
        var namespace = tagId.getNamespace();
        var suffix = "_" + tagId.getPath();
        var prefix = tagId.getPath() + "/";

        var tags = new ArrayList<TagKey<Block>>();
        var tagIterator = state.getTags().iterator();
        while (tagIterator.hasNext()) {
            var next = tagIterator.next();
            var nextId = next.location();
            if (!nextId.getNamespace().equals(namespace)) continue;
            var path = nextId.getPath();
            if (path.endsWith(suffix) || path.startsWith(prefix)) tags.add(next);
        }

        // Same block as the given one always has the tags, so comparing it first skips looking them up
        var block = state.getBlock();
        if (tags.isEmpty()) return s -> s.is(block);
        if (tags.size() == 1) {
            var only = tags.get(0);
            return s -> s.is(block) || s.is(only);
        }

        return s -> {
            if (s.is(block)) return true;
            for (var t : tags) {
                if (s.is(t)) return true;
            }
            return false;
        };
    }
}