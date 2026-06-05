package com.example.custommusic;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Mod configuration using NeoForge's {@link ModConfigSpec} system.
 * <p>
 * Config file is created at {@code config/custommusic.toml}.
 */
@EventBusSubscriber(modid = CustomMusicMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class CustomModConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // —— Config entries ——

    /** Whether the mod's music replacement is enabled. */
    public static final ModConfigSpec.BooleanValue enabled = BUILDER
            .comment("Set to false to disable custom music and restore vanilla music.")
            .define("enabled", true);

    /** Whether to randomly shuffle tracks within a category. */
    public static final ModConfigSpec.BooleanValue shuffle = BUILDER
            .comment("If true, tracks within a category are played in random order. "
                    + "If false, tracks play in the order they are found.")
            .define("shuffle", true);

    /** Master volume for custom music (0.0 to 1.0). */
    public static final ModConfigSpec.DoubleValue customVolume = BUILDER
            .comment("Volume multiplier for custom music. 1.0 = full volume, 0.0 = silent.")
            .defineInRange("custom_volume", 1.0, 0.0, 1.0);

    /** Minimum delay between custom tracks in seconds. */
    public static final ModConfigSpec.IntValue minDelaySeconds = BUILDER
            .comment("Minimum delay between custom music tracks (seconds). Vanilla default is ~20s.")
            .defineInRange("min_delay_seconds", 20, 0, 600);

    static final ModConfigSpec SPEC = BUILDER.build();

    static void init() {
        ModContainer container = ModList.get()
                .getModContainerById(CustomMusicMod.MOD_ID)
                .orElseThrow(() -> new IllegalStateException("CustomMusic mod container not found"));
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
    }

    @SubscribeEvent
    public static void onLoad(final ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) {
            CustomMusicMod.LOGGER.info("CustomMusic config loaded.");
        }
    }

    @SubscribeEvent
    public static void onReload(final ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SPEC) {
            CustomMusicMod.LOGGER.info("CustomMusic config reloaded.");
            MusicFileScanner.invalidate();
        }
    }
}
