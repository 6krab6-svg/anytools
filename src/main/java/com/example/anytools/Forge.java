package com.example.anytools;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Собирает готовый предмет. Всё считается один раз при крафте, поэтому лагов нет. */
public final class Forge {
    public static ItemStack create(ToolKind kind, BlockItem material) {
        Block block = material.getBlock();
        Stats s = Stats.of(block);
        ItemStack stack = new ItemStack(AnyTools.ITEMS.get(kind));
        String materialId = BuiltInRegistries.BLOCK.getKey(block).toString();

        int color = block.defaultMapColor().col;
        if (color == 0) color = 0xCFE8F0; // стекло и прочие блоки без цвета
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(materialId), List.of(color)));
        stack.set(DataComponents.ITEM_NAME,
                Component.translatable("item.anytools." + kind.id + ".of", block.getName()));
        stack.set(DataComponents.MAX_DAMAGE, s.durability());
        stack.set(DataComponents.REPAIRABLE, new Repairable(HolderSet.direct(material.builtInRegistryHolder())));

        TagKey<Block> mineable = switch (kind) {
            case PICKAXE, HAMMER -> BlockTags.MINEABLE_WITH_PICKAXE;
            case AXE -> BlockTags.MINEABLE_WITH_AXE;
            case SHOVEL -> BlockTags.MINEABLE_WITH_SHOVEL;
            case HOE -> BlockTags.MINEABLE_WITH_HOE;
            default -> null;
        };
        if (mineable != null) {
            stack.set(DataComponents.TOOL, new Tool(List.of(
                    Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(s.incorrect())),
                    Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(mineable), s.miningSpeed())
            ), 1f, 1));
        }

        var mods = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                        kind.damage + s.damage(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                        kind.speed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (kind == ToolKind.SPEAR) {
            mods.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AnyTools.id("reach"),
                    1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        if (materialId.equals("minecraft:slime_block")) {
            mods.add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(AnyTools.id("bounce"),
                    2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, mods.build());
        return stack;
    }
}
