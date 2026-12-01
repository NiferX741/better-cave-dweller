package de.cadentem.cave_dweller.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;
    public static ForgeConfigSpec.ConfigValue<Boolean> USE_UPDATED_TEXTURES;

    static {
        USE_UPDATED_TEXTURES = BUILDER.comment("Kept for compatibility with the 1.18 config. This build ships one texture.").define("use_updated_textures", true);
        SPEC = BUILDER.build();
    }
}
