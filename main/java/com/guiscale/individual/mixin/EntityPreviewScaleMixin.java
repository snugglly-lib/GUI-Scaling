package com.guiscale.individual.mixin;

import com.guiscale.individual.config.GuiScaleElement;
import com.guiscale.individual.scale.ScaleMath;
import com.guiscale.individual.scale.ScreenElementDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The 3D "picture-in-picture" entity preview (used for the player model shown in the
 * inventory screen) is drawn through a separate code path from the rest of a screen's 2D
 * elements: {@link GuiGraphicsExtractor#entity} stores its own raw x0/y0/x1/y1 viewport
 * rectangle rather than capturing the current pose-stack transform the way every other draw
 * call on this class does, so {@link ScreenRenderScaleMixin}'s pose scale has no effect on
 * it at all. This mixin applies the exact same center-anchored transform to that viewport
 * rectangle to reposition it correctly, and separately multiplies the model's own {@code
 * scale} parameter - the viewport rectangle alone only moves/resizes the box, it does not
 * make the model drawn inside it any bigger.
 */
@Mixin(GuiGraphicsExtractor.class)
public class EntityPreviewScaleMixin {
    @ModifyVariable(method = "entity", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float individualGuiScale$scaleModelSize(float scale) {
        double factor = currentFactor();
        return (float) (scale * factor);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int individualGuiScale$scaleX0(int x0) {
        return scaleCoord(x0, true);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private int individualGuiScale$scaleY0(int y0) {
        return scaleCoord(y0, false);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private int individualGuiScale$scaleX1(int x1) {
        return scaleCoord(x1, true);
    }

    @ModifyVariable(method = "entity", at = @At("HEAD"), ordinal = 3, argsOnly = true)
    private int individualGuiScale$scaleY1(int y1) {
        return scaleCoord(y1, false);
    }

    private int scaleCoord(int value, boolean horizontal) {
        double factor = currentFactor();
        if (factor == 1.0) {
            return value;
        }

        GuiGraphicsExtractor self = (GuiGraphicsExtractor) (Object) this;
        double center = horizontal ? self.guiWidth() / 2.0 : self.guiHeight() / 2.0;
        return (int) Math.round(center + (value - center) * factor);
    }

    private double currentFactor() {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null) {
            return 1.0;
        }
        GuiScaleElement element = ScreenElementDetector.detect(screen);
        return element == null ? 1.0 : ScaleMath.factorFor(element);
    }
}
