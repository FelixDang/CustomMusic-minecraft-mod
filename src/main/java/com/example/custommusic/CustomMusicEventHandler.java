package com.example.custommusic;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.*;

/**
 * Listens for {@link SelectMusicEvent} and replaces vanilla background music
 * with custom music selected from user-provided tracks.
 * <p>
 * Tracks are categorized by game situation (menu, creative, survival, underwater,
 * end, credits). If no custom tracks exist for a category, vanilla music plays as fallback.
 */
@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class CustomMusicEventHandler {

    private static final Random RANDOM = new Random();

    private CustomMusicEventHandler() {}

    @SubscribeEvent
    public static void onSelectMusic(SelectMusicEvent event) {
        if (!CustomModConfig.enabled.get()) {
            return; // Mod disabled — let vanilla handle music
        }

        MusicFileScanner.ensureTracksLoaded();

        Music original = event.getOriginalMusic();
        if (original == null) return;

        var replacement = pickReplacement(original);

        if (replacement != null) {
            event.setMusic(replacement);
        }
        // If replacement is null, vanilla music plays (fallback)
    }

    /**
     * Returns a new {@link Music} using a custom SoundEvent matching the category of
     * the original music, or {@code null} to fall through to vanilla.
     */
    private static Music pickReplacement(Music original) {
        Holder<SoundEvent> originalEvent = original.getEvent();

        // Resolve the ResourceLocation of the original music's SoundEvent
        ResourceLocation loc = originalEvent.unwrapKey()
                .map(ResourceKey::location)
                .orElse(null);

        if (loc == null) return null;

        // Map vanilla music locations → our custom track categories
        String category = switch (loc.getPath()) {
            case "music.menu"        -> "menu";
            case "music.creative"    -> "creative";
            case "music.game"        -> "game";
            case "music.under_water" -> "underwater";
            case "music.end"         -> "end";
            case "music.credits"     -> "credits";
            default                  -> "game";  // unknown → treat as game music
        };

        // Only replace known vanilla music; pass through other mods' music
        if (!"minecraft".equals(loc.getNamespace()) && "game".equals(category) && !loc.getPath().startsWith("music.")) {
            return null;
        }

        var candidates = getCandidatesForCategory(category);
        if (candidates.isEmpty()) return null;

        int index = CustomModConfig.shuffle.get()
                ? RANDOM.nextInt(candidates.size())
                : 0;
        var chosen = candidates.get(index);

        // Build a new Music with the same timing as the original
        return new Music(chosen, original.getMinDelay(), original.getMaxDelay(), original.replaceCurrentMusic());
    }

    @SuppressWarnings("unchecked")
    private static List<DeferredHolder<SoundEvent, SoundEvent>> getCandidatesForCategory(String category) {
        return switch (category) {
            case "menu"       -> MusicFileScanner.getAvailableTracks("menu",
                    ModSoundEvents.MENU_1, ModSoundEvents.MENU_2, ModSoundEvents.MENU_3);
            case "creative"   -> MusicFileScanner.getAvailableTracks("creative",
                    ModSoundEvents.CREATIVE_1, ModSoundEvents.CREATIVE_2, ModSoundEvents.CREATIVE_3);
            case "game"       -> MusicFileScanner.getAvailableTracks("game",
                    ModSoundEvents.GAME_1, ModSoundEvents.GAME_2, ModSoundEvents.GAME_3, ModSoundEvents.GAME_4);
            case "underwater" -> MusicFileScanner.getAvailableTracks("underwater",
                    ModSoundEvents.UNDERWATER_1, ModSoundEvents.UNDERWATER_2);
            case "end"        -> MusicFileScanner.getAvailableTracks("end",
                    ModSoundEvents.END_1);
            case "credits"    -> MusicFileScanner.getAvailableTracks("credits",
                    ModSoundEvents.CREDITS_1);
            default           -> List.of();
        };
    }
}
