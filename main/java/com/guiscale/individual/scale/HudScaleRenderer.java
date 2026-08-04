package com.guiscale.individual.scale;

import com.guiscale.individual.config.GuiScaleElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

/**
 * Independently rescales the crosshair and hotbar HUD layers via Fabric API's HUD layer
 * registry, rather than mixing into vanilla's (private/lambda) layer methods directly.
 * Unlike screens - which use {@link com.guiscale.individual.mixin.ScreenRenderScaleMixin} -
 * these render simultaneously during normal gameplay (not one at a time), so each needs its
 * own relative transform applied around the vanilla layer's own rendering, anchored so it
 * stays centered/pinned in place regardless of scale. The scale math itself is identical to
 * screens - see {@link ScaleMath}.
 */
public final class HudScaleRenderer {
    private HudScaleRenderer() {
    }

    public static void register() {
        wrap(VanillaHudElements.CROSSHAIR, GuiScaleElement.CROSSHAIR, true);

        // "Hotbar" covers the whole bottom status cluster, not just the item slots - health,
        // hunger/air, armor, and XP all sit right above/around the hotbar and would look
        // broken (mismatched size) if they didn't scale along with it.
        wrap(VanillaHudElements.HOTBAR, GuiScaleElement.HOTBAR, false);
        wrap(VanillaHudElements.ARMOR_BAR, GuiScaleElement.HOTBAR, false);
        wrap(VanillaHudElements.HEALTH_BAR, GuiScaleElement.HOTBAR, false);
        wrap(VanillaHudElements.FOOD_BAR, GuiScaleElement.HOTBAR, false);
        wrap(VanillaHudElements.AIR_BAR, GuiScaleElement.HOTBAR, false);
        wrap(VanillaHudElements.MOUNT_HEALTH, GuiScaleElement.HOTBAR, false);
        // INFO_BAR is the actual XP/locator/vehicle-jump bar graphic; EXPERIENCE_LEVEL is
        // just the little level number drawn on top of it - both need wrapping or the
        // number drifts away from the (unscaled) bar it's supposed to sit on.
        wrap(VanillaHudElements.INFO_BAR, GuiScaleElement.HOTBAR, false);
        wrap(VanillaHudElements.EXPERIENCE_LEVEL, GuiScaleElement.HOTBAR, false);
    }

    private static void wrap(Identifier vanillaId, GuiScaleElement element, boolean anchorCenter) {
        HudElementRegistry.replaceElement(vanillaId, original ->
                (extractor, tracker) -> renderScaled(original, extractor, tracker, element, anchorCenter));
    }

    private static void renderScaled(HudElement original, GuiGraphicsExtractor extractor, DeltaTracker tracker,
                                      GuiScaleElement element, boolean anchorCenter) {
        double factor = ScaleMath.factorFor(element);
        if (factor == 1.0) {
            original.extractRenderState(extractor, tracker);
            return;
        }

        float anchorX = extractor.guiWidth() / 2f;
        float anchorY = anchorCenter ? extractor.guiHeight() / 2f : extractor.guiHeight();

        Matrix3x2fStack pose = extractor.pose();
        pose.pushMatrix();
        pose.translate(anchorX, anchorY);
        pose.scale((float) factor, (float) factor);
        pose.translate(-anchorX, -anchorY);
        original.extractRenderState(extractor, tracker);
        pose.popMatrix();
    }
}
