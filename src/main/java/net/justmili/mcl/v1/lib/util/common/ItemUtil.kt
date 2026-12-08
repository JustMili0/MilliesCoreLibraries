package net.justmili.mcl.v1.lib.util.common

import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.level.ItemLike
import java.util.*
import java.util.function.Consumer
import java.util.function.Predicate

//? if >= 26.3 {
/*import net.minecraft.util.Prediction
*/ //?}
//? if >= 1.21.2 {
/*import net.minecraft.server.level.ServerLevel
*/ //?}
//? if >= 1.20.5 {
/*import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.component.CustomData
*/ //?}

@Suppress("UNUSED")
object ItemUtil {

    @JvmStatic
    fun give(player: ServerPlayer, stack: ItemStack) {
        player.inventory.placeItemBackInInventory(stack/*? if >= 26.3 {*//*, Prediction.PREDICTED*//*?}*/)
    }

    /**
     * Removes one item from the first stack in a player's inventory that matches [itemTest].
     *
     * Searches the hotbar and main inventory first, then armor and offhand.
     *
     * @param player   target player
     * @param itemTest [ItemStack] match predicate
     *
     * @return `true` if an item was removed, `false` if no stack matched
     */
    @JvmStatic
    fun removeFirst(player: ServerPlayer, itemTest: Predicate<ItemStack>): Boolean {
        val inventory = player.inventory
        for (slot in 0 until inventory.containerSize) {
            val stack = inventory.getItem(slot)
            if (stack.isEmpty || !itemTest.test(stack)) continue
            inventory.removeItem(slot, 1)
            return true
        }
        return false
    }

    /**
     * Shrinks the stack the entity is holding.
     *
     * Does nothing for players in creative.
     *
     * @param entity target entity
     * @param hand   hand in which the entity holds the item
     * @param count  how many items to remove from the stack. Defaults to `1`
     */
    @JvmStatic
    @JvmOverloads
    fun useHeld(entity: LivingEntity, hand: InteractionHand, count: Int = 1) {
        val stack = entity.getItemInHand(hand)
        //? if >= 1.20.5 {
        /*stack.consume(count, entity)
        */ //?} else {
        if (entity is Player && entity.abilities.instabuild) return
        stack.shrink(count)
        //?}
    }

    /**
     * Shrinks the stack the entity is holding by one and gives a result item.
     *
     * For players the result is placed in the used slot if it empties,
     * otherwise in the next available slot or dropped if the inventory is full.
     * Other entities only receive the result if the used slot empties, unless [dropIfHandOccupied] is set.
     *
     * @param entity             target entity
     * @param hand               hand in which the entity holds the item
     * @param result             result of using the held stack
     * @param dropIfHandOccupied whether non-player entities drop the result if the used slot doesn't empty. Defaults to `false`
     */
    @JvmStatic
    @JvmOverloads
    fun useHeldWithResult(entity: LivingEntity, hand: InteractionHand, result: ItemLike, dropIfHandOccupied: Boolean = false) {
        val held = entity.getItemInHand(hand)
        if (held.isEmpty) return

        val stack = ItemStack(result)
        if (entity is Player) {
            entity.setItemInHand(hand, ItemUtils.createFilledResult(held, entity, stack))
            return
        }

        held./*? if >= 1.20.5 {*//*consume(1, entity)*//*?} else {*/shrink(1)/*?}*/
        if (held.isEmpty) {
            entity.setItemInHand(hand, stack)
        } else if (dropIfHandOccupied) {
            //? if >= 1.21.2 {
            /*(entity.level() as? ServerLevel)?.let { entity.spawnAtLocation(it, stack) }
            */ //?} else {
            entity.spawnAtLocation(stack)
            //?}
        }
    }

    @JvmStatic
    fun customDataOf(stack: ItemStack): CustomDataBuilder = CustomDataBuilder(stack)

    class CustomDataBuilder internal constructor(private val stack: ItemStack) {

