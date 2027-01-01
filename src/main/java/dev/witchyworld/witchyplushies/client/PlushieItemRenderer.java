package dev.witchyworld.witchyplushies.client;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.witchyworld.witchyplushies.block.PlushieBlock;
import dev.witchyworld.witchyplushies.item.PlushieBlockItem;
import dev.witchyworld.witchyplushies.player.PlushiePlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class PlushieItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final PlushieRenderer renderer;

    public PlushieItemRenderer() {
        this(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public PlushieItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
        this.renderer = new PlushieRenderer(modelSet);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        PlushiePlayer player = playerFromStack(stack);
        if (player == null) {
            return;
        }
        poseStack.pushPose();
        // The block renderer draws a half-block figure in world space. Inventory
        // slots need a larger, centered presentation of that same model.
        if (displayContext == ItemDisplayContext.GUI
                || displayContext == ItemDisplayContext.FIXED
                || displayContext == ItemDisplayContext.GROUND) {
            poseStack.translate(0.0F, -0.08F, 0.0F);
            poseStack.scale(1.55F, 1.55F, 1.55F);
        } else if (displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            poseStack.scale(1.25F, 1.25F, 1.25F);
        }
        this.renderer.renderPlushie(player, Direction.SOUTH, 0.0F, poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    private static PlushiePlayer playerFromStack(ItemStack stack) {
        if (stack.getItem() instanceof PlushieBlockItem plushieItem) {
            return plushieItem.player();
        }
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof PlushieBlock plushieBlock) {
            return plushieBlock.player();
        }
        return null;
    }
}
