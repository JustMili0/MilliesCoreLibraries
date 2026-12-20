package net.justmili.mcl.v1.common.world.util

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.*
import java.util.*

//? if >= 1.20.5 {
/*import net.minecraft.core.Holder
*///?}

/**
 * Shorthand helpers for entity attributes and modifiers.
 */
@Suppress("UNUSED")
object AttribUtil {

    /**
     * Creates an attribute modifier.
     *
     * @param id        id of the modifier
     * @param value     value of the attribute modifier
     * @param operation how [value] is applied to the attribute
     */
    @JvmStatic
    fun create(id: ResourceLocation, value: Double, operation: AttributeModifier.Operation) = AttributeModifier(/*? if >= 1.21 {*//*id*//*?} else {*/UUID.nameUUIDFromBytes(id.toString().toByteArray()), id.toString()/*?}*/, value, operation)

    /**
     * Gets an entity's attribute instance.
     *
     * @param entity    target entity
     * @param attribute target attribute
     *
     * @return entity's attribute instance. `null` if entity has no instance of the attribute
     */
    @JvmStatic
    fun get(entity: LivingEntity, attribute: /*? if >= 1.20.5 {*//*Holder<Attribute>*//*?} else {*/Attribute/*?}*/): AttributeInstance? {
        return entity.getAttribute(attribute)
    }

    /**
     * Gets the final value of an entity's attribute, with all attribute modifiers applied.
     *
     * @param entity    target entity
     * @param attribute target attribute
     *
     * @return final value of the attribute
     */
    @JvmStatic
    fun getValue(entity: LivingEntity, attribute: /*? if >= 1.20.5 {*//*Holder<Attribute>*//*?} else {*/Attribute/*?}*/): Double {
        return entity.getAttributeValue(attribute)
    }

    /**
     * Applies a transient modifier to an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * @param instance target attribute instance
     * @param modifier modifier to add
     */
    @JvmStatic
    fun addTransient(instance: AttributeInstance?, modifier: AttributeModifier) {
        instance?.addTransientModifier(modifier)
    }

    /**
     * Applies a permanent modifier to an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * @param instance target attribute instance
     * @param modifier modifier to add
     */
    @JvmStatic
    fun addPermanent(instance: AttributeInstance?, modifier: AttributeModifier) {
        instance?.addPermanentModifier(modifier)
    }

    /**
     * Creates and applies a transient modifier to an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * Also see [create] and [addTransient]
     *
     * @param instance  target attribute instance
     * @param id        id of the modifier
     * @param value     value of the attribute modifier
     * @param operation how [value] is applied to the attribute
     */
    @JvmStatic
    fun addTransient(instance: AttributeInstance?, id: ResourceLocation, value: Double, operation: AttributeModifier.Operation) {
        addTransient(instance, create(id, value, operation))
    }

    /**
     * Creates and applies a permanent modifier to an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * Also see [create] and [addPermanent]
     *
     * @param instance  target attribute instance
     * @param id        id of the modifier
     * @param value     value of the attribute modifier
     * @param operation how [value] is applied to the attribute
     */
    @JvmStatic
    fun addPermanent(instance: AttributeInstance?, id: ResourceLocation, value: Double, operation: AttributeModifier.Operation) {
        addPermanent(instance, create(id, value, operation))
    }

    /**
     * Applies new, or updates an existing transient modifier of an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * @param instance target attribute instance
     * @param modifier modifier to add
     */
    @JvmStatic
    fun addOrUpdate(instance: AttributeInstance?, modifier: AttributeModifier) {
        if (instance == null) return
        //? if >= 1.20.5 {
        /*instance.addOrUpdateTransientModifier(modifier)
        *///?} else {
        instance.removeModifier(modifier)
        instance.addTransientModifier(modifier)
        //?}
    }

    /**
     * Applies new, or replaces an existing permanent modifier of an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * @param instance target attribute instance
     * @param modifier modifier to add
     */
    @JvmStatic
    fun addOrReplace(instance: AttributeInstance?, modifier: AttributeModifier) {
        if (instance == null) return
        //? if >= 1.20.5 {
        /*instance.addOrReplacePermanentModifier(modifier)
        *///?} else {
        instance.removeModifier(modifier)
        instance.addPermanentModifier(modifier)
        //?}
    }

    /**
     * Creates and applies new, or updates an existing transient modifier of an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * @param instance  target attribute instance
     * @param id        id of the modifier
     * @param value     value of the attribute modifier
     * @param operation how [value] is applied to the attribute
     */
    @JvmStatic
    fun addOrUpdate(instance: AttributeInstance?, id: ResourceLocation, value: Double, operation: AttributeModifier.Operation) {
        addOrUpdate(instance, create(id, value, operation))
    }

    /**
     * Creates and applies new, or replaces an existing permanent modifier of an attribute instance.
     *
     * Does nothing if [instance] is `null`.
     *
     * @param instance  target attribute instance
     * @param id        id of the modifier
     * @param value     value of the attribute modifier
     * @param operation how [value] is applied to the attribute
     */
    @JvmStatic
    fun addOrReplace(instance: AttributeInstance?, id: ResourceLocation, value: Double, operation: AttributeModifier.Operation) {
        addOrReplace(instance, create(id, value, operation))
    }
}