        //? if >= 1.20.5 {
        /*fun <T : Any> get(type: DataComponentType<T>): T? = stack.get(type)

        fun <T : Any> get(type: DataComponentType<T>, fallback: T): T = stack.getOrDefault(type, fallback)

        fun <T : Any> set(type: DataComponentType<T>, value: T) = apply { stack.set(type, value) }

        fun has(type: DataComponentType<*>): Boolean = stack.has(type)

        fun remove(type: DataComponentType<*>) = apply { stack.remove(type) }
        */ //?} else {
        @Suppress("UNCHECKED_CAST")
        fun <T : Any> get(key: String, fallback: T): T {
            val tag = copy()
            return when (fallback) {
                is Boolean -> tag.boolOr(key, fallback)
                is Byte -> tag.byteOr(key, fallback)
                is Short -> tag.shortOr(key, fallback)
                is Int -> tag.intOr(key, fallback)
                is Long -> tag.longOr(key, fallback)
                is Float -> tag.floatOr(key, fallback)
                is Double -> tag.doubleOr(key, fallback)
                is String -> tag.stringOr(key, fallback)
                is UUID -> tag.intArrayOrEmpty(key).let { if (it.size == 4) UUIDUtil.uuidFromIntArray(it) else fallback }
                else -> fallback
            } as T
        }

        fun <T : Any> set(key: String, value: T) = edit {
            when (value) {
                is Boolean -> it.putBoolean(key, value)
                is Byte -> it.putByte(key, value)
                is Short -> it.putShort(key, value)
                is Int -> it.putInt(key, value)
                is Long -> it.putLong(key, value)
                is Float -> it.putFloat(key, value)
                is Double -> it.putDouble(key, value)
                is String -> it.putString(key, value)
                is UUID -> it.putIntArray(key, UUIDUtil.uuidToIntArray(value))
                else -> throw IllegalArgumentException("Unsupported custom data type: ${value::class}")
            }
        }

        fun has(key: String): Boolean = copy().contains(key)

        fun remove(key: String) = edit { it.remove(key) }
        //?}

        fun isEmpty(): Boolean = copy().isEmpty

        fun copy(): CompoundTag = stack./*? if >= 1.20.5 {*//*get(DataComponents.CUSTOM_DATA)?.copyTag()*//*?} else {*/tag?.copy()/*?}*/ ?: CompoundTag()

        fun merge(tag: CompoundTag) = edit { it.merge(tag) }

        fun edit(action: Consumer<CompoundTag>) = apply {
            //? if >= 1.20.5 {
            /*CustomData.update(DataComponents.CUSTOM_DATA, stack, action)
            */ //?} else {
            val tag = stack.tag ?: CompoundTag()
            action.accept(tag)
            stack.tag = if (tag.isEmpty) null else tag
            //?}
        }

        //? if < 1.20.5 {
        private fun CompoundTag.boolOr(key: String, fallback: Boolean) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getBoolean(key) else fallback
        private fun CompoundTag.byteOr(key: String, fallback: Byte) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getByte(key) else fallback
        private fun CompoundTag.shortOr(key: String, fallback: Short) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getShort(key) else fallback
        private fun CompoundTag.intOr(key: String, fallback: Int) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getInt(key) else fallback
        private fun CompoundTag.longOr(key: String, fallback: Long) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getLong(key) else fallback
        private fun CompoundTag.floatOr(key: String, fallback: Float) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getFloat(key) else fallback
        private fun CompoundTag.doubleOr(key: String, fallback: Double) = if (contains(key, Tag.TAG_ANY_NUMERIC.toInt())) getDouble(key) else fallback
        private fun CompoundTag.stringOr(key: String, fallback: String) = if (contains(key, Tag.TAG_STRING.toInt())) getString(key) else fallback
        private fun CompoundTag.intArrayOrEmpty(key: String): IntArray = getIntArray(key)
        //?}
    }
}