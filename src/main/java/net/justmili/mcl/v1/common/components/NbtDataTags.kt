package net.justmili.mcl.v1.common.components

import net.minecraft.world.item.ItemStack

@Deprecated("Deprecated since Minecraft 1.20.5 and marked for removal. Use DataComponents instead when available.")
@Suppress("UNUSED")
object NbtDataTags {

    @JvmStatic
    fun isAlwaysEdible(stack: ItemStack): Boolean {
        val props = stack.item.foodProperties
        return props != null && props.canAlwaysEat()
    }

    object AttributeModifier {
        const val ATTRIBUTE = "AttributeName"
        const val SLOT = "Slot"
    }

    object MapDecor {
        const val ID = "id"
        const val TYPE = "type"
        const val X = "x"
        const val Z = "z"
        const val ROTATION = "rot"
    }

    object HideFlags {
        const val ENCHANTMENTS = 1
        const val ATTRIBUTE_MODIFIERS = 2
        const val UNBREAKABLE = 4
        const val CAN_BREAK = 8
        const val CAN_PLACE_ON = 16
        const val ADDITIONAL = 32
        const val DYED_COLOR = 64
        const val UPGRADES = 128
    }

    const val ITEM_ID = "id"
    const val ITEM_COUNT = "Count"
    const val ITEM_TAG = "tag"
    const val DAMAGE = "Damage"
    const val UNBREAKABLE = "Unbreakable"
    const val DISPLAY = "display"
    const val CUSTOM_NAME = "Name"
    const val LORE = "Lore"
    const val DYED_COLOR = "color"
    const val MAP_COLOR = "MapColor"
    const val ENCHANTMENTS = "Enchantments"
    const val STORED_ENCHANTMENTS = "StoredEnchantments"
    const val CAN_PLACE_ON = "CanPlaceOn"
    const val CAN_BREAK = "CanDestroy"
    const val ATTRIBUTE_MODIFIERS = "AttributeModifiers"
    const val TOOLTIP_DISPLAY = "HideFlags"
    const val REPAIR_COST = "RepairCost"
    const val POTION_CONTENTS = "Potion"
    const val POTION_CUSTOM_COLOR = "CustomPotionColor"
    const val POTION_CUSTOM_EFFECTS = "CustomPotionEffects"
    const val SUSPICIOUS_STEW_EFFECTS = "Effects"
    const val SUSPICIOUS_STEW_EFFECT_ID = "EffectId"
    const val SUSPICIOUS_STEW_EFFECT_DURATION = "EffectDuration"
    const val CHARGED = "Charged"
    const val CHARGED_PROJECTILES = "ChargedProjectiles"
    const val FIREWORKS = "Fireworks"
    const val FIREWORK_EXPLOSION = "Explosion"
    const val FIREWORK_EXPLOSIONS = "Explosions"
    const val FIREWORK_FLIGHT = "Flight"
    const val FIREWORK_TYPE = "Type"
    const val FIREWORK_TRAIL = "Trail"
    const val FIREWORK_FLICKER = "Flicker"
    const val FIREWORK_COLORS = "Colors"
    const val FIREWORK_FADE_COLORS = "FadeColors"
    const val MAP_ID = "map"
    const val MAP_DECORATIONS = "Decorations"
    const val MAP_SCALE_DIRECTION = "map_scale_direction"
    const val MAP_TO_LOCK = "map_to_lock"
    const val LODESTONE_TRACKER_POS = "LodestonePos"
    const val LODESTONE_TRACKER_DIMENSION = "LodestoneDimension"
    const val LODESTONE_TRACKER_TRACKED = "LodestoneTracked"
    const val BANNER_PATTERNS = "Patterns"
    const val BANNER_PATTERN = "Pattern"
    const val BANNER_COLOR = "Color"
    const val BLOCK_CUSTOM_NAME = "CustomName"
    const val POT_DECORATIONS = "sherds"
    const val SIGN_TEXT_FRONT = "front_text"
    const val SIGN_TEXT_BACK = "back_text"
    const val WAXED = "is_waxed"
    const val BEES = "Bees"
    const val BEE_ENTITY_DATA = "EntityData"
    const val BEE_TICKS_IN_HIVE = "TicksInHive"
    const val BEE_MIN_OCCUPATION_TICKS = "MinOccupationTicks"
    const val BEE_FLOWER_POS = "FlowerPos"
    const val BEE_HAS_NECTAR = "HasNectar"
}