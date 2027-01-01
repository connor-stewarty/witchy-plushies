package dev.witchyworld.witchyplushies.registry;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WitchyPlushies.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WITCHY_PLUSHIES =
            CREATIVE_MODE_TABS.register("witchy_plushies", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.witchyplushies"))
                    .icon(() -> {
                        var first = ModItems.PLUSHIES.values().stream().findFirst();
                        return first.map(item -> new ItemStack(item.get())).orElse(ItemStack.EMPTY);
                    })
                    .displayItems((parameters, output) -> ModItems.PLUSHIES.values().forEach(item -> output.accept(item.get())))
                    .build());

    private ModCreativeTabs() {
    }
}
