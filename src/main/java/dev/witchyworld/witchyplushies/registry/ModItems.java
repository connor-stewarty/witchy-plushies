package dev.witchyworld.witchyplushies.registry;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import dev.witchyworld.witchyplushies.item.PlushieBlockItem;
import dev.witchyworld.witchyplushies.player.PlushiePlayer;
import dev.witchyworld.witchyplushies.player.PlushiePlayers;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WitchyPlushies.MOD_ID);
    public static final Map<String, DeferredItem<PlushieBlockItem>> PLUSHIES = new LinkedHashMap<>();

    static {
        for (PlushiePlayer player : PlushiePlayers.all()) {
            DeferredItem<PlushieBlockItem> item = ITEMS.register(
                    player.blockId(),
                    () -> new PlushieBlockItem(ModBlocks.PLUSHIES.get(player.id()).get(), player, new Item.Properties())
            );
            PLUSHIES.put(player.id(), item);
        }
    }

    private ModItems() {
    }
}
