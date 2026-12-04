package net.justmili.mcl.v1.lib.util.common

import com.mojang.serialization.Codec
import net.fabricmc.fabric.api.attachment.v1.*
import net.minecraft.resources.ResourceLocation
import java.util.function.UnaryOperator

//? if >= 1.21.4 {
/*import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
      */ //?}

/**
 * Shorthand helpers for use of Fabric Data Attachments API.
 */
@Suppress("UNUSED", "UnstableApiUsage")
object FdaUtil {

    /**
     * Creates and registers an attachment that is kept on death.
     *
     * Without a provided [codec] the value is cleared on game restart.
     * With a [codec] it is saved in the target's data and persists between restarts.
     *
     * @param id           id of the attachment
     * @param defaultValue default value of the attachment
     * @param codec        optional codec for restart persistence
     */
    @JvmStatic
    @JvmOverloads
    fun <A : Any> create(id: ResourceLocation, defaultValue: A, codec: Codec<A>? = null): AttachmentType<A> {
        return register(id) { builder ->
            val base = builder.initializer { defaultValue }.copyOnDeath()
            if (codec != null) base.persistent(codec)
        }
    }

    //? if >= 1.21.4 {
    /*/**
     * Creates and registers an attachment that is kept on death and synced to its target (the player it is attached to).
     *
     * The value is cleared on game restart.
     *
     * @param id           id of the attachment
     * @param defaultValue default value of the attachment
     * @param streamCodec  codec used for value synchronization between client and server
     */
    @JvmStatic
    fun <A : Any> create(id: ResourceLocation, defaultValue: A, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, A>): AttachmentType<A> {
        return register(id) { it.initializer { defaultValue }.copyOnDeath().syncWith(streamCodec, AttachmentSyncPredicate.targetOnly()) }
    }
       */ //?}

    /**
     * Checks if a target has a value for an attachment.
     *
     * Prefer `target.hasAttached(variable)` directly. Added only for consistency with [set] and [get].
     */
    @JvmStatic
    fun <A : Any> has(target: AttachmentTarget, variable: AttachmentType<A>): Boolean = target.hasAttached(variable)

    /**
     * Sets the value of an attachment on a target.
     *
     * Prefer `target.setAttached(variable, value)` directly. Added only for consistency with [has] and [get].
     */
    @JvmStatic
    fun <A : Any> set(target: AttachmentTarget, variable: AttachmentType<A>, value: A) {
        target.setAttached(variable, value)
    }

    /**
     * Gets the value of an attachment on a target.
     *
     * With a [defaultValue], returns it if the target has no value. Without one, throws if the target has no value.
     * The default is only returned, not set on the target.
     */
    @JvmStatic
    @JvmOverloads
    fun <A : Any> get(target: AttachmentTarget, variable: AttachmentType<A>, defaultValue: A? = null): A {
        return defaultValue?.let { target.getAttachedOrElse(variable, it) } ?: target.getAttachedOrThrow(variable)
    }

    /**
     * Gets value of provided [Boolean] attachment. Falls back to `false` if the target has no value.
     */
    @JvmStatic
    fun getBool(target: AttachmentTarget, variable: AttachmentType<Boolean>): Boolean = get(target, variable, false)

    /**
     * Gets value of provided [String] attachment. Falls back to `null` if the target has no value.
     */
    @JvmStatic
    fun getString(target: AttachmentTarget, variable: AttachmentType<String>): String? = target.getAttached(variable)

    /**
     * Gets value of provided [Integer] attachment. Falls back to `-1` if the target has no value.
     */
    @JvmStatic
    fun getInt(target: AttachmentTarget, variable: AttachmentType<Int>): Int = get(target, variable, -1)

    /**
     * Gets value of provided [Long] attachment. Falls back to `-1L` if the target has no value.
     */
    @JvmStatic
    fun getLong(target: AttachmentTarget, variable: AttachmentType<Long>): Long = get(target, variable, -1L)

    /**
     * Gets value of provided [Float] attachment. Falls back to `-1f` if the target has no value.
     */
    @JvmStatic
    fun getFloat(target: AttachmentTarget, variable: AttachmentType<Float>): Float = get(target, variable, -1f)

    /**
     * Gets value of provided [Double] attachment. Falls back to `-1.0` if the target has no value.
     */
    @JvmStatic
    fun getDouble(target: AttachmentTarget, variable: AttachmentType<Double>): Double = get(target, variable, -1.0)

    /**
     * Removes the value of an attachment from a target.
     *
     * Added only for consistency. Prefer `target.removeAttached(variable)` directly.
     */
    @JvmStatic
    fun <A : Any> remove(target: AttachmentTarget, variable: AttachmentType<A>) {
        target.removeAttached(variable)
    }

    /**
     * Replaces the value of an attachment on a target with the result of [operator].
     *
     * Added only for consistency. Prefer `target.modifyAttached(variable, operator)` directly.
     */
    @JvmStatic
    fun <A : Any> modify(target: AttachmentTarget, variable: AttachmentType<A>, operator: UnaryOperator<A>) {
        target.modifyAttached(variable, operator)
    }

    private fun <A : Any> register(id: ResourceLocation, configure: (AttachmentRegistry.Builder<A>) -> Unit): AttachmentType<A> {
        //? if >= 1.21.1 {
        /*return AttachmentRegistry.create(id) { configure(it) }
          */ //?} else {
        val builder = AttachmentRegistry.builder<A>()
        configure(builder)
        return builder.buildAndRegister(id)
        //?}
    }
}