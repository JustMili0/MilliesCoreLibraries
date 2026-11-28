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
object NbtUtil {

    @JvmStatic
    fun custom(): CustomDataBuilder = CustomDataBuilder()

    @JvmStatic
    fun getBool(stack: ItemStack, key: String, orElse: Boolean): Boolean = tagOf(stack).boolOr(key, orElse)

    @JvmStatic
    fun getInt(stack: ItemStack, key: String, orElse: Int): Int = tagOf(stack).intOr(key, orElse)

    @JvmStatic
    fun getLong(stack: ItemStack, key: String, orElse: Long): Long = tagOf(stack).longOr(key, orElse)

    @JvmStatic
    fun getDouble(stack: ItemStack, key: String, orElse: Double): Double = tagOf(stack).doubleOr(key, orElse)

    @JvmStatic
    fun getFloat(stack: ItemStack, key: String, orElse: Float): Float = tagOf(stack).floatOr(key, orElse)

    @JvmStatic
    fun getString(stack: ItemStack, key: String, orElse: String): String = tagOf(stack).stringOr(key, orElse)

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
    fun <T : Any> get(stack: ItemStack, type: DataComponentType<T>, orElse: T): T = stack.getOrDefault(type, orElse)

    @JvmStatic
    fun <T : Any> get(stack: ItemStack, type: DataComponentType<T>): T? = stack.get(type)

    @JvmStatic
    fun <T : Any> has(stack: ItemStack, type: DataComponentType<T>): Boolean = stack.has(type)

    @JvmStatic
    fun <T : Any> remove(stack: ItemStack, type: DataComponentType<T>) {
        stack.remove(type)
    }
    */ //?}

    private fun tagOf(stack: ItemStack): CompoundTag {
        //? if >= 1.20.5 {
        /*return stack.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: CompoundTag()
        */ //?} else {
        return stack.tag ?: CompoundTag()
        //?}
    }

    //? if >= 1.21.5 {
    /*private fun CompoundTag.boolOr(key: String, orElse: Boolean) = getBooleanOr(key, orElse)
    private fun CompoundTag.intOr(key: String, orElse: Int) = getIntOr(key, orElse)
    private fun CompoundTag.longOr(key: String, orElse: Long) = getLongOr(key, orElse)
    private fun CompoundTag.doubleOr(key: String, orElse: Double) = getDoubleOr(key, orElse)
    private fun CompoundTag.floatOr(key: String, orElse: Float) = getFloatOr(key, orElse)
    private fun CompoundTag.stringOr(key: String, orElse: String) = getStringOr(key, orElse)
    */ //?} else {
    private fun CompoundTag.boolOr(key: String, orElse: Boolean) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getBoolean(key) else orElse
    private fun CompoundTag.intOr(key: String, orElse: Int) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getInt(key) else orElse
    private fun CompoundTag.longOr(key: String, orElse: Long) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getLong(key) else orElse
    private fun CompoundTag.doubleOr(key: String, orElse: Double) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getDouble(key) else orElse
    private fun CompoundTag.floatOr(key: String, orElse: Float) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getFloat(key) else orElse
    private fun CompoundTag.stringOr(key: String, orElse: String) = if (contains(key, Tag.TAG_STRING.toInt())) getString(key) else orElse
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