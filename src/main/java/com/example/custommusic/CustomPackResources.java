package com.example.custommusic;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;

/**
 * A virtual resource pack that serves user-provided .ogg files from
 * {@code config/custommusic/} as if they were inside the mod's assets.
 * <p>
 * This lets the vanilla {@link net.minecraft.client.sounds.SoundEngine} find and
 * play the user's custom music files through registered {@link net.minecraft.sounds.SoundEvent}s
 * without needing the user to modify the mod JAR or create a separate resource pack.
 */
@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class CustomPackResources implements PackResources {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String NAMESPACE = "custommusic";
    private static final String PACK_ID = "custommusic_user_files";
    private static final Path BASE_DIR = FMLPaths.GAMEDIR.get().resolve("config").resolve("custommusic");

    /** Files we serve, keyed by full resource path (e.g. "sounds/menu_1.ogg"). */
    private final Map<String, Path> servedFiles = new LinkedHashMap<>();

    private final PackLocationInfo locationInfo;

    public CustomPackResources() {
        scanAllFiles();
        this.locationInfo = new PackLocationInfo(
                PACK_ID,
                net.minecraft.network.chat.Component.literal("CustomMusic User Files"),
                PackSource.DEFAULT,
                Optional.empty()
        );
    }

    // —— PackResources interface ——

    @Override
    @Nullable
    public IoSupplier<InputStream> getRootResource(String... pElements) {
        return null;
    }

    @Override
    @Nullable
    public IoSupplier<InputStream> getResource(@NotNull PackType packType,
                                               @NotNull ResourceLocation location) {
        if (!location.getNamespace().equals(NAMESPACE)) return null;

        String path = location.getPath();
        Path file = servedFiles.get(path);
        if (file != null && Files.isRegularFile(file)) {
            return () -> Files.newInputStream(file);
        }
        return null;
    }

    @Override
    public void listResources(@NotNull PackType packType,
                              @NotNull String namespace,
                              @NotNull String pathPrefix,
                              @NotNull ResourceOutput resourceOutput) {
        if (!namespace.equals(NAMESPACE)) return;

        for (var entry : servedFiles.entrySet()) {
            String resourcePath = entry.getKey();
            if (resourcePath.startsWith(pathPrefix)) {
                Path file = entry.getValue();
                ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(NAMESPACE, resourcePath);
                resourceOutput.accept(loc, () -> Files.newInputStream(file));
            }
        }
    }

    @Override
    public @NotNull Set<String> getNamespaces(@NotNull PackType pType) {
        return servedFiles.isEmpty() ? Set.of() : Set.of(NAMESPACE);
    }

    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T getMetadataSection(@NotNull MetadataSectionSerializer<T> pDeserializer) {
        if (pDeserializer.getMetadataSectionName().equals("pack")) {
            com.google.gson.JsonObject root = new com.google.gson.JsonObject();
            com.google.gson.JsonObject packObj = new com.google.gson.JsonObject();
            packObj.addProperty("description", "CustomMusic user-provided music files");
            packObj.addProperty("pack_format", 34); // 1.21.1
            root.add("pack", packObj);
            try {
                return pDeserializer.fromJson(root);
            } catch (Exception e) {
                LOGGER.error("CustomMusic: failed to parse pack metadata: {}", e.getMessage());
                return null;
            }
        }
        return null;
    }

    @Override
    public @NotNull PackLocationInfo location() {
        return locationInfo;
    }

    @Override
    public @NotNull String packId() {
        return PACK_ID;
    }

    @Override
    public @NotNull Optional<KnownPack> knownPackInfo() {
        return Optional.empty();
    }

    @Override
    public boolean isHidden() {
        return true;
    }

    @Override
    public void close() {
        // Nothing to close
    }

    // —— File scanning ——

    private void scanAllFiles() {
        servedFiles.clear();

        if (!Files.isDirectory(BASE_DIR)) return;

        for (String category : new String[]{"menu", "creative", "game", "underwater", "end", "credits"}) {
            Path catDir = BASE_DIR.resolve(category);
            if (Files.isDirectory(catDir)) {
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(catDir, "*.ogg")) {
                    for (Path file : stream) {
                        String fileName = file.getFileName().toString();
                        String resourcePath = "sounds/" + fileName;
                        servedFiles.put(resourcePath, file);
                        LOGGER.debug("CustomMusic: registered user track '{}' → {}", resourcePath, file);
                    }
                } catch (IOException e) {
                    LOGGER.warn("CustomMusic: error scanning {}: {}", catDir, e.getMessage());
                }
            }
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(BASE_DIR, "*.ogg")) {
            for (Path file : stream) {
                String fileName = file.getFileName().toString();
                String resourcePath = "sounds/" + fileName;
                servedFiles.putIfAbsent(resourcePath, file);
            }
        } catch (IOException e) {
            LOGGER.debug("CustomMusic: error scanning root: {}", e.getMessage());
        }
    }

    // —— Resource pack registration ——

    /**
     * Injects our custom resource pack into the game's pack repository.
     */
    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (!event.getPackType().equals(PackType.CLIENT_RESOURCES)) {
            return;
        }

        CustomPackResources customPack = new CustomPackResources();
        if (customPack.servedFiles.isEmpty()) {
            LOGGER.info("CustomMusic: No user .ogg files found — using built-in assets only.");
            customPack.close();
            return;
        }

        // ResourcesSupplier requires both openPrimary and openFull
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo pLocation) {
                return customPack;
            }

            @Override
            public PackResources openFull(PackLocationInfo pLocation, Pack.Metadata pMetadata) {
                return customPack;
            }
        };

        PackSelectionConfig selectionConfig = new PackSelectionConfig(
                false,                     // not required
                Pack.Position.TOP,         // top priority
                false                      // not fixed position
        );

        var pack = Pack.readMetaAndCreate(
                customPack.locationInfo,
                supplier,
                PackType.CLIENT_RESOURCES,
                selectionConfig
        );

        event.addRepositorySource(consumer -> consumer.accept(pack));

        LOGGER.info("CustomMusic: Registered {} user music file(s) as virtual resource pack.",
                customPack.servedFiles.size());
    }
}
