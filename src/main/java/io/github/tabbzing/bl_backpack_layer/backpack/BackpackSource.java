package io.github.tabbzing.bl_backpack_layer.backpack;

/** Where a worn backpack was found on a player. */
public enum BackpackSource {
    /** No visible backpack: the lantern stays on the belt. */
    NONE,
    /** Backpack in the vanilla chest armor slot. */
    CHEST,
    /** Backpack in a visible Curios slot (normally "back"). */
    CURIOS;

    public boolean isWorn() {
        return this != NONE;
    }
}
