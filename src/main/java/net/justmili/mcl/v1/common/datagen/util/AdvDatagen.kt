package net.justmili.mcl.v1.common.datagen.util

import net.justmili.mcl.v1.common.resources.util.IdUtil.asId
import net.justmili.mcl.v1.common.resources.util.IdUtil.ensureDefaultNamespace
import net.minecraft.advancements.Advancement
import net.minecraft.advancements.FrameType
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.ItemLike

/**
 * Shorthand helpers for advancement data generation.
 */
@Suppress("unused")
object AdvDatagen {

    /**
     * Creates an advancement builder that shows a toast when completed.
     */
    @JvmStatic
    @JvmOverloads
    fun create(parent: Advancement, icon: ItemLike, title: Component, desc: Component, frame: FrameType = FrameType.TASK, showInChat: Boolean = true, hidden: Boolean = false): Advancement.Builder =
        Advancement.Builder.advancement().parent(parent).display(icon, title, desc, null, frame, true, showInChat, hidden)

    /**
     * Creates an advancement builder that shows a toast when completed. Strings are converted to translatable components.
     */
    @JvmStatic
    @JvmOverloads
    fun create(parent: Advancement, icon: ItemLike, title: String, desc: String, frame: FrameType = FrameType.TASK, showInChat: Boolean = true, hidden: Boolean = false): Advancement.Builder =
        create(parent, icon, Component.translatable(title), Component.translatable(desc), frame, showInChat, hidden)

    /**
     * Gets a vanilla game advancement by id. Default `minecraft` namespace is ensured.
     */
    @JvmStatic
    fun getVanilla(id: ResourceLocation): Advancement = Advancement.Builder.advancement().build(id.ensureDefaultNamespace())

    /**
     * Gets a vanilla game advancement by namespaced string or path. Default `minecraft` namespace is ensured.
     */
    @JvmStatic
    fun getVanilla(path: String): Advancement = getVanilla(path.asId())
}