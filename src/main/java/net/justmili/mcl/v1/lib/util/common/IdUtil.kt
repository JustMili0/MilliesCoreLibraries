package net.justmili.mcl.v1.lib.util.common

import net.minecraft.resources.ResourceLocation

/**
 * Shorthand helpers for resource ids.
 */
@Suppress("UNUSED")
object IdUtil {

    /**
     * Creates an id from a namespace and a path.
     *
     * @param modId namespace of the id
     * @param path  path of the id
     */
    @JvmStatic fun parse(modId: String, path: String) = /*? if >= 1.21.1 {*//*ResourceLocation.fromNamespaceAndPath*//*?} else {*/ResourceLocation/*?}*/(modId, path)

    /**
     * Creates an id in the default `minecraft` namespace.
     *
     * @param path string to parse
     */
    @JvmStatic fun parse(path: String): ResourceLocation = /*? if >= 1.21.1 {*//*ResourceLocation.parse*//*?} else {*/ResourceLocation/*?}*/(path)

    /**
     * Creates an id in the `c` (conventional) namespace.
     *
     * @param path path of the id
     */
    @JvmStatic fun asConv(path: String) = parse("c", path)

    /**
     * Creates an id in the `fabric` namespace.
     *
     * @param path path of the id
     */
    @JvmStatic fun asFabric(path: String) = parse("fabric", path)

    /**
     * Creates an id in the `quilt` namespace.
     *
     * @param path path of the id
     */
    @JvmStatic fun asQuilt(path: String) = parse("quilt", path)

    /**
     * Creates an id in the `forge` namespace.
     *
     * @param path path of the id
     */
    @JvmStatic fun asForge(path: String) = parse("forge", path)

    /**
     * Creates an id in the `neoforge` namespace.
     *
     * @param path path of the id
     */
    @JvmStatic fun asNeoForge(path: String) = parse("neoforge", path)
}