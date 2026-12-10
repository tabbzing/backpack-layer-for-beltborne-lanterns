package io.github.tabbzing.bl_backpack_layer.client;

import io.github.tabbzing.bl_backpack_layer.BLBackpackLayer;
import io.github.tabbzing.bl_backpack_layer.config.BackpackLayerConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only setup. Only called on the physical client. */
public final class BLBackpackLayerClient {
    private BLBackpackLayerClient() {}

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, BackpackLayerConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modBus.addListener(BLBackpackLayerClient::onConfigReloaded);
        NeoForge.EVENT_BUS.addListener(BLBackpackLayerClient::onLoggingIn);
        NeoForge.EVENT_BUS.addListener(BLBackpackLayerClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(LightDiagnostics::onClientTick);
    }

    private static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientPlacements.clear();
        ClientPlacements.sendOwnPlacement();
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientPlacements.clear();
    }

    /** Config changed (in-game screen or edited file) → tell the server so other players see it too. */
    private static void onConfigReloaded(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == BackpackLayerConfig.SPEC
                && BLBackpackLayer.MOD_ID.equals(event.getConfig().getModId())) {
            ClientPlacements.sendOwnPlacementLater();
        }
    }
}
