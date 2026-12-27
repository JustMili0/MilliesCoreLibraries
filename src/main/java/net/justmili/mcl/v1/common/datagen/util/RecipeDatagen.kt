package net.justmili.mcl.v1.common.datagen.util

import net.justmili.mcl.v1.common.resources.util.IdUtil
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.data.recipes.*
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import java.util.function.Consumer

/**
 * Shorthand helpers for recipe data generation.
 */
@Suppress("unused")
class RecipeDatagen(private val modId: String, private val consumer: Consumer<FinishedRecipe>) {

    // Helpers
    private fun asId(path: String) = IdUtil.asIdOf(modId, path)

    private fun output(item: ItemLike) = asId(getItemName(item))

    private fun outputFrom(input: Item, output: ItemLike) = asId(getItemName(output) + "_from_" + getItemName(input))

    private fun customOutputFrom(output: ItemLike, customIdPath: String?, vararg inputs: Item): ResourceLocation {
        val itemName = getItemName(output)
        return asId(customIdPath ?: if (inputs.size == 1) itemName else "${itemName}_from_${inputs.joinToString("_and_") { getItemName(it) }}")
    }

    private fun outputFromProcess(input: Item, output: ItemLike, processType: String) = asId(getItemName(output) + "_from_" + getItemName(input) + processType)

    private fun customOutputFromProcess(input: Item, output: ItemLike, suffix: String, customIdPath: String?) = if (customIdPath != null) asId(customIdPath) else outputFromProcess(input, output, suffix)

    // Utils
    fun shapeless(category: RecipeCategory, output: ItemLike, customIdPath: String?, vararg inputs: Item) {
        shapeless(category, output, customIdPath, 1, *inputs)
    }

    fun shapeless(category: RecipeCategory, output: ItemLike, customIdPath: String?, outCount: Int, vararg inputs: Item) {
        shapeless(category, output, customOutputFrom(output, customIdPath, *inputs), outCount, inputs)
    }

    private fun shapeless(category: RecipeCategory, output: ItemLike, id: ResourceLocation, outCount: Int, inputs: Array<out Item>) {
        val builder = ShapelessRecipeBuilder.shapeless(category, output, outCount)
        for (input in inputs) builder.requires(input)
        builder.unlockedBy(hasItem(inputs[0]), has(inputs[0])).save(consumer, id)
    }

