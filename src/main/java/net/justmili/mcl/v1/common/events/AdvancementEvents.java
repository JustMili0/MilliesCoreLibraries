package net.justmili.mcl.v1.common.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.advancements.*;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;

import /*? if < 1.21.1 {*/java.util.Map/*?} else {*//*java.util.Set*//*?}*/;

public class AdvancementEvents {

    public static final Event<Reload> RELOAD = EventFactory.createArrayBacked(Reload.class, callbacks -> (player, advancementManager) -> {
        for (var event : callbacks) {
            event.onReload(player, advancementManager);
        }
    });

    public static final Event<StartProgress> START_PROGRESS = EventFactory.createArrayBacked(StartProgress.class, callbacks -> (player, advancement, progress) -> {
        for (var event : callbacks) {
            event.onStartProgress(player, advancement, progress);
        }
    });

    public static final Event<UpdateProgress> UPDATE_PROGRESS = EventFactory.createArrayBacked(UpdateProgress.class, callbacks -> (progress, criteria, requirements) -> {
        for (var event : callbacks) {
            event.onUpdateProgress(progress, criteria, requirements);
        }
    });

    public static final Event<Award> AWARD = EventFactory.createArrayBacked(Award.class, callbacks -> (player, advancement) -> {
        for (var event : callbacks) {
            event.onAward(player, advancement);
        }
    });

    public static final Event<Revoke> REVOKE = EventFactory.createArrayBacked(Revoke.class, callbacks -> (player, advancement) -> {
        for (var event : callbacks) {
            event.onRevoke(player, advancement);
        }
    });

    @FunctionalInterface
    public interface Reload {
        void onReload(ServerPlayer player, ServerAdvancementManager advancementManager);
    }

    @FunctionalInterface
    public interface StartProgress {
        void onStartProgress(ServerPlayer player, /*? if >= 1.21.1 {*//*AdvancementHolder*//*?} else {*/Advancement/*?}*/ advancement, AdvancementProgress progress);
    }

    @FunctionalInterface
    public interface UpdateProgress {
        void onUpdateProgress(AdvancementProgress progress, /*? if >= 1.21.1 {*//*Set<String>*//*?} else {*/Map<String, Criterion>/*?}*/ criteria, /*? if >= 1.21.1 {*//*AdvancementRequirements*//*?} else {*/String[][]/*?}*/ requirements);
    }

    @FunctionalInterface
    public interface Award {
        void onAward(ServerPlayer player, /*? if >= 1.21.1 {*//*AdvancementHolder*//*?} else {*/Advancement/*?}*/ advancement);
    }

    @FunctionalInterface
    public interface Revoke {
        void onRevoke(ServerPlayer player, /*? if >= 1.21.1 {*//*AdvancementHolder*//*?} else {*/Advancement/*?}*/ advancement);
    }
}