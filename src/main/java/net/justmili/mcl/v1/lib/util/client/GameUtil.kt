package net.justmili.mcl.v1.lib.util.client;

import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings("unused")
@Environment(EnvType.CLIENT)
public class GameUtil {
    public static final Minecraft CLIENT = Minecraft.getInstance();
    public static final GameRenderer GAME_RENDERER = CLIENT.gameRenderer;

    public static Window getWindow() {
        return CLIENT.getWindow();
    }

    public static int getWidth() {
        return getWindow().getGuiScaledWidth();
    }

    public static int getHeight() {
        return getWindow().getGuiScaledHeight();
    }

    public static Gui getGui() {
        return CLIENT.gui;
    }

    public static boolean shouldHideGui() {
        return CLIENT.options.hideGui;
    }

    public static boolean isDebugScreenOn() {
        return CLIENT.options.renderDebug;
    }

    public static Font getFont() {
        return CLIENT.font;
    }

    public static Camera getMainCam() {
        return GAME_RENDERER.getMainCamera();
    }

    public static BlockRenderDispatcher getBlockRenderer() {
        return CLIENT.getBlockRenderer();
    }

    public static BakedModel getBlockModel(BlockState state) {
        return getBlockRenderer().getBlockModel(state);
    }

    public static ItemRenderer getItemRenderer() {
        return CLIENT.getItemRenderer();
    }

    public static BakedModel getItemModel(ItemStack stack, Level level, LivingEntity entity, int seed) {
        return getItemRenderer().getModel(stack, level, entity, seed);
    }

    public static BakedModel getItemModel(ItemStack stack) {
        return getItemRenderer().getModel(stack, null, null, 0);
    }

    public static ModelManager getModelManager() {
        return CLIENT.getModelManager();
    }

    public static LocalPlayer getPlayer() {
        return CLIENT.player;
    }

    public static ClientLevel getLevel() {
        return CLIENT.level;
    }

    public static ResourceKey<Level> getDimension() {
        if (getPlayer() == null) return Level.OVERWORLD;
        return getPlayer().level().dimension();
    }

    public static boolean isPackLoaded(String pack) {
        return CLIENT.getResourcePackRepository().isAvailable(pack);
    }

    public static boolean isPackLoaded(String... packs) {
        for (var pack : packs) {
            if (isPackLoaded(pack)) return true;
        }
        return false;
    }

    public static boolean addPackAndTell(String pack) {
        // Add resource pack and tell if it was loaded or not
        return CLIENT.getResourcePackRepository().addPack(pack);
    }

    public static void removePack(String pack) {
        CLIENT.getResourcePackRepository().removePack(pack);
        reloadPacks();
    }

    public static void reloadPacks() {
        CLIENT.reloadResourcePacks();
    }

    public static boolean isntSurvivalOrHideGui() {
        return !isSurvival() || shouldHideGui();
    }

    public static boolean isSurvival() {
        if (CLIENT.gameMode == null) return false;
        return CLIENT.gameMode.canHurtPlayer() && CLIENT.getCameraEntity() instanceof Player;
    }

    public static boolean isCreative() {
        return getPlayer() != null && getPlayer().isCreative();
    }

    public static boolean isSpectator() {
        return getPlayer() != null && getPlayer().isSpectator();
    }

    public static void playSound(SoundEvent sound, float volume, float pitch) {
        if (getPlayer() == null) return;
        getPlayer().playSound(sound, volume, pitch);
    }
}