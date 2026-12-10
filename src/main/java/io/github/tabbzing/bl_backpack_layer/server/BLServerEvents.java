package io.github.tabbzing.bl_backpack_layer.server;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.oxcodsnet.beltborne_lanterns.common.BeltState;
import net.oxcodsnet.beltborne_lanterns.neoforge.BeltNetworking;

/** Server-side event handlers (also active on the integrated server in singleplayer/LAN). */
public final class BLServerEvents {
    private BLServerEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(BLServerEvents::onStartTracking);
        NeoForge.EVENT_BUS.addListener(BLServerEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(BLServerEvents::onLogout);
        NeoForge.EVENT_BUS.addListener(BLServerEvents::onServerStopped);
    }

    /**
     * Fix for Beltborne Lanterns ≤ 1.2.7: it only sends a player's lantern state to players nearby at the moment
     * of toggling/joining. Whoever comes into view later never learns about it. Re-send it whenever a player
     * starts seeing another player (coming into range, joining, respawn, dimension change).
     * Beltborne's channel is required on every client, so this is always safe to send.
     */
    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer target) {
            BeltNetworking.sendTo(viewer, target.getUUID(), BeltState.getLamp(target));
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerPlacements.sendAllTo(player);
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerPlacements.onLogout(player);
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        ServerPlacements.clear();
    }
}
