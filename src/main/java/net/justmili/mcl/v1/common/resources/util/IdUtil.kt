package net.justmili.mcl.v1.common.resources.util

import com.mojang.datafixers.util.Either
import net.justmili.mcl.v1.common.datafixer.util.Either3
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import java.util.function.Predicate

/**
 * Shorthand helpers for resource ids.
 */
@Suppress("UNUSED")
object IdUtil {

    /**
     * Gets parsed [idOrPath] if provided a string into an id, or returns provided id.
     */
    @JvmStatic
    fun getId(idOrPath: Either<ResourceLocation, String>): ResourceLocation = idOrPath.map({ it }, { it.asId() })

    /**
     * Creates a holder predicate that matches [idOrPath].
     *
     * Parses [idOrPath] into an id if provided a string.
     */
    @JvmStatic
    fun <T> isIdOrPath(idOrPath: Either<ResourceLocation, String>): Predicate<Holder<T>> {
        val id = getId(idOrPath)
        return Predicate<Holder<T>> { it.`is`(id) }
    }

    /**
     * Creates a holder predicate that matches [idOrTag].
     */
    @JvmStatic
    fun <T> isIdOrTag(idOrTag: Either<ResourceLocation, TagKey<T>>): Predicate<Holder<T>> = idOrTag.map<Predicate<Holder<T>>>({ id -> Predicate<Holder<T>> { it.`is`(id) } }, { tag -> Predicate<Holder<T>> { it.`is`(tag) } })

    /**
     * Creates a holder predicate that matches [keyOrTag].
     */
    @JvmStatic
    fun <T> isKeyOrTag(keyOrTag: Either<ResourceKey<T>, TagKey<T>>): Predicate<Holder<T>> = keyOrTag.map<Predicate<Holder<T>>>({ key -> Predicate<Holder<T>> { it.`is`(key) } }, { tag -> Predicate<Holder<T>> { it.`is`(tag) } })

    /**
     * Creates a holder predicate that matches [idOrTagOrTest] from provided [ResourceLocation], [TagKey] or holder [Predicate].
     */
    @JvmStatic
    fun <T> isIdOrTagOrTest(idOrTagOrTest: Either3<ResourceLocation, TagKey<T>, Predicate<Holder<T>>>): Predicate<Holder<T>> {
        return idOrTagOrTest.map<Predicate<Holder<T>>>({ id -> Predicate<Holder<T>> { it.`is`(id) } }, { tag -> Predicate<Holder<T>> { it.`is`(tag) } }, { it })
    }

    /**
     * Creates a holder predicate that matches [keyOrTagOrTest] from provided [ResourceKey], [TagKey] or holder [Predicate].
     */
    @JvmStatic
    fun <T> isKeyOrTagOrTest(keyOrTagOrTest: Either3<ResourceKey<T>, TagKey<T>, Predicate<Holder<T>>>): Predicate<Holder<T>> {
        return keyOrTagOrTest.map<Predicate<Holder<T>>>({ key -> Predicate<Holder<T>> { it.`is`(key) } }, { tag -> Predicate<Holder<T>> { it.`is`(tag) } }, { it })
    }

    /**
     * Converts any id to have the default `minecraft` namespace.
     */
    @JvmStatic
    fun ResourceLocation.ensureDefaultNamespace(): ResourceLocation = if (this.namespace != "minecraft") this.path.asId() else this

    /**
     * Converts any namespaced string or path to have the default `minecraft` namespace.
     */
    @JvmStatic
    fun String.ensureDefaultNamespace(): ResourceLocation = this.asId().ensureDefaultNamespace()

    /**
     * Creates an id from a namespace and a path.
     */
    @JvmStatic
    fun asIdOf(modId: String, path: String) = /*? if >= 1.21.1 {*//*ResourceLocation.fromNamespaceAndPath*//*?} else {*/ResourceLocation/*?}*/(modId, path)

    /**
     * Kotlin-only addition to [String]. Converts to an id from a namespaced string.
     * Uses default `minecraft` namespace if string isn't namespaced. See [parse].
     */
    @JvmSynthetic
    fun String.asId() = parse(this)

    /**
     * Creates an id from a namespaced string. Uses default `minecraft` namespace if string isn't namespaced.
     */
    @JvmStatic
    fun parse(path: String): ResourceLocation = /*? if >= 1.21.1 {*//*ResourceLocation.parse*//*?} else {*/ResourceLocation/*?}*/(path)

    /**
     * Creates an id in the `c` (conventional) namespace from [path].
     */
    @JvmStatic
    fun asConv(path: String) = asIdOf("c", path)

    /**
     * Creates an id in the `fabric` namespace from [path].
     */
    @JvmStatic
    fun asFabric(path: String) = asIdOf("fabric", path)

    /**
     * Creates an id in the `quilt` namespace from [path].
     */
    @JvmStatic
    fun asQuilt(path: String) = asIdOf("quilt", path)

    /**
     * Creates an id in the `forge` namespace from [path].
     */
    @JvmStatic
    fun asForge(path: String) = asIdOf("forge", path)

    /**
     * Creates an id in the `neoforge` namespace from [path].
     */
    @JvmStatic
    fun asNeoForge(path: String) = asIdOf("neoforge", path)
}