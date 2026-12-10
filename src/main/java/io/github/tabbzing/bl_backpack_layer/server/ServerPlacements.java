package io.github.tabbzing.bl_backpack_layer.server;

import io.github.tabbzing.bl_backpack_layer.BLBackpackLayer;
import io.github.tabbzing.bl_backpack_layer.net.BLNetwork;
import io.github.tabbzing.bl_backpack_layer.net.Placement;
import io.github.tabbzing.bl_backpack_layer.net.PlacementSyncPayload;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Server-side registry of every online player's lantern placement. Not persisted: clients resend on login. */
public final class ServerPlacements {
    private static final Map<UUID, Placement> PLACEMENTS = new ConcurrentHashMap<>();

    private ServerPlacements() {}

    public static void onUpdate(ServerPlayer player, Placement placement) {
        Placement clean = placement.sanitized();
        Placement previous = PLACEMENTS.put(player.getUUID(), clean);
        if (clean.equals(previous)) {
            return; // nothing changed – don't spam everyone
        }
        BLBackpackLayer.LOGGER.info("Lantern placement of {}: {}", player.getScoreboardName(), clean);
        broadcast(player.getServer(), new PlacementSyncPayload(player.getUUID(), Optional.of(clean)));
    }

    /** Tell a newly joined player where everyone else hangs their lantern. */
    public static void sendAllTo(ServerPlayer joining) {
        PLACEMENTS.forEach((uuid, placement) -> {
            if (!uuid.equals(joining.getUUID())) {
                BLNetwork.sendTo(joining, new PlacementSyncPayload(uuid, Optional.of(placement)));
            }
        });
    }

    public static void onLogout(ServerPlayer player) {
        if (PLACEMENTS.remove(player.getUUID()) != null) {
            broadcast(player.getServer(), new PlacementSyncPayload(player.getUUID(), Optional.empty()));
        }
    }

    public static void clear() {
        PLACEMENTS.clear();
    }

    private static void broadcast(MinecraftServer server, PlacementSyncPayload payload) {
        if (server == null) return;
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            BLNetwork.sendTo(other, payload);
        }
    }
}
