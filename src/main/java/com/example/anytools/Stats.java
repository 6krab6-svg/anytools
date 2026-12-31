package com.example.anytools;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Характеристики материала: зависят от твёрдости блока. Здесь настраивается баланс. */
public record Stats(int durability, float miningSpeed, double damage, TagKey<Block> incorrect) {
    public static Stats of(Block block) {
        float h = block.defaultDestroyTime();
        if (block == Blocks.GOLD_BLOCK) return new Stats(32, 12f, 0, BlockTags.INCORRECT_FOR_GOLD_TOOL);
        if (block == Blocks.IRON_BLOCK) return iron();
        if (h < 1f)  return new Stats(40, 2.5f, 0, BlockTags.INCORRECT_FOR_WOODEN_TOOL);
        if (h < 1.5f) return new Stats(70, 3f, 0.5, BlockTags.INCORRECT_FOR_WOODEN_TOOL);
        if (h < 3f)  return new Stats(140, 4f, 1, BlockTags.INCORRECT_FOR_STONE_TOOL);
        if (h < 5f)  return iron();
        if (h < 30f) return new Stats(1561, 8f, 3, BlockTags.INCORRECT_FOR_DIAMOND_TOOL);
        return new Stats(2031, 9f, 4, BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
    }

    private static Stats iron() {
        return new Stats(250, 6f, 2, BlockTags.INCORRECT_FOR_IRON_TOOL);
    }
}
