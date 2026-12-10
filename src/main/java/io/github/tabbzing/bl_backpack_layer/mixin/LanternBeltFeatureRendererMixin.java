package io.github.tabbzing.bl_backpack_layer.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tabbzing.bl_backpack_layer.backpack.BackpackAnchor;
import net.minecraft.world.entity.LivingEntity;
import net.oxcodsnet.beltborne_lanterns.common.client.LanternBeltFeatureRenderer;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Moves Beltborne's lantern from the belt to the backpack.
 * <p>
 * Target: the first {@code PoseStack.translate(FFF)} in {@code render} – the belt offset from Beltborne's
 * config (Beltborne 1.2.6/1.2.7). Everything after it (pivot, swing physics, scale, debug axes) is untouched,
 * so the lantern swings around the new hang point exactly like on the belt.
 */
@Mixin(value = LanternBeltFeatureRenderer.class, remap = false)
public abstract class LanternBeltFeatureRendererMixin {
    @Unique
    private static final ThreadLocal<Vector3f> bl_backpack_layer$offset = ThreadLocal.withInitial(Vector3f::new);

    @WrapOperation(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0)
    )
    private void bl_backpack_layer$moveToBackpack(PoseStack poseStack, float x, float y, float z,
                                                  Operation<Void> original,
                                                  @Local(argsOnly = true) LivingEntity entity) {
        Vector3f offset = bl_backpack_layer$offset.get();
        if (BackpackAnchor.backpackOffset(entity, offset)) {
            original.call(poseStack, offset.x, offset.y, offset.z);
        } else {
            original.call(poseStack, x, y, z);
        }
    }
}
