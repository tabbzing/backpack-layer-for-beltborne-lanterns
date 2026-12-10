package io.github.tabbzing.bl_backpack_layer.backpack;

import io.github.tabbzing.bl_backpack_layer.BLBackpackLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * Finds out whether an entity visibly wears a Sophisticated Backpack.
 * <p>
 * Works for every player the client can see (local and remote): the chest slot is synced by
 * vanilla, Curios slots are synced by Curios. Optional mods are only touched through the
 * {@code *Compat} classes, and only when they are loaded, so this class is safe to load
 * without Sophisticated Backpacks or Curios installed.
 */
public final class BackpackDetector {
    private static volatile Boolean backpacksLoaded;
    private static volatile Boolean curiosLoaded;
    private static volatile boolean curiosFailed;

    private BackpackDetector() {}

    public static boolean isWearingBackpack(LivingEntity entity) {
        return find(entity).isWorn();
    }

    public static BackpackSource find(LivingEntity entity) {
        if (entity == null || !backpacksLoaded()) {
            return BackpackSource.NONE;
        }

        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (SophisticatedBackpacksCompat.isBackpack(chest)) {
            return BackpackSource.CHEST;
        }

        if (curiosLoaded() && !curiosFailed) {
            try {
                if (CuriosBackpackCompat.hasVisibleCurio(entity, SophisticatedBackpacksCompat::isBackpack)) {
                    return BackpackSource.CURIOS;
                }
            } catch (RuntimeException | LinkageError e) {
                // Never crash the render thread because of an API mismatch: fall back to chest-only.
                curiosFailed = true;
                BLBackpackLayer.LOGGER.error("Curios backpack lookup failed, Curios support disabled for this session", e);
            }
        }

        return BackpackSource.NONE;
    }

    private static boolean backpacksLoaded() {
        Boolean loaded = backpacksLoaded;
        if (loaded == null) {
            loaded = isLoaded(BLBackpackLayer.SOPHISTICATED_BACKPACKS);
            backpacksLoaded = loaded;
        }
        return loaded;
    }

    private static boolean curiosLoaded() {
        Boolean loaded = curiosLoaded;
        if (loaded == null) {
            loaded = isLoaded(BLBackpackLayer.CURIOS);
            curiosLoaded = loaded;
        }
        return loaded;
    }

    private static boolean isLoaded(String modId) {
        ModList mods = ModList.get();
        return mods != null && mods.isLoaded(modId);
    }
}
