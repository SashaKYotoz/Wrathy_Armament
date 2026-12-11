package net.sashakyotoz.wrathy_armament.common.items.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.swords.HalfZatoichi;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public final class LegacyPlayerDataMigration {
    private static final String FORGE_CAPS = "ForgeCaps";
    private static final String LEGACY_CAPABILITY = "wrathy_armament:properties";

    private LegacyPlayerDataMigration() {
    }

    public static void migrate(Player player, CompoundTag tag) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(HalfZatoichi.LEGACY_ADRENALIN_HEALTH_UUID) != null)
            maxHealth.removeModifier(HalfZatoichi.LEGACY_ADRENALIN_HEALTH_UUID);

        if (!tag.contains(FORGE_CAPS, Tag.TAG_COMPOUND))
            return;
        CompoundTag caps = tag.getCompound(FORGE_CAPS);
        if (!caps.contains(LEGACY_CAPABILITY, Tag.TAG_COMPOUND))
            return;
        CompoundTag legacy = caps.getCompound(LEGACY_CAPABILITY);

        if (legacy.getBoolean("mistsplitterDefenceFlag")) {
            ItemStack mistsplitter = findFirst(player.getInventory());
            if (!mistsplitter.isEmpty()) {
                SwordsData.setDefenseMode(mistsplitter, true);
                SwordsData.setDefenceType(mistsplitter, legacy.getString("mistsplitterDefenceType"));
            }
        }
    }

    private static ItemStack findFirst(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(WrathyArmamentItems.MISTSPLITTER_REFORGED.get()))
                return stack;
        }
        return ItemStack.EMPTY;
    }
}
