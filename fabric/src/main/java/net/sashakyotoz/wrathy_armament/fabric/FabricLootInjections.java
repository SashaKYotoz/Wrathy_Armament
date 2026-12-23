package net.sashakyotoz.wrathy_armament.fabric;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
    private static final ResourceLocation JUNGLE_TEMPLE = new ResourceLocation("chests/jungle_temple");
    private static final ResourceLocation NETHER_BRIDGE = new ResourceLocation("chests/nether_bridge");
    private static final ResourceLocation TRAIL_RUINS_RARE = new ResourceLocation("archaeology/trail_ruins_rare");
    private static final ResourceLocation DESERT_PYRAMID = new ResourceLocation("archaeology/desert_pyramid");
    private static final ResourceLocation ANCIENT_CITY = new ResourceLocation("chests/ancient_city");

    private static LootItemFunctionType replaceWithChanceType;

    public static void register() {
        replaceWithChanceType = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE,
                WrathyArmament.makeId("replace_with_chance"), new LootItemFunctionType(new ReplaceWithChanceFunction.Serializer()));

        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            if (id.equals(JUNGLE_TEMPLE))
                tableBuilder.withPool(extraItemPool(WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL::get));
            else if (id.equals(NETHER_BRIDGE))
                tableBuilder.withPool(extraItemPool(WrathyArmamentItems.SHARD_OF_NETHERNESS::get));
            else if (id.equals(ANCIENT_CITY))
                tableBuilder.withPool(extraItemPool(WrathyArmamentItems.CRACKED_NAIL::get, 0.1F));
            else if (id.equals(TRAIL_RUINS_RARE))
                tableBuilder.apply(() -> new ReplaceWithChanceFunction(WrathyArmamentItems.SHARD_OF_MECHANVIL.get(), 0.25F));
            else if (id.equals(DESERT_PYRAMID))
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
        @Override
        public LootItemFunctionType getType() {
            return replaceWithChanceType;
        }

        @Override
        public ItemStack apply(ItemStack stack, LootContext context) {
            return context.getRandom().nextFloat() < this.chance ? new ItemStack(this.item) : stack;
        }

        public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<ReplaceWithChanceFunction> {
            @Override
            public void serialize(JsonObject json, ReplaceWithChanceFunction function, JsonSerializationContext context) {
                json.addProperty("item", BuiltInRegistries.ITEM.getKey(function.item()).toString());
                json.addProperty("chance", function.chance());
            }

            @Override
            public ReplaceWithChanceFunction deserialize(JsonObject json, JsonDeserializationContext context) {
                Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(GsonHelper.getAsString(json, "item")));
                return new ReplaceWithChanceFunction(item, GsonHelper.getAsFloat(json, "chance"));
            }
        }
    }
}