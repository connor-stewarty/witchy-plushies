package dev.witchyworld.witchyplushies.registry;

import dev.witchyworld.witchyplushies.WitchyPlushies;
import dev.witchyworld.witchyplushies.block.PlushieBlock;
import dev.witchyworld.witchyplushies.block.PlushieBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WitchyPlushies.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlushieBlockEntity>> PLUSHIE =
            BLOCK_ENTITIES.register("plushie", () -> BlockEntityType.Builder.of(
                    PlushieBlockEntity::new,
                    ModBlocks.PLUSHIES.values().stream().map(holder -> (Block) holder.get()).toArray(Block[]::new)
            ).build(null));

    private ModBlockEntities() {
    }
}
