package com.example.custommusic;

import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/**
 * Main mod class for CustomMusic.
 * <p>
 * This mod replaces Minecraft's vanilla background music with user-provided
 * custom music files. Place your .ogg files in {@code config/custommusic/}
 * organized by subdirectory (menu/, creative/, game/, underwater/, end/).
 */
@Mod(CustomMusicMod.MOD_ID)
public class CustomMusicMod {

    public static final String MOD_ID = "custommusic";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CustomMusicMod(IEventBus modEventBus) {
        // Register our custom SoundEvents
        ModSoundEvents.SOUND_EVENTS.register(modEventBus);

        // Register mod configuration
        CustomModConfig.init();

        LOGGER.info("CustomMusic mod initialized! Place your .ogg files in config/custommusic/");
    }
}
