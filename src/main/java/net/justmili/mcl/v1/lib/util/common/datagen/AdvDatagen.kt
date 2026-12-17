package net.justmili.mcl.v1.lib.util.common.datagen

import com.mojang.datafixers.util.Either
import net.justmili.mcl.v1.lib.util.common.IdUtil
import net.justmili.mcl.v1.lib.util.common.Text
import net.minecraft.advancements.Advancement
import net.minecraft.advancements.FrameType
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.ItemLike

/**
 * Shorthand helpers for advancement data generation.
 */
@Suppress("unused")
object AdvDatagen {

    /**
     * Creates an advancement builder that shows a toast when completed.
     *
     * If [title] or [desc] are a string, they will become translation keys.
     */
    @JvmStatic
    @JvmOverloads
    fun create(parent: Advancement, icon: ItemLike, title: Either<MutableComponent, String>, desc: Either<MutableComponent, String>, frame: FrameType = FrameType.TASK, showInChat: Boolean = true, hidden: Boolean = false): Advancement.Builder =
        Advancement.Builder.advancement().parent(parent).display(icon, Text.toLang(title), Text.toLang(desc), null, frame, true, showInChat, hidden)

    /**
     * Gets a vanilla game advancement by id or path.
     */
    @JvmStatic
    fun getVanilla(idOrPath: Either<ResourceLocation, String>): Advancement = Advancement.Builder.advancement().build(ensureVanillaNamespace(idOrPath))

    private fun ensureVanillaNamespace(idOrPath: Either<ResourceLocation, String>): ResourceLocation {
        val id = IdUtil.getId(idOrPath)
        return if (id.namespace != "minecraft") IdUtil.parse(id.path) else id
    }
}