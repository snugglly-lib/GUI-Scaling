package com.guiscale.individual.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Builds the mod's YACL config screen and exposes it through Mod Menu. Every option binds
 * directly to the live {@link ModConfig#HANDLER} instance fields, and each option's bound
 * "default" value is read from a separate defaults-only instance, which is what powers
 * YACL's built-in per-option and per-category reset-to-default buttons for free.
 */
public class ModConfigScreenFactory implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModConfigScreenFactory::buildScreen;
    }

    private static Screen buildScreen(Screen parent) {
        ModConfig config = ModConfig.HANDLER.instance();
        ModConfig defaults = ModConfig.HANDLER.defaults();

        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Individual GUI Scale"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("General"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.literal("Mod"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("Enabled"))
                                        .binding(defaults.modEnabled, () -> config.modEnabled, v -> config.modEnabled = v)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .build())
                        .group(elementGroup(GuiScaleElement.CROSSHAIR, config, defaults))
                        .group(elementGroup(GuiScaleElement.HOTBAR, config, defaults))
                        .group(elementGroup(GuiScaleElement.INVENTORY, config, defaults))
                        .group(elementGroup(GuiScaleElement.CHEST, config, defaults))
                        .group(elementGroup(GuiScaleElement.ENDER_CHEST, config, defaults))
                        .group(elementGroup(GuiScaleElement.SHULKER_BOX, config, defaults))
                        .group(elementGroup(GuiScaleElement.CRAFTING_TABLE, config, defaults))
                        .build())
                .save(ModConfig.HANDLER::save)
                .build()
                .generateScreen(parent);
    }

    private static OptionGroup elementGroup(GuiScaleElement element, ModConfig config, ModConfig defaults) {
        ElementConfig elementConfig = element.config(config);
        ElementConfig defaultConfig = element.config(defaults);

        return OptionGroup.createBuilder()
                .name(Component.literal(element.displayName()))
                .option(Option.<Boolean>createBuilder()
                        .name(Component.literal("Use Vanilla GUI Scale"))
                        .binding(defaultConfig.useVanilla, () -> elementConfig.useVanilla, v -> elementConfig.useVanilla = v)
                        .controller(TickBoxControllerBuilder::create)
                        .build())
                .option(Option.<Double>createBuilder()
                        .name(Component.literal("GUI Scale"))
                        .binding(defaultConfig.scale, () -> elementConfig.scale, v -> elementConfig.scale = v)
                        .controller(opt -> DoubleSliderControllerBuilder.create(opt)
                                .range(ElementConfig.AUTO, ElementConfig.MAX_SCALE)
                                .step(0.1)
                                .formatValue(v -> Component.literal(formatScale(v))))
                        .build())
                .build();
    }

    private static String formatScale(double value) {
        return value <= ElementConfig.AUTO ? "Auto" : String.format(Locale.ROOT, "%.1f", value);
    }
}
