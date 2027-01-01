package dev.witchyworld.witchyplushies.registry;

import com.mojang.serialization.MapCodec;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import dev.witchyworld.witchyplushies.loot.WitchPlushieDropModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> GLOBAL_LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, WitchyPlushies.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<WitchPlushieDropModifier>> WITCH_PLUSHIE_DROP =
            GLOBAL_LOOT_MODIFIER_SERIALIZERS.register("witch_plushie_drop", () -> WitchPlushieDropModifier.CODEC);

    private ModLootModifiers() {
    }
}
