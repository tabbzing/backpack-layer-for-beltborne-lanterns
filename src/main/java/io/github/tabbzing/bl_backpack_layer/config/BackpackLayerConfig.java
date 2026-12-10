package io.github.tabbzing.bl_backpack_layer.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client config ({@code config/bl_backpack_layer-client.toml}), editable in-game via
 * Mods → Beltborne Lanterns: Backpack Layer → Config. Changes apply immediately.
 * <p>
 * All positions are in <b>pixels</b> (1/16 block) relative to the player's torso:
 * origin = centre of the shoulder line, the same space Sophisticated Backpacks draws the backpack in.
 * The configured point is where the lantern <i>hangs from</i> (its swing pivot).
 */
public final class BackpackLayerConfig {
    public enum Side { RIGHT, LEFT }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.EnumValue<Side> SIDE;
    public static final ModConfigSpec.DoubleValue SIDE_DISTANCE;
    public static final ModConfigSpec.DoubleValue HEIGHT;
    public static final ModConfigSpec.DoubleValue BACK_DISTANCE;
    public static final ModConfigSpec.BooleanValue FOLLOW_ARMOR_SHIFT;
    public static final ModConfigSpec.BooleanValue SHADER_HAND_LIGHT;
    public static final ModConfigSpec.BooleanValue LIGHT_DIAGNOSTICS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        ENABLED = b
                .comment("Hang the Beltborne lantern on a worn Sophisticated Backpack.",
                        "If false (or no backpack is worn) the lantern stays on the belt.")
                .define("enabled", true);

        SIDE = b
                .comment("Side of the backpack the lantern hangs on (from the player's point of view).")
                .defineEnum("side", Side.RIGHT);

        SIDE_DISTANCE = b
                .comment("Sideways distance of the hang point from the body centre, in pixels.",
                        "The backpack is 10 px wide (5 px each side, 6 px with side pouches/tanks).")
                .defineInRange("sideDistance", 7.0, 0.0, 16.0);

        HEIGHT = b
                .comment("Height of the hang point, in pixels below the shoulder line (body is 12 px tall).")
                .defineInRange("height", 4.5, -8.0, 16.0);

        BACK_DISTANCE = b
                .comment("Distance of the hang point behind the body centre, in pixels.",
                        "The player's back is at 2 px, the backpack reaches from about 2 to 8 px.")
                .defineInRange("backDistance", 5.5, -8.0, 16.0);

        FOLLOW_ARMOR_SHIFT = b
                .comment("Sophisticated Backpacks pushes a Curios backpack 0.8 px further back when a chestplate is worn.",
                        "Follow that shift so the lantern stays in the same place relative to the backpack.")
                .define("followArmorShift", true);

        SHADER_HAND_LIGHT = b
                .comment("With Iris shaders: light the surroundings with the attached lantern like a held one",
                        "(smooth shader hand light instead of the step-wise dynamic light, which can look flickery).")
                .define("shaderHandLight", true);

        LIGHT_DIAGNOSTICS = b
                .comment("Troubleshooting: write every change of your own lantern light and every received",
                        "Beltborne lantern sync to the log (logs/latest.log, prefix [BL-Diag]). Leave off normally.")
                .define("lightDiagnostics", false);

        SPEC = b.build();
    }

    private BackpackLayerConfig() {}
}
