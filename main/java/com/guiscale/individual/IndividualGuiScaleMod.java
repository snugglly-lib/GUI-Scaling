package com.guiscale.individual;

import com.guiscale.individual.config.ModConfig;
import com.guiscale.individual.scale.HudScaleRenderer;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client-only entrypoint. Loads the persisted config and registers the HUD layer
 * wrappers (crosshair/hotbar); the per-screen scale swap is handled entirely by the
 * mixins, which read {@link ModConfig#HANDLER} directly whenever a screen opens.
 */
public class IndividualGuiScaleMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModConfig.HANDLER.load();
        HudScaleRenderer.register();
    }
}
