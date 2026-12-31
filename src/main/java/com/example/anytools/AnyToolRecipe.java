package com.example.anytools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AnyToolRecipe extends CustomRecipe {
    public AnyToolRecipe(CraftingBookCategory category) {
        super(category);
    }

    private record Match(ToolKind kind, BlockItem material) {}

    private static Match find(CraftingInput in) {
        for (ToolKind kind : ToolKind.values()) {
            Match m = test(in, kind, false);
            if (m == null) m = test(in, kind, true);
            if (m != null) return m;
        }
        return null;
    }

    private static Match test(CraftingInput in, ToolKind kind, boolean mirror) {
        String[] p = kind.pattern;
        if (in.height() != p.length || in.width() != p[0].length()) return null;
        Item material = null;
        for (int y = 0; y < p.length; y++) {
            for (int x = 0; x < p[y].length(); x++) {
                char c = p[y].charAt(mirror ? p[y].length() - 1 - x : x);
                ItemStack stack = in.getItem(x, y);
                if (c == ' ') {
                    if (!stack.isEmpty()) return null;
                } else if (c == 'S') {
                    if (!stack.is(Items.STICK)) return null;
                } else {
                    if (material == null) material = stack.getItem();
                    if (stack.isEmpty() || !stack.is(material)) return null;
                }
            }
        }
        return material instanceof BlockItem b && allowed(b) ? new Match(kind, b) : null;
    }

    private static boolean allowed(BlockItem item) {
        ItemStack stack = new ItemStack(item);
        // Доски и булыжник оставляем ванильным рецептам
        if (stack.is(ItemTags.PLANKS) || stack.is(ItemTags.STONE_TOOL_MATERIALS)) return false;
        BlockState state = item.getBlock().defaultBlockState();
        return item.getBlock().defaultDestroyTime() >= 0
                && !state.hasBlockEntity()
                && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return find(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Match m = find(input);
        return m == null ? ItemStack.EMPTY : Forge.create(m.kind(), m.material());
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return AnyTools.SERIALIZER;
    }
}
