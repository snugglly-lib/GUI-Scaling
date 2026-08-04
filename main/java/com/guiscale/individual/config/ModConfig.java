package com.guiscale.individual.config;

import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

/**
 * Root config class, persisted as JSON5 via YACL's config-v2 API.
 */
public class ModConfig {
    public static final ConfigClassHandler<ModConfig> HANDLER = ConfigClassHandler.createBuilder(ModConfig.class)
            .id(Identifier.fromNamespaceAndPath("individual-gui-scale", "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("individual-gui-scale.json5"))
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry
    public boolean modEnabled = true;

    @SerialEntry
    public ElementConfig crosshair = new ElementConfig(ElementConfig.AUTO, true);

    @SerialEntry
    public ElementConfig hotbar = new ElementConfig(ElementConfig.AUTO, true);

    @SerialEntry
    public ElementConfig inventory = new ElementConfig(ElementConfig.AUTO, true);

    @SerialEntry
    public ElementConfig chest = new ElementConfig(ElementConfig.AUTO, true);

    @SerialEntry
    public ElementConfig enderChest = new ElementConfig(ElementConfig.AUTO, true);

    @SerialEntry
    public ElementConfig shulkerBox = new ElementConfig(ElementConfig.AUTO, true);

    @SerialEntry
    public ElementConfig craftingTable = new ElementConfig(ElementConfig.AUTO, true);
}
