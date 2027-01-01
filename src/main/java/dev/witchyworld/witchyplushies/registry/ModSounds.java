package dev.witchyworld.witchyplushies.registry;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, WitchyPlushies.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> PLUSHIE_SQUEAK =
            SOUND_EVENTS.register("plushie_squeak", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(WitchyPlushies.MOD_ID, "plushie_squeak")
            ));

    private ModSounds() {
    }
}
