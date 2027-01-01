package dev.witchyworld.witchyplushies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.witchyworld.witchyplushies.block.PlushieBlock;
import dev.witchyworld.witchyplushies.block.PlushieBlockEntity;
import dev.witchyworld.witchyplushies.player.PlushiePlayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class PlushieRenderer implements BlockEntityRenderer<PlushieBlockEntity> {
    private final PlayerModel<Player> classicModel;
    private final PlayerModel<Player> slimModel;

    public PlushieRenderer(BlockEntityRendererProvider.Context context) {
        this(context.getModelSet());
    }

    public PlushieRenderer(EntityModelSet modelSet) {
        this.classicModel = new PlayerModel<>(modelSet.bakeLayer(ModelLayers.PLAYER), false);
        this.slimModel = new PlayerModel<>(modelSet.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public void render(PlushieBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        PlushiePlayer player = blockEntity.player();
        if (player == null) {
            return;
        }
        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(PlushieBlock.FACING) ? state.getValue(PlushieBlock.FACING) : Direction.SOUTH;
        float bounce = blockEntity.bounceProgress(partialTick);
        renderPlushie(player, facing, bounce, poseStack, bufferSource, packedLight);
    }

    public void renderPlushie(PlushiePlayer player, Direction facing, float bounce, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        PlayerModel<Player> model = player.slim() ? this.slimModel : this.classicModel;
        ResourceLocation texture = player.skinTexture();

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        // Player models face south by default; add 180 so FACING matches the figure's front.
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.translate(0.0D, bounce * 0.12D, 0.0D);
        float squash = 1.0F + bounce * 0.08F;
        poseStack.scale(squash, 1.0F - bounce * 0.12F, squash);

        // Mini chibi figure, about half a block tall.
        float scale = 0.36F;
        poseStack.scale(-scale, -scale, scale);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        applyChibiScales(model, true);
        var vertexConsumer = bufferSource.getBuffer(RenderType.entityTranslucent(texture));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        applyChibiScales(model, false);
        poseStack.popPose();
    }

    private static void applyChibiScales(PlayerModel<Player> model, boolean chibi) {
        float head = chibi ? 1.35F : 1.0F;
        float body = chibi ? 0.92F : 1.0F;
        model.head.xScale = head;
        model.head.yScale = head;
        model.head.zScale = head;
        model.hat.xScale = head;
        model.hat.yScale = head;
        model.hat.zScale = head;
        model.body.xScale = body;
        model.body.yScale = body;
        model.body.zScale = body;
        model.jacket.xScale = body;
        model.jacket.yScale = body;
        model.jacket.zScale = body;
    }
}
