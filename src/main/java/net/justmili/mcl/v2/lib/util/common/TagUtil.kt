package net.justmili.mcl.v2.lib.util.common

import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate
import kotlin.collections.iterator

@Suppress("UNUSED")
object TagUtil {

    /**
     * Creates a tag key for any registry.
     * 
     * @param registries registry the tag is in
     * @param id         id of the tag
     */
    @JvmStatic
    fun <T : Any> create(registries: ResourceKey<out Registry<T>>, id: ResourceLocation): TagKey<T> = TagKey.create(registries, id)

    /**
     * Creates a block tag key.
     * 
     * @param id id of the tag
     */
    @JvmStatic
    fun block(id: ResourceLocation): TagKey<Block> = create(Registries.BLOCK, id)

    /**
     * Creates an item tag key.
     * 
     * @param id id of the tag
     */
    @JvmStatic
    fun item(id: ResourceLocation): TagKey<Item> = create(Registries.ITEM, id)

    /**
     * Creates a biome tag key.
     * 
     * @param id id of the tag
     */
    @JvmStatic
    fun biome(id: ResourceLocation): TagKey<Biome> = create(Registries.BIOME, id)

    /**
     * Creates an entity type tag key.
     * 
     * @param id id of the tag
     */
    @JvmStatic
    fun entityType(id: ResourceLocation): TagKey<EntityType<*>> = create(Registries.ENTITY_TYPE, id)

    /**
     * Creates an enchantment tag key.
     * 
     * @param id id of the tag
     */
    @JvmStatic
    fun enchant(id: ResourceLocation): TagKey<Enchantment> = create(Registries.ENCHANTMENT, id)

    /**
     * Creates a predicate for blocks similar to [state].
     *
     * A block matches if it is the same block as [state], or has a tag that [state] has from the group of [tag].
     * The tags in a group are the ones in the same namespace named `<name>_<path>` or `<path>/<name>`, where `<path>` is the path of [tag].
     *
     * @param state block state to find similar blocks for
     * @param tag   tag naming the group. Only its id is used, [state] does not have to be in it
     *
     * @return predicate that is `true` for blocks similar to [state]
     */
    @JvmStatic
    fun hasSimilarBlockTags(state: BlockState, tag: TagKey<Block>): Predicate<BlockState> {
        val tagId = tag.location()
        val namespace = tagId.namespace
        val suffix = "_" + tagId.path
        val prefix = tagId.path + "/"
        val similarTags = ArrayList<TagKey<Block>>()
        for (key in state.tags/*? if >= 26.1 {*//*()*//*?}*/.iterator()) {
            val id = key.location()
            val path = id.path
            if (id.namespace == namespace && (path.startsWith(prefix) || path.endsWith(suffix))) similarTags.add(key)
        }
        return Predicate { other -> other.block == state.block || similarTags.any { other.`is`(it) } }
    }
}