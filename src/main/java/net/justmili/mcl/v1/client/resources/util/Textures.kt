package net.justmili.mcl.v1.client.resources.util

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.justmili.mcl.v1.common.resources.util.IdUtil.asIdOf
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

@Environment(EnvType.CLIENT)
object Textures {
    const val TOP_SUFFIX: String = "_top"
    const val DOWN_SUFFIX: String = "_bottom"
    const val FRONT_SUFFIX: String = "_front"
    const val LEFT_SUFFIX: String = "_left"
    const val RIGHT_SUFFIX: String = "_right"
    const val SIDE_SUFFIX: String = "_side"
    const val SIDE1_SUFFIX: String = "_side1"
    const val SIDE2_SUFFIX: String = "_side2"
    const val SIDE3_SUFFIX: String = "_side3"
    const val SNOW_SUFFIX: String = "_snow"
    const val LIT_SUFFIX: String = "_on"
    const val MOIST_SUFFIX: String = "_moist"
    const val FRONT_RIGHT_SUFFIX: String = "_front_right"
    const val FRONT_LEFT_SUFFIX: String = "_front_left"
    const val BACK_RIGHT_SUFFIX: String = "_back_right"
    const val BACK_LEFT_SUFFIX: String = "_back_left"
    const val FRONT_ON_SUFFIX: String = "_front_on"
    const val PARTIAL_TILT_SUFFIX: String = "_partial_tilt"
    const val FULL_TILT_SUFFIX: String = "_full_tilt"
    const val STAGE0_SUFFIX: String = "_stage0"
    const val STAGE1_SUFFIX: String = "_stage1"
    const val STAGE2_SUFFIX: String = "_stage2"
    const val TOP_STAGE_AFFIX: String = "_top_stage_"
    const val DOWN_STAGE_AFFIX: String = "_bottom_stage_"

    /**
     * Gets the texture mapping of a block
     */
    @JvmStatic fun get(block: Block): ResourceLocation = TextureMapping.getBlockTexture(block)

    /**
     * Gets the texture mapping of a block, with a suffix
     */
    @JvmStatic fun get(block: Block, textureSuffix: String): ResourceLocation = TextureMapping.getBlockTexture(block, textureSuffix)

    /**
     * Gets the texture mapping of an item
     */
    @JvmStatic fun get(item: Item): ResourceLocation = TextureMapping.getItemTexture(item)

    /**
     * Gets the texture mapping of an item, with a suffix
     */
    @JvmStatic fun get(item: Item, textureSuffix: String): ResourceLocation = TextureMapping.getItemTexture(item, textureSuffix)

    @JvmStatic fun getTop(block: Block): ResourceLocation = get(block, TOP_SUFFIX)
    @JvmStatic fun getDown(block: Block): ResourceLocation = get(block, DOWN_SUFFIX)
    @JvmStatic fun getFront(block: Block): ResourceLocation = get(block, FRONT_SUFFIX)
    @JvmStatic fun getLeft(block: Block): ResourceLocation = get(block, LEFT_SUFFIX)
    @JvmStatic fun getRight(block: Block): ResourceLocation = get(block, RIGHT_SUFFIX)
    @JvmStatic fun getSide(block: Block): ResourceLocation = get(block, SIDE_SUFFIX)
    @JvmStatic fun getSnowy(block: Block): ResourceLocation = get(block, SNOW_SUFFIX)
    @JvmStatic fun getLit(block: Block): ResourceLocation = get(block, LIT_SUFFIX)
    @JvmStatic fun getMoist(block: Block): ResourceLocation = get(block, MOIST_SUFFIX)
    @JvmStatic fun getFrontRight(block: Block): ResourceLocation = get(block, FRONT_RIGHT_SUFFIX)
    @JvmStatic fun getFrontLeft(block: Block): ResourceLocation = get(block, FRONT_LEFT_SUFFIX)
    @JvmStatic fun getBackRight(block: Block): ResourceLocation = get(block, BACK_RIGHT_SUFFIX)
    @JvmStatic fun getBackLeft(block: Block): ResourceLocation = get(block, BACK_LEFT_SUFFIX)
    @JvmStatic fun getFrontLit(block: Block): ResourceLocation = get(block, FRONT_ON_SUFFIX)

    @JvmStatic fun getBlockPath(namespace: String, path: String): ResourceLocation = asIdOf(namespace, "block/$path")
    @JvmStatic fun getItemPath(namespace: String, path: String): ResourceLocation = asIdOf(namespace, "item/$path")
}