    fun shaped2x2(category: RecipeCategory, material: Item, output: ItemLike, outCount: Int) {
        ShapedRecipeBuilder.shaped(category, output, outCount)
            .define('#', material)
            .pattern("##")
            .pattern("##")
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, asId(getItemName(output)))
    }

    fun shaped3x3(category: RecipeCategory, material: ItemLike, output: ItemLike, outCount: Int) {
        ShapedRecipeBuilder.shaped(category, output, outCount)
            .define('#', material)
            .pattern("###")
            .pattern("###")
            .pattern("###")
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, asId(getItemName(output)))
    }

    fun planksFromLogs(log: Item, planks: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
            .requires(log)
            .unlockedBy(hasItem(log), has(log))
            .save(consumer, outputFrom(log, planks))
    }

    fun woodFromLogs(log: Item, wood: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, wood, 3)
            .requires(log)
            .unlockedBy(hasItem(log), has(log))
            .save(consumer, outputFrom(log, wood))
    }

    fun planks(log: Item, planks: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
            .requires(log)
            .unlockedBy(hasItem(log), has(log))
            .save(consumer, asId(getItemName(planks)))
    }

    fun stairs(material: Item, stairs: Item) {
        RecipeProvider.stairBuilder(stairs, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(stairs))
    }

    fun slab(material: Item, slab: Item) {
        RecipeProvider.slabBuilder(RecipeCategory.BUILDING_BLOCKS, slab, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(slab))
    }

    fun fence(material: Item, fence: Item) {
        RecipeProvider.fenceBuilder(fence, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(fence))
    }

    fun fenceGate(material: Item, fenceGate: Item) {
        RecipeProvider.fenceGateBuilder(fenceGate, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(fenceGate))
    }

    fun door(material: Item, door: Item) {
        RecipeProvider.doorBuilder(door, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(door))
    }

    fun trapdoor(material: Item, trapdoor: Item) {
        RecipeProvider.trapdoorBuilder(trapdoor, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(trapdoor))
    }

    fun wall(material: Item, wall: Item) {
        RecipeProvider.wallBuilder(RecipeCategory.BUILDING_BLOCKS, wall, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(wall))
    }

    fun bars(material: Item, bars: Item) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, bars, 16)
            .define('#', material)
            .pattern("###")
            .pattern("###")
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(bars))
    }

    fun pressurePlate(material: Item, pressurePlate: Item) {
        RecipeProvider.pressurePlateBuilder(RecipeCategory.REDSTONE, pressurePlate, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(pressurePlate))
    }

    fun button(material: Item, button: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, button)
            .requires(material)
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(button))
    }

    fun carpet(material: Item, carpet: Item) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, carpet, 3)
            .define('#', material)
            .pattern("##")
            .unlockedBy(hasItem(material), has(material))
            .save(consumer, output(carpet))
    }

    fun dyeItem(item: Item, dye: Item, dyed: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dyed)
            .requires(item).requires(dye)
            .unlockedBy(hasItem(dye), has(dye))
            .save(consumer, asId(getItemName(dyed) + "_from_dying"))
    }

    fun dyeItem(items: TagKey<Item>, dye: Item, dyed: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dyed)
            .requires(items).requires(dye)
            .unlockedBy(hasItem(dye), has(dye))
            .save(consumer, asId(getItemName(dyed) + "_from_dying"))
    }

    @JvmOverloads
    fun smelt(category: RecipeCategory, input: Item, output: ItemLike, customIdPath: String? = null, exp: Float, cookingTime: Int = 200) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), category, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(consumer, customOutputFromProcess(input, output, "_smelting", customIdPath))
    }

    @JvmOverloads
    fun blast(input: Item, output: ItemLike, customIdPath: String? = null, exp: Float, cookingTime: Int = 100) {
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(consumer, customOutputFromProcess(input, output, "_blasting", customIdPath))
    }

    @JvmOverloads
    fun smoke(input: Item, output: ItemLike, customIdPath: String? = null, exp: Float, cookingTime: Int = 100) {
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(input), RecipeCategory.FOOD, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(consumer, customOutputFromProcess(input, output, "_smoking", customIdPath))
    }

    @JvmOverloads
    fun campfire(input: Item, output: ItemLike, customIdPath: String? = null, exp: Float, cookingTime: Int = 600) {
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(input), RecipeCategory.FOOD, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(consumer, customOutputFromProcess(input, output, "_campfire_cooking", customIdPath))
    }

    @JvmOverloads
    fun cut(input: Item, output: ItemLike, customIdPath: String? = null, resultCount: Int = 1) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), RecipeCategory.BUILDING_BLOCKS, output, resultCount)
            .unlockedBy(hasItem(input), has(input))
            .save(consumer, customOutputFromProcess(input, output, "_stonecutting", customIdPath))
    }

    @JvmOverloads
    fun smithing(category: RecipeCategory, base: Item, addition: Item, template: Item, result: Item, customIdPath: String? = null) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(template), Ingredient.of(base), Ingredient.of(addition), category, result)
            .unlocks(hasItem(addition), has(addition))
            .save(consumer, customOutputFromProcess(base, result, "_smithing", customIdPath))
    }

    companion object {

        @JvmStatic
        fun has(itemLike: ItemLike): InventoryChangeTrigger.TriggerInstance = InventoryChangeTrigger.TriggerInstance.hasItems(itemLike)

        @JvmStatic
        fun hasItem(itemLike: ItemLike): String = "has_" + getItemName(itemLike)

        private fun getItemName(itemLike: ItemLike): String = RecipeProvider.getItemName(itemLike)
    }
}