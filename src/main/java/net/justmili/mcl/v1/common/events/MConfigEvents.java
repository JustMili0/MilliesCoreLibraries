package net.justmili.mcl.v1.common.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.justmili.mcl.v1.common.configlib.MConfigLoader;
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Events related to Millie's Core Libraries' config library.
 */
public class MConfigEvents {

    public static final Event<Read> READ_POST = EventFactory.createArrayBacked(Read.class, callbacks -> (loader, success) -> {
        for (var event : callbacks) {
            event.onRead(loader, success);
        }
    });

    public static final Event<Write> WRITE_POST = EventFactory.createArrayBacked(Write.class, callbacks -> (loader, success) -> {
        for (var event : callbacks) {
            event.onWrite(loader, success);
        }
    });

    public static final Event<Load> LOAD_POST = EventFactory.createArrayBacked(Load.class, callbacks -> loader -> {
        for (var event : callbacks) {
            event.onLoad(loader);
        }
    });

    public static final Event<Reload> RELOAD_POST = EventFactory.createArrayBacked(Reload.class, callbacks -> (server, success) -> {
        for (var event : callbacks) {
            event.onReload(server, success);
        }
    });

    public static final Event<ReloadAll> RELOAD_ALL_POST = EventFactory.createArrayBacked(ReloadAll.class, callbacks -> (server, loaders, successCount) -> {
        for (var event : callbacks) {
            event.onReload(server, loaders, successCount);
        }
    });

    public static final Event<Sync> SEND_SYNC_PACKET = EventFactory.createArrayBacked(Sync.class, callbacks -> (synchronizer, player) -> {
        for (var event : callbacks) {
            event.onSync(synchronizer, player);
        }
    });

    public static final Event<SyncAll> SEND_SYNC_PACKET_TO_ALL = EventFactory.createArrayBacked(SyncAll.class, callbacks -> (synchronizer, server) -> {
        for (var event : callbacks) {
            event.onSync(synchronizer, server);
        }
    });

    public static final Event<SyncReceived> RECEIVE_SYNC_PACKET = EventFactory.createArrayBacked(SyncReceived.class, callbacks -> synchronizer -> {
        for (var event : callbacks) {
            event.onReceived(synchronizer);
        }
    });

    @FunctionalInterface
    public interface Read {
        void onRead(MConfigLoader loader, boolean success);
    }

    @FunctionalInterface
    public interface Write {
        void onWrite(MConfigLoader loader, boolean success);
    }

    @FunctionalInterface
    public interface Load {
        void onLoad(MConfigLoader loader);
    }

    @FunctionalInterface
    public interface Reload {
        void onReload(MinecraftServer server, boolean success);
    }

    @FunctionalInterface
    public interface ReloadAll {
        void onReload(MinecraftServer server, List<MConfigLoader> loaders, int successCount);
    }

    @FunctionalInterface
    public interface Sync {
        void onSync(MConfigSync synchronizer, ServerPlayer player);
    }

    @FunctionalInterface
    public interface SyncAll {
        void onSync(MConfigSync synchronizer, MinecraftServer server);
    }

    @FunctionalInterface
    public interface SyncReceived {
        void onReceived(MConfigSync synchronizer);
    }
}