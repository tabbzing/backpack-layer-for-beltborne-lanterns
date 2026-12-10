package io.github.tabbzing.bl_backpack_layer.mixin;

import io.github.tabbzing.bl_backpack_layer.client.ShaderHandLight;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Iris: shader packs (e.g. Complementary) draw a smooth, per-pixel "handheld light" from the held item's
 * light value. A lantern on the belt/backpack only gets the block-stepped dynamic light, which looks like
 * flickering while moving. Report the attached lantern's light as the main-hand light value (if higher),
 * so it gets the same smooth light as a held lantern. Local player only; applied only when Iris is present.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.IdMapUniforms$HeldItemSupplier", remap = false)
public abstract class IrisHeldItemSupplierMixin {
    @Shadow(remap = false) private InteractionHand hand;
    @Shadow(remap = false) private int lightValue;

    @Inject(method = "update", at = @At("TAIL"), remap = false, require = 0)
    private void bl_backpack_layer$attachedLanternLight(CallbackInfo ci) {
        if (hand != InteractionHand.MAIN_HAND) return;
        int attached = ShaderHandLight.attachedLanternLight();
        if (attached > lightValue) {
            lightValue = attached;
        }
    }
}
