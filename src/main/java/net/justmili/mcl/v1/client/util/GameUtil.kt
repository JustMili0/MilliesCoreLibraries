package net.justmili.mcl.v1.client.util

import com.mojang.blaze3d.platform.Window
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.Gui
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.block.BlockRenderDispatcher
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.client.resources.model.ModelManager
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

/*? if >= 1.21 {*//*import net.minecraft.client.DeltaTracker*//*?}*/

@Suppress("unused")
@Environment(EnvType.CLIENT)
object GameUtil {
    @JvmField val CLIENT: Minecraft = Minecraft.getInstance()
    @JvmField val GAME_RENDERER: GameRenderer = CLIENT.gameRenderer

    @JvmStatic
    val window: Window get() = CLIENT.window

    @JvmStatic
    val width: Int get() = window.guiScaledWidth

    @JvmStatic
    val height: Int get() = window.guiScaledHeight

    @JvmStatic
    val gui: Gui get() = CLIENT.gui

    @JvmStatic
    fun shouldHideGui() = CLIENT.options.hideGui

    @JvmStatic
    val isDebugScreenOn get() = CLIENT./*? if < 1.20.2 {*/options.renderDebug/*?} else {*//*gui.debugOverlay.showDebugScreen()*//*?}*/

    @JvmStatic
    val partialTicks: /*? if < 1.21 {*/Float/*?} else {*//*DeltaTracker*//*?}*/ get() = CLIENT./*? if < 1.21 {*/frameTime/*?} else {*//*timer*//*?}*/

    @JvmStatic
    val font: Font get() = CLIENT.font

    @JvmStatic
    val mainCam: Camera get() = GAME_RENDERER.mainCamera

    @JvmStatic
    val blockRenderer: BlockRenderDispatcher get() = CLIENT.blockRenderer

    @JvmStatic
    fun getBlockModel(state: BlockState): BakedModel = blockRenderer.getBlockModel(state)

    @JvmStatic
    val itemRenderer: ItemRenderer get() = CLIENT.itemRenderer

    @JvmStatic
    fun getItemModel(stack: ItemStack, level: Level, entity: LivingEntity, seed: Int): BakedModel = itemRenderer.getModel(stack, level, entity, seed)

    @JvmStatic
    fun getItemModel(stack: ItemStack): BakedModel = itemRenderer.getModel(stack, null, null, 0)

    @JvmStatic
    val modelManager: ModelManager get() = CLIENT.modelManager

    @JvmStatic
    val player: LocalPlayer? get() = CLIENT.player

    @JvmStatic
    val level: ClientLevel? get() = CLIENT.level

    @JvmStatic
    val dimension: ResourceKey<Level> get() = player?.level()?.dimension() ?: Level.OVERWORLD

    @JvmStatic
    fun isPackLoaded(pack: String) = CLIENT.resourcePackRepository.isAvailable(pack)

    @JvmStatic
    fun isPackLoaded(vararg packs: String): Boolean {
        for (pack in packs) {
            if (GameUtil.isPackLoaded(pack)) return true
        }
        return false
    }

    // Add resource pack and tell if it was loaded or not
    @JvmStatic
    fun addPackAndTell(pack: String) = CLIENT.resourcePackRepository.addPack(pack)

    @JvmStatic
    fun removePack(pack: String) {
        CLIENT.resourcePackRepository.removePack(pack)
        reloadPacks()
    }

    @JvmStatic
    fun reloadPacks() {
        CLIENT.reloadResourcePacks()
    }

    @JvmStatic
    val gameMode get() = CLIENT.gameMode

    @JvmStatic
    fun isSurvival(): Boolean = gameMode?.canHurtPlayer() == true && CLIENT.getCameraEntity() is Player

    @JvmStatic
    fun isCreative(): Boolean = player?.isCreative == true

    @JvmStatic
    fun isSpectator(): Boolean = player?.isSpectator == true

    @JvmStatic
    fun nonSurvivalOrHideGui() = !isSurvival() || shouldHideGui()

    @JvmStatic
    fun playSound(sound: SoundEvent, volume: Float, pitch: Float) {
        player?.playSound(sound, volume, pitch)
    }
}