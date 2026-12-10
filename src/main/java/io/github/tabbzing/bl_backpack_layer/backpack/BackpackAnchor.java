package io.github.tabbzing.bl_backpack_layer.backpack;

import io.github.tabbzing.bl_backpack_layer.client.ClientPlacements;
import io.github.tabbzing.bl_backpack_layer.config.BackpackLayerConfig;
import io.github.tabbzing.bl_backpack_layer.net.Placement;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.oxcodsnet.beltborne_lanterns.common.config.BLConfig;
import net.oxcodsnet.beltborne_lanterns.common.config.BLConfigs;
import org.joml.Vector3f;

/**
 * Computes the offset Beltborne's renderer should use so that the lantern hangs on the backpack.
 * <p>
 * Beltborne renders: {@code body → translate(offset) → translate(pivot) → swing rotation → translate(-pivot)}.
 * The swing centre (hang point) is therefore {@code offset + pivot} in torso space. We keep Beltborne's
 * pivot/rotation/scale and only choose the offset so that {@code offset + pivot} lands on our hang point.
 * <p>
 * Torso space (after {@code body.translateAndRotate}): 1 unit = 1 block, origin at the shoulder line,
 * +X = player's left, +Y = down, +Z = backwards.
 * <p>
 * The placement (on/off, side, position) is the <i>wearer's</i> choice, synced via the server
 * ({@link ClientPlacements}); {@code followArmorShift} stays a local rendering detail.
 */
public final class BackpackAnchor {
    private static final float PX = 1f / 16f;
    /** Sophisticated Backpacks: extra z translate (0.35 instead of 0.3) for a Curios backpack over a chestplate. */
    private static final float ARMOR_SHIFT = 0.05f;

    private BackpackAnchor() {}

    /**
     * @param out receives the replacement offset
     * @return {@code true} if the lantern should hang on the backpack, {@code false} to keep the belt offset
     */
    public static boolean backpackOffset(LivingEntity entity, Vector3f out) {
        Placement placement = ClientPlacements.forEntity(entity);
        if (!placement.enabled()) {
            return false;
        }

        BackpackSource source = BackpackDetector.find(entity);
        if (!source.isWorn()) {
            return false;
        }

        float sideSign = placement.left() ? 1f : -1f;
        float hangX = sideSign * placement.sideDistance() * PX;
        float hangY = placement.height() * PX;
        float hangZ = placement.backDistance() * PX;

        if (source == BackpackSource.CURIOS
                && BackpackLayerConfig.FOLLOW_ARMOR_SHIFT.get()
                && !entity.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            hangZ += ARMOR_SHIFT;
        }

        BLConfig beltborne = BLConfigs.get();
        out.set(hangX - beltborne.fPivotX(),
                hangY - beltborne.fPivotY(),
                hangZ - beltborne.fPivotZ());
        return true;
    }
}
