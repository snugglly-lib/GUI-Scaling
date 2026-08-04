package com.guiscale.individual.mixin;

import com.guiscale.individual.config.GuiScaleElement;
import com.guiscale.individual.scale.ScaleMath;
import com.guiscale.individual.scale.ScreenElementDetector;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every real-pixel-to-GUI-space mouse coordinate (used for both click dispatch and hover
 * detection) funnels through these two static conversion methods, which makes them the one
 * choke point where clicks can be corrected for {@link ScreenRenderScaleMixin}'s render-time
 * zoom without touching every individual mouse handler across every screen subclass.
 */
@Mixin(MouseHandler.class)
public class MouseScaleMixin {
    @Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("RETURN"), cancellable = true)
    private static void individualGuiScale$remapX(Window window, double xPos, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(remap(cir.getReturnValue(), window, true));
    }

    @Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("RETURN"), cancellable = true)
    private static void individualGuiScale$remapY(Window window, double yPos, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(remap(cir.getReturnValue(), window, false));
    }

    private static double remap(double vanillaComputed, Window window, boolean horizontal) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null) {
            return vanillaComputed;
        }

        GuiScaleElement element = ScreenElementDetector.detect(screen);
        if (element == null) {
            return vanillaComputed;
        }

        double factor = ScaleMath.factorFor(element);
        if (factor == 1.0) {
            return vanillaComputed;
        }

        double center = horizontal ? window.getGuiScaledWidth() / 2.0 : window.getGuiScaledHeight() / 2.0;
        return center + (vanillaComputed - center) / factor;
    }
}
