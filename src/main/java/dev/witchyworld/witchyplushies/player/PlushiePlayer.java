package dev.witchyworld.witchyplushies.player;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public record PlushiePlayer(
        String id,
        String displayName,
        String discordName,
        String username,
        String wool,
        String dye,
        boolean slim
) {
    public String blockId() {
        return "plushie_" + id;
    }

    public ResourceLocation skinTexture() {
        return ResourceLocation.fromNamespaceAndPath("witchyplushies", "textures/entity/plushie/" + id + ".png");
    }

    public String tooltipLabel() {
        return discordName + " (" + username + ")";
    }

    public MapColor mapColor() {
        return MapColor.WOOL;
    }

    public SoundType soundType() {
        return SoundType.WOOL;
    }

    public DyeColor dyeColor() {
        return DyeColor.WHITE;
    }
}
