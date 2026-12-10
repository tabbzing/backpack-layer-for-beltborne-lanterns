package io.github.tabbzing.bl_backpack_layer.client;

import io.github.tabbzing.bl_backpack_layer.BLBackpackLayer;
import io.github.tabbzing.bl_backpack_layer.config.BackpackLayerConfig;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.oxcodsnet.beltborne_lanterns.common.LampRegistry;
import net.oxcodsnet.beltborne_lanterns.common.client.ClientBeltPlayers;

/**
 * Optional troubleshooting log (config {@code lightDiagnostics}). Logs only <i>changes</i>, so walking around
 * with a steady light produces no output; a flickering light shows up as rapid alternating lines.
 */
public final class LightDiagnostics {
    private static final int MAX_LINES_PER_SECOND = 20;

    private static int lastBeltLum = Integer.MIN_VALUE;
    private static int lastSdlLum = Integer.MIN_VALUE;
    private static long tick;
    private static long windowStart;
    private static int linesInWindow;

    private static Method sdlGetLuminance;
    private static boolean sdlLookupDone;

    private LightDiagnostics() {}

    static void onClientTick(ClientTickEvent.Post event) {
        tick++;
        if (!BackpackLayerConfig.LIGHT_DIAGNOSTICS.get()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            lastBeltLum = lastSdlLum = Integer.MIN_VALUE;
            return;
        }

        Item lamp = ClientBeltPlayers.getLamp(player);
        int beltLum = lamp != null ? LampRegistry.getLuminance(lamp) : 0;
        int sdlLum = sdlLuminance(player);

        if (beltLum != lastBeltLum || sdlLum != lastSdlLum) {
            log("tick={} beltLamp={} beltLuminance={} sdlPlayerLuminance={} mainHand={} pos=({}, {}, {})",
                    tick, lamp, beltLum, sdlLum, player.getMainHandItem().getItem(),
                    String.format("%.2f", player.getX()), String.format("%.2f", player.getEyeY()),
                    String.format("%.2f", player.getZ()));
            lastBeltLum = beltLum;
            lastSdlLum = sdlLum;
        }
    }

    /** Called (via mixin) for every Beltborne belt sync packet the client handles. */
    public static void onBeltSync(UUID uuid, ResourceLocation lampId) {
        if (!BackpackLayerConfig.LIGHT_DIAGNOSTICS.get()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean self = player != null && player.getUUID().equals(uuid);
        log("tick={} beltSync received for {} ({}) lamp={}", tick, uuid, self ? "me" : "other", lampId);
    }

    private static int sdlLuminance(LocalPlayer player) {
        if (!sdlLookupDone) {
            sdlLookupDone = true;
            try {
                Class<?> source = Class.forName("toni.sodiumdynamiclights.DynamicLightSource");
                sdlGetLuminance = source.getMethod("sdl$getLuminance");
            } catch (ReflectiveOperationException | LinkageError e) {
                sdlGetLuminance = null;
            }
        }
        if (sdlGetLuminance == null) return -1;
        try {
            return (int) sdlGetLuminance.invoke(player);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return -2;
        }
    }

    private static void log(String format, Object... args) {
        long now = System.currentTimeMillis();
        if (now - windowStart > 1000) {
            windowStart = now;
            linesInWindow = 0;
        }
        if (++linesInWindow > MAX_LINES_PER_SECOND) {
            return;
        }
        BLBackpackLayer.LOGGER.info("[BL-Diag] " + format, args);
    }
}
