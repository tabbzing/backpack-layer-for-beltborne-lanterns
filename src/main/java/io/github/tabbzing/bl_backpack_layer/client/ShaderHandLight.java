package io.github.tabbzing.bl_backpack_layer.client;

import io.github.tabbzing.bl_backpack_layer.config.BackpackLayerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.oxcodsnet.beltborne_lanterns.common.LampRegistry;
import net.oxcodsnet.beltborne_lanterns.common.client.ClientBeltPlayers;

/** Light level of the local player's attached (belt/backpack) lantern for the shader hand light. */
public final class ShaderHandLight {
    private ShaderHandLight() {}

    public static int attachedLanternLight() {
        if (!BackpackLayerConfig.SHADER_HAND_LIGHT.get()) return 0;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return 0;
        Item lamp = ClientBeltPlayers.getLamp(player);
        return lamp != null ? LampRegistry.getLuminance(lamp) : 0;
    }
}
