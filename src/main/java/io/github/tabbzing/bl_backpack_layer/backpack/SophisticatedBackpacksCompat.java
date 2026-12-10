package io.github.tabbzing.bl_backpack_layer.backpack;

import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;

/**
 * Only loaded when Sophisticated Backpacks is installed (see {@link BackpackDetector}).
 * Covers all tiers (leather … netherite), since they all share {@link BackpackItem}.
 */
final class SophisticatedBackpacksCompat {
    private SophisticatedBackpacksCompat() {}

    static boolean isBackpack(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof BackpackItem;
    }
}
