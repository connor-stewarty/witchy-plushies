package dev.witchyworld.witchyplushies.item;

import java.util.List;

import dev.witchyworld.witchyplushies.player.PlushiePlayer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

public class PlushieBlockItem extends BlockItem {
    private final PlushiePlayer player;

    public PlushieBlockItem(Block block, PlushiePlayer player, Properties properties) {
        super(block, properties);
        this.player = player;
    }

    public PlushiePlayer player() {
        return player;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.literal(player.tooltipLabel()).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
