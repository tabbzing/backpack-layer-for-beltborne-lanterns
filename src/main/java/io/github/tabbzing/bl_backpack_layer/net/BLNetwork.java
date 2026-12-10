package io.github.tabbzing.bl_backpack_layer.net;

import io.github.tabbzing.bl_backpack_layer.server.ServerPlacements;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Optional channels: a client with this addon can join a server without it and vice versa.
 * Never send a payload to a connection that did not negotiate the channel – use {@link #sendTo}.
 */
public final class BLNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private BLNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION).optional();

        registrar.playToServer(PlacementUpdatePayload.TYPE, PlacementUpdatePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer player) {
                        ServerPlacements.onUpdate(player, payload.placement());
                    }
                }));

        // The lambda keeps client classes from being loaded on a dedicated server.
        registrar.playToClient(PlacementSyncPayload.TYPE, PlacementSyncPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() ->
                        io.github.tabbzing.bl_backpack_layer.client.ClientPlacements.onSync(payload)));
    }

    public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return player.connection != null && player.connection.hasChannel(type);
    }

    public static void sendTo(ServerPlayer player, CustomPacketPayload payload) {
        if (canSend(player, payload.type())) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
