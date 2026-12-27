package net.sashakyotoz.wrathy_armament.fabric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

import java.util.function.Supplier;

public class FabricLootInjections {
    private static LootItemFunctionType<ReplaceWithChanceFunction> replaceWithChanceType;

    public static void register() {
        replaceWithChanceType = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE,
                WrathyArmament.makeId("replace_with_chance"), new LootItemFunctionType<>(ReplaceWithChanceFunction.CODEC));

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (key.equals(BuiltInLootTables.JUNGLE_TEMPLE))
                tableBuilder.withPool(extraItemPool(WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL::get));
            else if (key.equals(BuiltInLootTables.NETHER_BRIDGE))
                tableBuilder.withPool(extraItemPool(WrathyArmamentItems.SHARD_OF_NETHERNESS::get));
            else if (key.equals(BuiltInLootTables.ANCIENT_CITY))
                tableBuilder.withPool(extraItemPool(WrathyArmamentItems.CRACKED_NAIL::get, 0.1F));
            else if (key.equals(BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE))
                tableBuilder.apply(() -> new ReplaceWithChanceFunction(WrathyArmamentItems.SHARD_OF_MECHANVIL.get(), 0.25F));
            else if (key.equals(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY))
                tableBuilder.apply(() -> new ReplaceWithChanceFunction(WrathyArmamentItems.SHARD_OF_ORICHALCUM.get(), 0.25F));
        });
    }

    private static LootPool.Builder extraItemPool(Supplier<Item> item) {
        return extraItemPool(item, 0.5F);
    }

    private static LootPool.Builder extraItemPool(Supplier<Item> item, float chance) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(item.get()));
    }

    public record ReplaceWithChanceFunction(Item item, float chance) implements LootItemFunction {
        public static final MapCodec<ReplaceWithChanceFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(ReplaceWithChanceFunction::item),
                Codec.FLOAT.fieldOf("chance").forGetter(ReplaceWithChanceFunction::chance)
        ).apply(instance, ReplaceWithChanceFunction::new));

        @Override
        public LootItemFunctionType<ReplaceWithChanceFunction> getType() {
            return replaceWithChanceType;
        }

        @Override
        public ItemStack apply(ItemStack stack, LootContext context) {
            return context.getRandom().nextFloat() < this.chance ? new ItemStack(this.item) : stack;
        }
    }
}
