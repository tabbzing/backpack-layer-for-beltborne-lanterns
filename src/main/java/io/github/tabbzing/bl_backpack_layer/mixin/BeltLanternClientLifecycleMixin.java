package io.github.tabbzing.bl_backpack_layer.mixin;

import io.github.tabbzing.bl_backpack_layer.client.LightDiagnostics;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.oxcodsnet.beltborne_lanterns.common.client.BeltLanternClientLifecycle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostics only: see every belt sync packet Beltborne applies on the client. */
@Mixin(value = BeltLanternClientLifecycle.class, remap = false)
public abstract class BeltLanternClientLifecycleMixin {
    @Inject(method = "onBeltSync", at = @At("HEAD"), require = 0)
    private static void bl_backpack_layer$logBeltSync(UUID uuid, ResourceLocation lampId, CallbackInfo ci) {
        LightDiagnostics.onBeltSync(uuid, lampId);
    }
}
