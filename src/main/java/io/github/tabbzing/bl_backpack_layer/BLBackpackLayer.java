package io.github.tabbzing.bl_backpack_layer;

import com.mojang.logging.LogUtils;
import io.github.tabbzing.bl_backpack_layer.client.BLBackpackLayerClient;
import io.github.tabbzing.bl_backpack_layer.net.BLNetwork;
import io.github.tabbzing.bl_backpack_layer.server.BLServerEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Backpack Layer for Beltborne Lanterns.
 * <ul>
 *   <li><b>Client:</b> renders the Beltborne lantern on a worn Sophisticated Backpack instead of the belt.</li>
 *   <li><b>Server (optional):</b> re-sends Beltborne's lantern state when players come into view, and shares
 *       every player's lantern placement (side/position) with the others.</li>
 * </ul>
 * Both sides work without the other: networking is registered as optional.
 */
@Mod(BLBackpackLayer.MOD_ID)
public final class BLBackpackLayer {
    public static final String MOD_ID = "bl_backpack_layer";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final String SOPHISTICATED_BACKPACKS = "sophisticatedbackpacks";
    public static final String CURIOS = "curios";

    public BLBackpackLayer(IEventBus modBus, ModContainer container) {
        modBus.addListener(BLNetwork::register);
        BLServerEvents.register();

        if (FMLEnvironment.dist.isClient()) {
            BLBackpackLayerClient.init(modBus, container);
        }

        ModList mods = ModList.get();
        LOGGER.info("Backpack Layer loaded on {} (Sophisticated Backpacks: {}, Curios: {})",
                FMLEnvironment.dist, mods.isLoaded(SOPHISTICATED_BACKPACKS), mods.isLoaded(CURIOS));
    }
}
