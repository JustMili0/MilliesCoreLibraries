package net.justmili.mcl.v1.lib.util.common

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack

//? if >= 1.20.5 {
/*import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.component.CustomData
  */ //?} else {
import net.minecraft.nbt.Tag
//?}

/**
 * Helper for adding, removing, getting and setting NBT data for items.
 */
// TODO: expand before documenting. Add missing gets n' shit idk
@Suppress("UNUSED")
object NbtUtil {

    @JvmStatic
    fun custom(): CustomDataBuilder = CustomDataBuilder()

    @JvmStatic
    @JvmOverloads
    fun getBool(stack: ItemStack, key: String, fallback: Boolean = false): Boolean = tagOf(stack).boolOr(key, fallback)

    @JvmStatic
    @JvmOverloads
    fun getInt(stack: ItemStack, key: String, fallback: Int = -1): Int = tagOf(stack).intOr(key, fallback)

    @JvmStatic
    @JvmOverloads
    fun getLong(stack: ItemStack, key: String, fallback: Long = -1L): Long = tagOf(stack).longOr(key, fallback)

    @JvmStatic
    @JvmOverloads
    fun getDouble(stack: ItemStack, key: String, fallback: Double = -1.0): Double = tagOf(stack).doubleOr(key, fallback)

    @JvmStatic
    @JvmOverloads
    fun getFloat(stack: ItemStack, key: String, fallback: Float = -1f): Float = tagOf(stack).floatOr(key, fallback)

    @JvmStatic
    fun getString(stack: ItemStack, key: String, fallback: String): String = tagOf(stack).stringOr(key, fallback)

    @JvmStatic
    fun has(stack: ItemStack, key: String): Boolean = tagOf(stack).contains(key)

    @JvmStatic
    fun remove(stack: ItemStack, key: String) {
        //? if >= 1.20.5 {
        /*CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.remove(key) }
          */ //?} else {
        stack.tag?.remove(key)
        //?}
    }

    //? if >= 1.20.5 {
    /*@JvmStatic
    fun <T : Any> set(stack: ItemStack, type: DataComponentType<T>, value: T): ItemStack {
        stack.set(type, value)
        return stack
    }

    @JvmStatic
    fun <T : Any> get(stack: ItemStack, type: DataComponentType<T>, fallback: T): T = stack.getOrDefault(type, fallback)

    @JvmStatic
    fun <T : Any> get(stack: ItemStack, type: DataComponentType<T>): T? = stack.get(type)

    @JvmStatic
    fun <T : Any> has(stack: ItemStack, type: DataComponentType<T>): Boolean = stack.has(type)

    @JvmStatic
    fun <T : Any> remove(stack: ItemStack, type: DataComponentType<T>) {
        stack.remove(type)
    }

      */ //?} else {
    // todo: idk
    @JvmStatic
    fun set(stack: ItemStack, tag: CompoundTag): ItemStack {
        stack.tag?.merge(tag)
        return stack
    }
    //?}

    private fun tagOf(stack: ItemStack): CompoundTag {
        //? if >= 1.20.5 {
        /*return stack.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: CompoundTag()
          */ //?} else {
        return stack.tag ?: CompoundTag()
        //?}
    }

    //? if >= 1.21.5 {
    /*private fun CompoundTag.boolOr(key: String, fallback: Boolean) = getBooleanOr(key, fallback)
    private fun CompoundTag.intOr(key: String, fallback: Int) = getIntOr(key, fallback)
    private fun CompoundTag.longOr(key: String, fallback: Long) = getLongOr(key, fallback)
    private fun CompoundTag.doubleOr(key: String, fallback: Double) = getDoubleOr(key, fallback)
    private fun CompoundTag.floatOr(key: String, fallback: Float) = getFloatOr(key, fallback)
    private fun CompoundTag.stringOr(key: String, fallback: String) = getStringOr(key, fallback)
        */ //?} else {
    private fun CompoundTag.boolOr(key: String, fallback: Boolean) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getBoolean(key) else fallback
    private fun CompoundTag.intOr(key: String, fallback: Int) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getInt(key) else fallback
    private fun CompoundTag.longOr(key: String, fallback: Long) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getLong(key) else fallback
    private fun CompoundTag.doubleOr(key: String, fallback: Double) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getDouble(key) else fallback
    private fun CompoundTag.floatOr(key: String, fallback: Float) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getFloat(key) else fallback
    private fun CompoundTag.stringOr(key: String, fallback: String) = if (contains(key, Tag.TAG_STRING.toInt())) getString(key) else fallback
    //?}

    class CustomDataBuilder internal constructor() {
        private val tag = CompoundTag()

        fun addBool(key: String, value: Boolean) = apply { tag.putBoolean(key, value) }

        fun addInt(key: String, value: Int) = apply { tag.putInt(key, value) }

        fun addLong(key: String, value: Long) = apply { tag.putLong(key, value) }

        fun addDouble(key: String, value: Double) = apply { tag.putDouble(key, value) }

        fun addFloat(key: String, value: Float) = apply { tag.putFloat(key, value) }

        fun addString(key: String, value: String) = apply { tag.putString(key, value) }

        fun applyToStack(stack: ItemStack): ItemStack {
            //? if >= 1.20.5 {
            /*CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.merge(tag) }
              */ //?} else {
            stack.orCreateTag.merge(tag)
            //?}
            return stack
        }

        fun overwriteStack(stack: ItemStack): ItemStack {
            //? if >= 1.20.5 {
            /*CustomData.set(DataComponents.CUSTOM_DATA, stack, tag.copy())
              */ //?} else {
            stack.tag = tag.copy()
            //?}
            return stack
        }
    }
}