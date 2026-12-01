package net.justmili.mcl.v1.api.event.server;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class TickEvents {

    public static final Event<ServerPre> SERVER_PRE = EventFactory.createArrayBacked(ServerPre.class, callbacks -> server -> {
        for (var event : callbacks) {
            event.onStartTick(server);
        }
    });

    public static final Event<ServerPost> SERVER_POST = EventFactory.createArrayBacked(ServerPost.class, callbacks -> server -> {
        for (var event : callbacks) {
            event.onEndTick(server);
        }
    });

    public static final Event<LevelPre> LEVEL_PRE = EventFactory.createArrayBacked(LevelPre.class, callbacks -> level -> {
        for (var event : callbacks) {
            event.onStartTick(level);
        }
    });

    public static final Event<LevelPost> LEVEL_POST = EventFactory.createArrayBacked(LevelPost.class, callbacks -> level -> {
        for (var event : callbacks) {
            event.onEndTick(level);
        }
    });

    public static final Event<PlayerPre> PLAYER_PRE = EventFactory.createArrayBacked(PlayerPre.class, callbacks -> player -> {
        for (var event : callbacks) {
            event.onStartTick(player);
        }
    });

    public static final Event<PlayerPost> PLAYER_POST = EventFactory.createArrayBacked(PlayerPost.class, callbacks -> player -> {
        for (var event : callbacks) {
            event.onEndTick(player);
        }
    });

    public static final Event<EntityPre> LIVING_ENTITY_PRE = EventFactory.createArrayBacked(EntityPre.class, callbacks -> entity -> {
        for (var event : callbacks) {
            event.onStartTick(entity);
        }
    });

    public static final Event<EntityPost> LIVING_ENTITY_POST = EventFactory.createArrayBacked(EntityPost.class, callbacks -> entity -> {
        for (var event : callbacks) {
            event.onEndTick(entity);
        }
    });

    public static final Event<EntityPre> ENTITY_PRE = EventFactory.createArrayBacked(EntityPre.class, callbacks -> entity -> {
        for (var event : callbacks) {
            event.onStartTick(entity);
        }
    });

    public static final Event<EntityPost> ENTITY_POST = EventFactory.createArrayBacked(EntityPost.class, callbacks -> entity -> {
        for (var event : callbacks) {
            event.onEndTick(entity);
        }
    });

    @FunctionalInterface
    public interface ServerPre {
        void onStartTick(MinecraftServer server);
    }

    @FunctionalInterface
    public interface ServerPost {
        void onEndTick(MinecraftServer server);
    }

    @FunctionalInterface
    public interface LevelPre {
        void onStartTick(ServerLevel level);
    }

    @FunctionalInterface
    public interface LevelPost {
        void onEndTick(ServerLevel level);
    }

    @FunctionalInterface
    public interface PlayerPre {
        void onStartTick(ServerPlayer player);
    }

    @FunctionalInterface
    public interface PlayerPost {
        void onEndTick(ServerPlayer player);
    }

    @FunctionalInterface
    public interface LivingEntityPre {
        void onStartTick(LivingEntity entity);
    }

    @FunctionalInterface
    public interface LivingEntityPost {
        void onEndTick(LivingEntity entity);
    }

    @FunctionalInterface
    public interface EntityPre {
        void onStartTick(Entity entity);
    }

    @FunctionalInterface
    public interface EntityPost {
        void onEndTick(Entity entity);
    }
}
