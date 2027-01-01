package dev.witchyworld.witchyplushies.client;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import dev.witchyworld.witchyplushies.registry.ModBlockEntities;
import dev.witchyworld.witchyplushies.registry.ModItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = WitchyPlushies.MOD_ID, value = Dist.CLIENT)
public final class WitchyPlushiesClient {
    private WitchyPlushiesClient() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.PLUSHIE.get(), PlushieRenderer::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions extensions = new IClientItemExtensions() {
            private PlushieItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new PlushieItemRenderer();
                }
                return this.renderer;
            }
        };
        Item[] items = ModItems.PLUSHIES.values().stream().map(holder -> (Item) holder.get()).toArray(Item[]::new);
        event.registerItem(extensions, items);
    }
}
