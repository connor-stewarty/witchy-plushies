package dev.witchyworld.witchyplushies;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.witchyworld.witchyplushies.player.PlushiePlayers;
import dev.witchyworld.witchyplushies.registry.ModBlockEntities;
import dev.witchyworld.witchyplushies.registry.ModBlocks;
import dev.witchyworld.witchyplushies.registry.ModCreativeTabs;
import dev.witchyworld.witchyplushies.registry.ModItems;
import dev.witchyworld.witchyplushies.registry.ModLootModifiers;
import dev.witchyworld.witchyplushies.registry.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(WitchyPlushies.MOD_ID)
public class WitchyPlushies {
    public static final String MOD_ID = "witchyplushies";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WitchyPlushies(IEventBus modEventBus) {
        PlushiePlayers.bootstrap();

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModLootModifiers.GLOBAL_LOOT_MODIFIER_SERIALIZERS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Witchy Plushies loaded {} crew plushie(s)", PlushiePlayers.all().size());
    }
}
