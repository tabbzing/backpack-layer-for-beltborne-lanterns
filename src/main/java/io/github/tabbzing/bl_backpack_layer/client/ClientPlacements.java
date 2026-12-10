package io.github.tabbzing.bl_backpack_layer.client;

import io.github.tabbzing.bl_backpack_layer.config.BackpackLayerConfig;
import io.github.tabbzing.bl_backpack_layer.net.Placement;
import io.github.tabbzing.bl_backpack_layer.net.PlacementSyncPayload;
import io.github.tabbzing.bl_backpack_layer.net.PlacementUpdatePayload;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Lantern placements on this client: our own from the config, other players' from the server.
 * Without the addon on the server (or for players without the addon) the viewer's own config is used.
 */
public final class ClientPlacements {
    private static final Map<UUID, Placement> REMOTE = new ConcurrentHashMap<>();

    private ClientPlacements() {}

    /** Placement to use when rendering {@code entity}'s lantern. */
    public static Placement forEntity(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && entity != mc.player) {
            Placement remote = REMOTE.get(entity.getUUID());
            if (remote != null) {
                return remote;
            }
        }
        return fromConfig();
    }

    public static Placement fromConfig() {
        return new Placement(
                BackpackLayerConfig.ENABLED.get(),
                BackpackLayerConfig.SIDE.get() == BackpackLayerConfig.Side.LEFT,
                BackpackLayerConfig.SIDE_DISTANCE.get().floatValue(),
                BackpackLayerConfig.HEIGHT.get().floatValue(),
                BackpackLayerConfig.BACK_DISTANCE.get().floatValue());
    }

    /** Called from the network handler in BLNetwork (on the render thread). */
    public static void onSync(PlacementSyncPayload payload) {
        payload.placement().ifPresentOrElse(
                p -> REMOTE.put(payload.player(), p.sanitized()),
                () -> REMOTE.remove(payload.player()));
    }

    static void clear() {
        REMOTE.clear();
    }

    /** Send our placement if the server has this addon; otherwise do nothing. */
    static void sendOwnPlacement() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && connection.hasChannel(PlacementUpdatePayload.TYPE)) {
            PacketDistributor.sendToServer(new PlacementUpdatePayload(fromConfig()));
        }
    }

    /** Config events can arrive off the render thread. */
    static void sendOwnPlacementLater() {
        Minecraft.getInstance().execute(ClientPlacements::sendOwnPlacement);
    }
}
