package com.guiscale.individual.config;

import java.util.function.Function;

/**
 * The 7 independently-scalable elements the mod supports. Each knows how to reach its
 * own {@link ElementConfig} inside {@link ModConfig}, so the rest of the mod never has
 * to hardcode field access per element.
 */
public enum GuiScaleElement {
    CROSSHAIR("Crosshair", cfg -> cfg.crosshair),
    HOTBAR("Hotbar", cfg -> cfg.hotbar),
    INVENTORY("Inventory", cfg -> cfg.inventory),
    CHEST("Chests", cfg -> cfg.chest),
    ENDER_CHEST("Ender Chests", cfg -> cfg.enderChest),
    SHULKER_BOX("Shulker Boxes", cfg -> cfg.shulkerBox),
    CRAFTING_TABLE("Crafting Tables", cfg -> cfg.craftingTable);

    private final String displayName;
    private final Function<ModConfig, ElementConfig> accessor;

    GuiScaleElement(String displayName, Function<ModConfig, ElementConfig> accessor) {
        this.displayName = displayName;
        this.accessor = accessor;
    }

    public String displayName() {
        return displayName;
    }

    public ElementConfig config(ModConfig modConfig) {
        return accessor.apply(modConfig);
    }
}
