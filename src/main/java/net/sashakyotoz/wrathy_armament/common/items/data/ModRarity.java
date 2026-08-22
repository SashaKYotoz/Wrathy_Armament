package net.sashakyotoz.wrathy_armament.common.items.data;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.UnaryOperator;

public class ModRarity {
    public static final EnumProxy<Rarity> LEGENDARY = new EnumProxy<>(
            Rarity.class, -1, "wrathy_armament:legendary", (UnaryOperator<Style>) style -> style.withItalic(true).applyFormat(ChatFormatting.GOLD)
    );
}