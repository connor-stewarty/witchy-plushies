package dev.witchyworld.witchyplushies.block;

import dev.witchyworld.witchyplushies.player.PlushiePlayer;
import dev.witchyworld.witchyplushies.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PlushieBlockEntity extends BlockEntity {
    public static final int BOUNCE_DURATION = 10;

    private int bounceTicks;

    public PlushieBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLUSHIE.get(), pos, state);
    }

    public PlushiePlayer player() {
        if (this.getBlockState().getBlock() instanceof PlushieBlock plushieBlock) {
            return plushieBlock.player();
        }
        return null;
    }

    public void startBounce() {
        this.bounceTicks = BOUNCE_DURATION;
    }

    public float bounceProgress(float partialTick) {
        if (this.bounceTicks <= 0) {
            return 0.0F;
        }
        float remaining = (this.bounceTicks - partialTick) / (float) BOUNCE_DURATION;
        return (float) Math.sin((1.0F - remaining) * Math.PI);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, PlushieBlockEntity blockEntity) {
        if (blockEntity.bounceTicks > 0) {
            blockEntity.bounceTicks--;
        }
    }
}
