package com.guiscale.individual.mixin;

import com.guiscale.individual.config.GuiScaleElement;
import com.guiscale.individual.scale.ScaleMath;
import com.guiscale.individual.scale.ScreenElementDetector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies a relative pose-stack zoom, anchored at the exact screen center, around a tracked
 * screen's entire render pass (including its tooltips - this is the one method every screen
 * funnels through). {@link MouseScaleMixin} applies the exact inverse to incoming mouse
 * coordinates, so clicks land correctly on the rescaled layout without needing to touch
 * Minecraft's real (integer-only) window GUI scale at all.
 */
@Mixin(Screen.class)
public class ScreenRenderScaleMixin {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
    private void individualGuiScale$pushScale(GuiGraphicsExtractor extractor, int mouseX, int mouseY,
                                               float partialTick, CallbackInfo ci) {
        double factor = currentFactor();
        if (factor == 1.0) {
            return;
        }

        float anchorX = extractor.guiWidth() / 2f;
        float anchorY = extractor.guiHeight() / 2f;

        Matrix3x2fStack pose = extractor.pose();
        pose.pushMatrix();
        pose.translate(anchorX, anchorY);
        pose.scale((float) factor, (float) factor);
        pose.translate(-anchorX, -anchorY);
    }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
    private void individualGuiScale$popScale(GuiGraphicsExtractor extractor, int mouseX, int mouseY,
                                              float partialTick, CallbackInfo ci) {
        if (currentFactor() == 1.0) {
            return;
        }
        extractor.pose().popMatrix();
    }

    private double currentFactor() {
        GuiScaleElement element = ScreenElementDetector.detect((Screen) (Object) this);
        return element == null ? 1.0 : ScaleMath.factorFor(element);
    }
}
