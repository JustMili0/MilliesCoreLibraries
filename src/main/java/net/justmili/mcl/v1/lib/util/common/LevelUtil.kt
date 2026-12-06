package net.justmili.mcl.v1.lib.util.common

import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Pair
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import java.util.function.Predicate

/**
 * Shorthand helpers for worlds.
 */
@Suppress("UNUSED")
object LevelUtil {

    /**
     * Finds the closest biome that matches [biomeTest], searching outward from [origin].
     *
     * @param level          target level
     * @param origin         search origin position
     * @param biomeTest      biome matching predicate
     * @param radius         max search radius from origin. Defaults to `6400`
     * @param horizontalStep block distance between sampled horizontal positions. Defaults to `32`
     * @param verticalStep   block distance between sampled vertical positions. Defaults to `64`
     *
     * @return position and biome of the closest match, `null` if none is found within [radius]
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, biomeTest: Predicate<Holder<Biome>>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? {
        return level.findClosestBiome3d(biomeTest, origin, radius, horizontalStep, verticalStep)
    }

    /**
     * Finds the closest biome by [idOrTag], searching outward from [origin]. See [getClosestBiome] with a predicate.
     */
    @JvmStatic
    @JvmOverloads
    fun getClosestBiome(level: ServerLevel, origin: BlockPos, idOrTag: Either<ResourceKey<Biome>, TagKey<Biome>>, radius: Int = 6400, horizontalStep: Int = 32, verticalStep: Int = 64): Pair<BlockPos, Holder<Biome>>? {
        val biomeTest = idOrTag.map({ id -> Predicate<Holder<Biome>> { it.`is`(id) } }, { tag -> Predicate<Holder<Biome>> { it.`is`(tag) } })
        return getClosestBiome(level, origin, biomeTest, radius, horizontalStep, verticalStep)
    }
}