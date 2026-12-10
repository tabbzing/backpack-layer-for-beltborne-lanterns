package io.github.tabbzing.bl_backpack_layer.net;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * How a player wants their lantern placed on the backpack. Positions in pixels, see BackpackLayerConfig.
 * Chosen by the wearer and shared with all other players through the server.
 */
public record Placement(boolean enabled, boolean left, float sideDistance, float height, float backDistance) {
    public static final float SIDE_MIN = 0f, SIDE_MAX = 16f;
    public static final float OFFSET_MIN = -8f, OFFSET_MAX = 16f;

    public static final StreamCodec<ByteBuf, Placement> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, Placement::enabled,
            ByteBufCodecs.BOOL, Placement::left,
            ByteBufCodecs.FLOAT, Placement::sideDistance,
            ByteBufCodecs.FLOAT, Placement::height,
            ByteBufCodecs.FLOAT, Placement::backDistance,
            Placement::new
    );

    /** Same ranges as the config; protects other clients from absurd values sent by a modified client. */
    public Placement sanitized() {
        return new Placement(enabled, left,
                clamp(sideDistance, SIDE_MIN, SIDE_MAX),
                clamp(height, OFFSET_MIN, OFFSET_MAX),
                clamp(backDistance, OFFSET_MIN, OFFSET_MAX));
    }

    private static float clamp(float v, float min, float max) {
        return Float.isFinite(v) ? Mth.clamp(v, min, max) : 0f;
    }
}
