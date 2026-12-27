package net.sashakyotoz.wrathy_armament.common.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.datagen.loot.ItemLootModifier;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

import java.util.concurrent.CompletableFuture;

public class WAGlobalLootModifiersProvider extends GlobalLootModifierProvider {
    public WAGlobalLootModifiersProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, WrathyArmament.MOD_ID);
    }

    @Override
    protected void start() {
        add("shard_of_orichalcum",new ItemLootModifier(new LootItemCondition[] {
                LootTableIdCondition.builder(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY.location()).build() }, WrathyArmamentItems.SHARD_OF_ORICHALCUM.get(), true));
        add("shard_of_mechanvil",new ItemLootModifier(new LootItemCondition[] {
                LootTableIdCondition.builder(BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE.location()).build() }, WrathyArmamentItems.SHARD_OF_MECHANVIL.get(), true));
        add("shard_of_clear_mythril",new ItemLootModifier(new LootItemCondition[] {
                LootTableIdCondition.builder(BuiltInLootTables.JUNGLE_TEMPLE.location()).build() }, WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL.get(), false));
        add("shard_of_netherness",new ItemLootModifier(new LootItemCondition[] {
                LootTableIdCondition.builder(BuiltInLootTables.NETHER_BRIDGE.location()).build() }, WrathyArmamentItems.SHARD_OF_NETHERNESS.get(), false));
        add("cracked_nail",new ItemLootModifier(new LootItemCondition[] {
                LootTableIdCondition.builder(BuiltInLootTables.ANCIENT_CITY.location()).build(),
                LootItemRandomChanceCondition.randomChance(0.2F).build() }, WrathyArmamentItems.CRACKED_NAIL.get(), false));
    }
}
