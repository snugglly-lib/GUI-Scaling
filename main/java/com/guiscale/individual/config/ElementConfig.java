package com.guiscale.individual.config;

import dev.isxander.yacl3.config.v2.api.SerialEntry;

/**
 * Per-element GUI scale settings. {@code scale == AUTO} mirrors vanilla's "Auto" GUI Scale
 * option; {@code useVanilla} makes the element ignore {@code scale} entirely and always
 * follow whatever the player's global vanilla GUI Scale option currently is.
 * <p>
 * {@code scale} is a {@code double} for every element so this one class covers both kinds
 * of element, but only the HUD elements (crosshair/hotbar) actually get sub-integer
 * precision in the config screen and at render time - see {@link GuiScaleElement#isHud()}.
 * The screen elements (inventory/chests/etc.) round to the nearest integer before use,
 * since they work by swapping Minecraft's real (integer-only) window GUI scale.
 */
public class ElementConfig {
    public static final double AUTO = 0.0;
    public static final double MAX_SCALE = 10.0;

    @SerialEntry
    public double scale;

    @SerialEntry
    public boolean useVanilla;

    public ElementConfig() {
        this(AUTO, true);
    }

    public ElementConfig(double scale, boolean useVanilla) {
        this.scale = scale;
        this.useVanilla = useVanilla;
    }
}
