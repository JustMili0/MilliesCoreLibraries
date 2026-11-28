package net.justmili.mcl.v1.lib.components

import net.minecraft.world.item.ItemStack

@Deprecated("Deprecated since Minecraft 1.20.5 and marked for removal. Use DataComponents instead when available.")
object CompoundTags {

    @JvmStatic
    fun isAlwaysEdible(stack: ItemStack): Boolean {
        val props = stack.item.foodProperties
        return props != null && props.canAlwaysEat()
    }

    object AttributeModifier {
        const val ATTRIBUTE: String = "AttributeName"
        const val SLOT: String = "Slot"
    }

    object MapDecoration {
        const val ID: String = "id"
        const val TYPE: String = "type"
        const val X: String = "x"
        const val Z: String = "z"
        const val ROTATION: String = "rot"
    }

    object HideFlags {
        const val ENCHANTMENTS: Int = 1
        const val ATTRIBUTE_MODIFIERS: Int = 2
        const val UNBREAKABLE: Int = 4
        const val CAN_BREAK: Int = 8
        const val CAN_PLACE_ON: Int = 16
        const val ADDITIONAL: Int = 32
        const val DYED_COLOR: Int = 64
        const val UPGRADES: Int = 128
    }

    const val ITEM_ID: String = "id"
    const val ITEM_COUNT: String = "Count"
    const val ITEM_TAG: String = "tag"
    const val DAMAGE: String = "Damage"
    const val UNBREAKABLE: String = "Unbreakable"
    const val DISPLAY: String = "display"
    const val CUSTOM_NAME: String = "Name"
    const val LORE: String = "Lore"
    const val DYED_COLOR: String = "color"
    const val MAP_COLOR: String = "MapColor"
    const val ENCHANTMENTS: String = "Enchantments"
    const val STORED_ENCHANTMENTS: String = "StoredEnchantments"
    const val CAN_PLACE_ON: String = "CanPlaceOn"
    const val CAN_BREAK: String = "CanDestroy"
    const val ATTRIBUTE_MODIFIERS: String = "AttributeModifiers"
    const val TOOLTIP_DISPLAY: String = "HideFlags"
    const val REPAIR_COST: String = "RepairCost"
    const val POTION_CONTENTS: String = "Potion"
    const val POTION_CUSTOM_COLOR: String = "CustomPotionColor"
    const val POTION_CUSTOM_EFFECTS: String = "CustomPotionEffects"
    const val SUSPICIOUS_STEW_EFFECTS: String = "Effects"
    const val SUSPICIOUS_STEW_EFFECT_ID: String = "EffectId"
    const val SUSPICIOUS_STEW_EFFECT_DURATION: String = "EffectDuration"
    const val CHARGED: String = "Charged"
    const val CHARGED_PROJECTILES: String = "ChargedProjectiles"
    const val FIREWORKS: String = "Fireworks"
    const val FIREWORK_EXPLOSION: String = "Explosion"
    const val FIREWORK_EXPLOSIONS: String = "Explosions"
    const val FIREWORK_FLIGHT: String = "Flight"
    const val FIREWORK_TYPE: String = "Type"
    const val FIREWORK_TRAIL: String = "Trail"
    const val FIREWORK_FLICKER: String = "Flicker"
    const val FIREWORK_COLORS: String = "Colors"
    const val FIREWORK_FADE_COLORS: String = "FadeColors"
    const val MAP_ID: String = "map"
    const val MAP_DECORATIONS: String = "Decorations"
    const val MAP_SCALE_DIRECTION: String = "map_scale_direction"
    const val MAP_TO_LOCK: String = "map_to_lock"
    const val LODESTONE_TRACKER_POS: String = "LodestonePos"
    const val LODESTONE_TRACKER_DIMENSION: String = "LodestoneDimension"
    const val LODESTONE_TRACKER_TRACKED: String = "LodestoneTracked"
    const val BANNER_PATTERNS: String = "Patterns"
    const val BANNER_PATTERN: String = "Pattern"
    const val BANNER_COLOR: String = "Color"
    const val BLOCK_CUSTOM_NAME: String = "CustomName"
    const val POT_DECORATIONS: String = "sherds"
    const val SIGN_TEXT_FRONT: String = "front_text"
    const val SIGN_TEXT_BACK: String = "back_text"
    const val WAXED: String = "is_waxed"
    const val BEES: String = "Bees"
    const val BEE_ENTITY_DATA: String = "EntityData"
    const val BEE_TICKS_IN_HIVE: String = "TicksInHive"
    const val BEE_MIN_OCCUPATION_TICKS: String = "MinOccupationTicks"
    const val BEE_FLOWER_POS: String = "FlowerPos"
    const val BEE_HAS_NECTAR: String = "HasNectar"
}