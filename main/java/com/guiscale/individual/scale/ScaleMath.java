package com.guiscale.individual.scale;

import com.guiscale.individual.config.ElementConfig;
import com.guiscale.individual.config.GuiScaleElement;
import com.guiscale.individual.config.ModConfig;
import net.minecraft.client.Minecraft;

/**
 * Every supported element - HUD or screen - is scaled the same way: a relative multiplier
 * applied on top of whatever the player's real vanilla GUI scale currently is. A factor of
 * {@code 1.0} means "no override, render exactly as vanilla would". This one calculation is
 * shared by {@link HudScaleRenderer} (which applies it as a pose-stack transform around a
 * HUD layer) and the screen render/mouse mixins (which apply it as a pose-stack transform
 * around the whole screen, plus an inverse remap of incoming mouse coordinates so clicks
 * still land on the right pixel).
 */
public final class ScaleMath {
    private ScaleMath() {
    }

    public static double factorFor(GuiScaleElement element) {
        ModConfig config = ModConfig.HANDLER.instance();
        if (!config.modEnabled) {
            return 1.0;
        }

        ElementConfig elementConfig = element.config(config);
        if (elementConfig.useVanilla || elementConfig.scale <= ElementConfig.AUTO) {
            return 1.0;
        }

        int vanillaScale = Minecraft.getInstance().getWindow().getGuiScale();
        if (vanillaScale <= 0) {
            return 1.0;
        }

        return elementConfig.scale / vanillaScale;
    }
}
