package net.justmili.mcl.v1.lib.util.common.datagen

import net.justmili.mcl.v1.lib.util.common.IdUtil.parse
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.data.recipes.*
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import java.util.function.Consumer

@Suppress("unused")
class RecipeDatagen(private val modId: String, private val writer: Consumer<FinishedRecipe>) {

    private fun output(item: Item): ResourceLocation {
        return parse(modId, getItemName(item))
    }

    private fun outputFrom(input: Item, output: Item): ResourceLocation {
        return parse(modId, getItemName(output) + "_from_" + getItemName(input))
    }

    private fun outputFromProcess(input: Item, output: Item, processType: String): ResourceLocation {
        return parse(modId, getItemName(output) + "_from_" + getItemName(input) + processType)
    }

    fun shapeless(category: RecipeCategory, output: Item, customIdPath: String, outCount: Int, vararg inputs: Item) {
        shapeless(category, output, parse(modId, customIdPath), outCount, inputs)
    }

    fun shapeless(category: RecipeCategory, output: Item, customIdPath: String, vararg inputs: Item) {
        shapeless(category, output, parse(modId, customIdPath), 1, inputs)
    }

    fun shapeless(category: RecipeCategory, output: Item, outCount: Int, vararg inputs: Item) {
        val inputNames = inputs.joinToString("_and_") { getItemName(it) }
        shapeless(category, output, parse(modId, getItemName(output) + "_from_" + inputNames), outCount, inputs)
    }

    fun shapeless(category: RecipeCategory, output: Item, vararg inputs: Item) {
        shapeless(category, output, 1, *inputs)
    }

    private fun shapeless(category: RecipeCategory, output: Item, id: ResourceLocation, outCount: Int, inputs: Array<out Item>) {
        val builder = ShapelessRecipeBuilder.shapeless(category, output, outCount)
        for (input in inputs) builder.requires(input)
        builder.unlockedBy(hasItem(inputs[0]), has(inputs[0])).save(writer, id)
    }

    fun shaped2x2(category: RecipeCategory, material: Item, output: Item, outCount: Int) {
        ShapedRecipeBuilder.shaped(category, output, outCount)
            .define('#', material)
            .pattern("##")
            .pattern("##")
            .unlockedBy(hasItem(material), has(material))
            .save(writer, parse(modId, getItemName(output)))
    }

    fun shaped3x3(category: RecipeCategory, material: Item, output: Item, outCount: Int) {
        ShapedRecipeBuilder.shaped(category, output, outCount)
            .define('#', material)
            .pattern("###")
            .pattern("###")
            .pattern("###")
            .unlockedBy(hasItem(material), has(material))
            .save(writer, parse(modId, getItemName(output)))
    }

    fun planks(log: Item, planks: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
            .requires(log)
            .unlockedBy(hasItem(log), has(log))
            .save(writer, parse(modId, getItemName(planks)))
    }

    fun planksFromLogs(log: Item, planks: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
            .requires(log)
            .unlockedBy(hasItem(log), has(log))
            .save(writer, outputFrom(log, planks))
    }

    fun planksFromWood(wood: Item, planks: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
            .requires(wood)
            .unlockedBy(hasItem(wood), has(wood))
            .save(writer, outputFrom(wood, planks))
    }

    fun stairs(material: Item, stairs: Item) {
        RecipeProvider.stairBuilder(stairs, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(stairs))
    }

    fun slab(material: Item, slab: Item) {
        RecipeProvider.slabBuilder(RecipeCategory.BUILDING_BLOCKS, slab, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(slab))
    }

    fun fence(material: Item, fence: Item) {
        RecipeProvider.fenceBuilder(fence, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(fence))
    }

    fun fenceGate(material: Item, fenceGate: Item) {
        RecipeProvider.fenceGateBuilder(fenceGate, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(fenceGate))
    }

    fun door(material: Item, door: Item) {
        RecipeProvider.doorBuilder(door, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(door))
    }

    fun trapdoor(material: Item, trapdoor: Item) {
        RecipeProvider.trapdoorBuilder(trapdoor, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(trapdoor))
    }

    fun wall(material: Item, wall: Item) {
        RecipeProvider.wallBuilder(RecipeCategory.BUILDING_BLOCKS, wall, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(wall))
    }

    fun bars(material: Item, bars: Item) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, bars, 16)
            .define('#', material)
            .pattern("###")
            .pattern("###")
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(bars))
    }

    fun pressurePlate(material: Item, pressurePlate: Item) {
        RecipeProvider.pressurePlateBuilder(RecipeCategory.REDSTONE, pressurePlate, Ingredient.of(material))
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(pressurePlate))
    }

    fun button(material: Item, button: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, button)
            .requires(material)
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(button))
    }

    fun carpet(material: Item, carpet: Item) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, carpet, 3)
            .define('#', material)
            .pattern("##")
            .unlockedBy(hasItem(material), has(material))
            .save(writer, output(carpet))
    }

    fun dyeItem(item: Item, dye: Item, dyed: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dyed)
            .requires(item).requires(dye)
            .unlockedBy(hasItem(dye), has(dye))
            .save(writer, parse(modId, getItemName(dyed) + "_from_dying"))
    }

    fun dyeItem(items: TagKey<Item>, dye: Item, dyed: Item) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dyed)
            .requires(items).requires(dye)
            .unlockedBy(hasItem(dye), has(dye))
            .save(writer, parse(modId, getItemName(dyed) + "_from_dying"))
    }

    @JvmOverloads
    fun smelt(input: Item, output: Item, exp: Float, cookingTime: Int = 200) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(writer, outputFromProcess(input, output, "_smelting"))
    }

    @JvmOverloads
    fun blast(input: Item, output: Item, exp: Float, cookingTime: Int = 100) {
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(writer, outputFromProcess(input, output, "_blasting"))
    }

    @JvmOverloads
    fun smoke(input: Item, output: Item, exp: Float, cookingTime: Int = 100) {
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(input), RecipeCategory.MISC, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(writer, outputFromProcess(input, output, "_smoking"))
    }

    @JvmOverloads
    fun campfire(input: Item, output: Item, exp: Float, cookingTime: Int = 600) {
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(input), RecipeCategory.FOOD, output, exp, cookingTime)
            .unlockedBy(hasItem(input), has(input))
            .save(writer, outputFromProcess(input, output, "_campfire_cooking"))
    }

    @JvmOverloads
    fun cut(input: Item, output: Item, resultCount: Int = 1) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), RecipeCategory.BUILDING_BLOCKS, output, resultCount)
            .unlockedBy(hasItem(input), has(input))
            .save(writer, outputFromProcess(input, output, "_stonecutting"))
    }

    fun smithing(base: Item, addition: Item, template: Item, category: RecipeCategory, result: Item) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(template), Ingredient.of(base), Ingredient.of(addition), category, result)
            .unlocks(hasItem(addition), has(addition))
            .save(writer, outputFromProcess(base, result, "_smithing"))
    }

    companion object {
        @JvmStatic
        fun has(itemLike: ItemLike): InventoryChangeTrigger.TriggerInstance = InventoryChangeTrigger.TriggerInstance.hasItems(itemLike)

        @JvmStatic
        fun hasItem(item: Item): String = "has_" + getItemName(item)

        private fun getItemName(item: Item): String = RecipeProvider.getItemName(item)
    }
}