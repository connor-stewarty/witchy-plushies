package dev.witchyworld.witchyplushies.registry;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import dev.witchyworld.witchyplushies.block.PlushieBlock;
import dev.witchyworld.witchyplushies.player.PlushiePlayer;
import dev.witchyworld.witchyplushies.player.PlushiePlayers;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(WitchyPlushies.MOD_ID);
    public static final Map<String, DeferredBlock<PlushieBlock>> PLUSHIES = new LinkedHashMap<>();

    static {
        for (PlushiePlayer player : PlushiePlayers.all()) {
            DeferredBlock<PlushieBlock> block = BLOCKS.register(
                    player.blockId(),
                    () -> new PlushieBlock(
                            player,
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.WOOL)
                                    .strength(0.4F)
                                    .sound(SoundType.WOOL)
                                    .noOcclusion()
                                    .pushReaction(PushReaction.DESTROY)
                    )
            );
            PLUSHIES.put(player.id(), block);
        }
    }

    private ModBlocks() {
    }
}
