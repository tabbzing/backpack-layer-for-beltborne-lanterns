package io.github.tabbzing.bl_backpack_layer.backpack;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/**
 * Only loaded when Curios is installed (see {@link BackpackDetector}).
 * <p>
 * Searches all Curios slots (Sophisticated Backpacks uses "back" by default, but modpacks can allow
 * other slots) and only counts slots whose render toggle is on – a hidden backpack is not drawn by
 * Curios, so the lantern should go back to the belt.
 */
final class CuriosBackpackCompat {
    private CuriosBackpackCompat() {}

    static boolean hasVisibleCurio(LivingEntity entity, Predicate<ItemStack> filter) {
        return CuriosApi.getCuriosInventory(entity)
                .map(inv -> {
                    for (SlotResult result : inv.findCurios(filter)) {
                        if (result.slotContext().visible()) {
                            return true;
                        }
                    }
                    return false;
                })
                .orElse(false);
    }
}
