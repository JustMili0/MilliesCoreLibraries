package net.justmili.mcl.v1.common.datagen

import net.minecraft.core.*
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import java.util.*

class LenientGetter<T>(private val lookup: HolderLookup.RegistryLookup<T>) : HolderGetter<T> {

    override fun get(key: ResourceKey<T>): Optional<Holder.Reference<T>> {
        return Optional.of(lookup.get(key).orElseGet { Holder.Reference.createStandAlone(lookup, key) })
    }

    override fun get(tag: TagKey<T>): Optional<HolderSet.Named<T>> = lookup.get(tag)
}