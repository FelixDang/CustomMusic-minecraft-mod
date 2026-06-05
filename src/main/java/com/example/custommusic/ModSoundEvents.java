package com.example.custommusic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.example.custommusic.CustomMusicMod.MOD_ID;

/**
 * Holds all custom SoundEvents that this mod registers.
 * Users replace the corresponding .ogg files in config/custommusic/ to change music.
 */
public class ModSoundEvents {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT, MOD_ID);

    // —— Main Menu music ——
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_1 = register("menu_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_2 = register("menu_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU_3 = register("menu_3");

    // —— Creative mode music ——
    public static final DeferredHolder<SoundEvent, SoundEvent> CREATIVE_1 = register("creative_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> CREATIVE_2 = register("creative_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> CREATIVE_3 = register("creative_3");

    // —— Survival / general game music ——
    public static final DeferredHolder<SoundEvent, SoundEvent> GAME_1 = register("game_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> GAME_2 = register("game_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> GAME_3 = register("game_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> GAME_4 = register("game_4");

    // —— Underwater music ——
    public static final DeferredHolder<SoundEvent, SoundEvent> UNDERWATER_1 = register("underwater_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> UNDERWATER_2 = register("underwater_2");

    // —— End dimension music ——
    public static final DeferredHolder<SoundEvent, SoundEvent> END_1 = register("end_1");

    // —— Credits music ——
    public static final DeferredHolder<SoundEvent, SoundEvent> CREDITS_1 = register("credits_1");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
                ));
    }
}
