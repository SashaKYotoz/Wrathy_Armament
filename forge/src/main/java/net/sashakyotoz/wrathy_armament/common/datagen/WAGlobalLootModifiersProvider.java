package net.sashakyotoz.wrathy_armament.common.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.datagen.loot.ItemLootModifier;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class WAGlobalLootModifiersProvider extends GlobalLootModifierProvider {
    public WAGlobalLootModifiersProvider(PackOutput output) {
        super(output, WrathyArmament.MOD_ID);
    }

    @Override
    protected void start() {
        add("shard_of_orichalcum",new ItemLootModifier(new LootItemCondition[] {
                new LootTableIdCondition.Builder(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY).build() }, WrathyArmamentItems.SHARD_OF_ORICHALCUM.get(), true));
        add("shard_of_mechanvil",new ItemLootModifier(new LootItemCondition[] {
                new LootTableIdCondition.Builder(BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE).build() }, WrathyArmamentItems.SHARD_OF_MECHANVIL.get(), true));
        add("shard_of_clear_mythril",new ItemLootModifier(new LootItemCondition[] {
                new LootTableIdCondition.Builder(BuiltInLootTables.JUNGLE_TEMPLE).build() }, WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL.get(), false));
        add("shard_of_netherness",new ItemLootModifier(new LootItemCondition[] {
                new LootTableIdCondition.Builder(BuiltInLootTables.NETHER_BRIDGE).build() }, WrathyArmamentItems.SHARD_OF_NETHERNESS.get(), false));
        add("cracked_nail",new ItemLootModifier(new LootItemCondition[] {
                new LootTableIdCondition.Builder(BuiltInLootTables.ANCIENT_CITY).build(),
                LootItemRandomChanceCondition.randomChance(0.2F).build() }, WrathyArmamentItems.CRACKED_NAIL.get(), false));
    }
}
