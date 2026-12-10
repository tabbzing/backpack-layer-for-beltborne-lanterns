package io.github.tabbzing.bl_backpack_layer.net;

import io.github.tabbzing.bl_backpack_layer.BLBackpackLayer;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server → client: placement of one player; empty = forget it (player left). */
public record PlacementSyncPayload(UUID player, Optional<Placement> placement) implements CustomPacketPayload {
    public static final Type<PlacementSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BLBackpackLayer.MOD_ID, "placement_sync"));

    public static final StreamCodec<ByteBuf, PlacementSyncPayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, PlacementSyncPayload::player,
            ByteBufCodecs.optional(Placement.STREAM_CODEC), PlacementSyncPayload::placement,
            PlacementSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
