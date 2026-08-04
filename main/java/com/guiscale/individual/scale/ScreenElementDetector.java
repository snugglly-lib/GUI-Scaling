package com.guiscale.individual.scale;

import com.guiscale.individual.config.GuiScaleElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Maps a screen instance to the mod's element it corresponds to, or {@code null} if the
 * screen isn't one of the 5 supported screen elements (in which case vanilla behaviour is
 * preserved untouched). Used by both {@link com.guiscale.individual.mixin.ScreenRenderScaleMixin}
 * (to know how much to rescale a screen's rendering) and
 * {@link com.guiscale.individual.mixin.MouseScaleMixin} (to know how to remap clicks for it).
 */
public final class ScreenElementDetector {
    private ScreenElementDetector() {
    }

    public static GuiScaleElement detect(Screen screen) {
        if (screen instanceof InventoryScreen) {
            return GuiScaleElement.INVENTORY;
        }
        if (screen instanceof CraftingScreen) {
            return GuiScaleElement.CRAFTING_TABLE;
        }
        if (screen instanceof ShulkerBoxScreen) {
            return GuiScaleElement.SHULKER_BOX;
        }
        if (screen instanceof ContainerScreen) {
            // Regular chests and ender chests both open the same vanilla ContainerScreen/ChestMenu;
            // the translation key of the title (not the localized text) is the stable way to tell
            // them apart across locales and versions.
            return isEnderChest(screen) ? GuiScaleElement.ENDER_CHEST : GuiScaleElement.CHEST;
        }
        return null;
    }

    private static boolean isEnderChest(Screen screen) {
        Component title = screen.getTitle();
        return title.getContents() instanceof TranslatableContents translatable
                && translatable.getKey().contains("enderchest");
    }
}
