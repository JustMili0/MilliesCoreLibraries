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
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Environment(EnvType.CLIENT)
public class GameUtil {
    private static final Minecraft client = Minecraft.getInstance();

    public static Minecraft getClient() {
        return client;
    }

    public static LocalPlayer getPlayer() {
        return client.player;
    }

    public static boolean isSurvival() {
        if (client.gameMode == null) return false;
        return client.gameMode.canHurtPlayer() && client.getCameraEntity() instanceof Player;
    }

    public static boolean isCreative() {
        return getPlayer() != null && getPlayer().isCreative();
    }

    public static boolean isSpectator() {
        return getPlayer() != null && getPlayer().isSpectator();
    }

    public static boolean isntSurvivalOrHideGui() {
        return !isSurvival() || shouldHideGui();
    }

    public static ClientLevel getLevel() {
        return client.level;
    }

    public static ResourceKey<Level> getDimension() {
        if (getPlayer() == null) return Level.OVERWORLD;
        return getPlayer().level().dimension();
    }

    public static Window getWindow() {
        return client.getWindow();
    }

    public static int getWidth() {
        return getWindow().getGuiScaledWidth();
    }

    public static int getHeight() {
        return getWindow().getGuiScaledHeight();
    }

    public static Gui getGui() {
        return client.gui;
    }

    public static boolean shouldHideGui() {
        return client.options.hideGui;
    }

    public static boolean isDebugScreenOn() {
        return client.options.renderDebug;
    }

    public static Font getFont() {
        return client.font;
    }

    public static void playSound(SoundEvent sound, float volume, float pitch) {
        if (getPlayer() == null) return;
        getPlayer().playSound(sound, volume, pitch);
    }

    public static boolean isPackLoaded(String pack) {
        return client.getResourcePackRepository().isAvailable(pack);
    }

    public static boolean isPackLoaded(String... packs) {
        for (var pack : packs) {
            if (isPackLoaded(pack)) return true;
        }
        return false;
    }

    public static boolean addPackAndTell(String pack) {
        // Add resource pack and tell if it was loaded or not
        return client.getResourcePackRepository().addPack(pack);
    }

    public static void removePack(String pack) {
        client.getResourcePackRepository().removePack(pack);
        reloadPacks();
    }

    public static void reloadPacks() {
        client.reloadResourcePacks();
    }

    public static GameRenderer getGameRenderer() {
        return client.gameRenderer;
    }

    public static Camera getMainCam() {
        return getGameRenderer().getMainCamera();
    }

    public static ItemRenderer getItemRenderer() {
        return client.getItemRenderer();
    }

    public static BlockRenderDispatcher getBlockRenderer() {
        return client.getBlockRenderer();
    }

    public static BakedModel getItemModel(ItemStack stack, Level level, LivingEntity entity, int seed) {
        return getItemRenderer().getModel(stack, level, entity, seed);
    }

    public static BakedModel getItemModel(ItemStack stack) {
        return getItemRenderer().getModel(stack, null, null, 0);
    }
}