package io.github.tabbzing.bl_backpack_layer.net;

import io.github.tabbzing.bl_backpack_layer.BLBackpackLayer;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client → server: "this is how I want my lantern placed". */
public record PlacementUpdatePayload(Placement placement) implements CustomPacketPayload {
    public static final Type<PlacementUpdatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BLBackpackLayer.MOD_ID, "placement_update"));

    public static final StreamCodec<ByteBuf, PlacementUpdatePayload> STREAM_CODEC =
            Placement.STREAM_CODEC.map(PlacementUpdatePayload::new, PlacementUpdatePayload::placement);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
