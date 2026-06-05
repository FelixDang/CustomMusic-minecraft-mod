package com.example.custommusic;

import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.nio.file.*;
import java.util.*;

import static com.example.custommusic.CustomMusicMod.LOGGER;

/**
 * Scans {@code config/custommusic/} for user-provided {@code .ogg} music files.
 * <p>
 * Expected directory layout (all subdirectories optional):
 * <pre>
 * config/custommusic/
 *   menu/         ← main menu music
 *   creative/     ← creative mode music
 *   game/         ← survival/general gameplay music
 *   underwater/   ← underwater music
 *   end/          ← end dimension music
 *   credits/      ← credits/end poem music
 * </pre>
 * Files at the root level are treated as "game" music.
 */
public class MusicFileScanner {

    private static final Path MUSIC_DIR = Path.of("config", "custommusic");

    /** Cached set of filenames (without extension) that have corresponding .ogg files, keyed by category. */
    private static final Map<String, Set<String>> USER_TRACKS = new HashMap<>();

    private static boolean scanned = false;

    /**
     * (Re)scans the config directory and populates {@link #USER_TRACKS}.
     * Called once on first music selection event. Safe to call multiple times.
     */
    public static synchronized void ensureTracksLoaded() {
        if (scanned) return;
        scanned = true;

        try {
            Files.createDirectories(MUSIC_DIR);
        } catch (Exception e) {
            LOGGER.warn("Could not create config/custommusic/ directory: {}", e.getMessage());
        }

        // Create README if missing
        Path readme = MUSIC_DIR.resolve("README.txt");
        if (!Files.exists(readme)) {
            try {
                Files.writeString(readme, """
                        CustomMusic Mod — Music Folder
                        ================================
                        Place your .ogg music files in the appropriate subdirectories:
                          menu/       → Main menu music
                          creative/   → Creative mode music
                          game/       → Survival / general gameplay music
                          underwater/ → Underwater music
                          end/        → End dimension music
                          credits/    → Credits / end poem music

                        Files placed directly in this folder will be treated as "game" music.

                        Tip: You can convert MP3/WAV to OGG using tools like Audacity,
                        ffmpeg, or online converters.
                        """);
            } catch (Exception e) {
                LOGGER.debug("Could not write README: {}", e.getMessage());
            }
        }

        // Also create subdirectories
        for (String cat : new String[]{"menu", "creative", "game", "underwater", "end", "credits"}) {
            try {
                Files.createDirectories(MUSIC_DIR.resolve(cat));
            } catch (Exception ignored) {}
        }

        scanDirectory();
    }

    private static void scanDirectory() {
        USER_TRACKS.clear();

        // Scan root level → "game" category
        scanCategory("game", MUSIC_DIR);

        // Scan subdirectories
        for (String category : new String[]{"menu", "creative", "game", "underwater", "end", "credits"}) {
            Path subDir = MUSIC_DIR.resolve(category);
            if (Files.isDirectory(subDir)) {
                scanCategory(category, subDir);
            }
        }

        // Log what we found
        int total = USER_TRACKS.values().stream().mapToInt(Set::size).sum();
        if (total > 0) {
            LOGGER.info("CustomMusic: Found {} custom music track(s) across {} categories.",
                    total, USER_TRACKS.size());
        } else {
            LOGGER.info("CustomMusic: No custom music tracks found in config/custommusic/. "
                    + "Vanilla music will play as fallback.");
        }
    }

    private static void scanCategory(String category, Path directory) {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, "*.ogg")) {
            for (Path file : stream) {
                String name = file.getFileName().toString();
                // Strip .ogg extension
                String baseName = name.substring(0, name.length() - 4);
                USER_TRACKS.computeIfAbsent(category, k -> new LinkedHashSet<>()).add(baseName);
            }
        } catch (Exception e) {
            LOGGER.debug("Could not scan {}: {}", directory, e.getMessage());
        }
    }

    /**
     * Returns the subset of the given SoundEvent holders whose backing .ogg files
     * exist in the user's config directory for the given category.
     * <p>
     * The matching is by filename: if a SoundEvent has ID "menu_1", we check if
     * "menu_1.ogg" exists in the "menu" subdirectory of config/custommusic/.
     *
     * @param category  category subdirectory name (e.g. "menu", "game")
     * @param holders   registered SoundEvent holders to check against
     * @return list of holders whose files exist, or empty if none
     */
    @SafeVarargs
    public static List<DeferredHolder<SoundEvent, SoundEvent>> getAvailableTracks(
            String category,
            DeferredHolder<SoundEvent, SoundEvent>... holders) {

        Set<String> userFiles = USER_TRACKS.getOrDefault(category, Set.of());
        if (userFiles.isEmpty()) return List.of();

        List<DeferredHolder<SoundEvent, SoundEvent>> available = new ArrayList<>();
        for (var holder : holders) {
            String id = holder.getId().getPath(); // e.g. "menu_1"
            // Match if user has a file named "menu_1.ogg" in the category directory
            if (userFiles.contains(id)) {
                available.add(holder);
            }
        }
        return available;
    }

    /**
     * Force re-scan on next music event (e.g. after config change).
     */
    public static void invalidate() {
        scanned = false;
        USER_TRACKS.clear();
    }
}
