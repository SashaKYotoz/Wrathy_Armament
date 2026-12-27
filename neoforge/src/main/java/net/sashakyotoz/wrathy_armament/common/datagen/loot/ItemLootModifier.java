package net.sashakyotoz.wrathy_armament.common.datagen.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ItemLootModifier extends LootModifier {
    public static final Supplier<MapCodec<ItemLootModifier>> ADD_CODEC = Suppliers.memoize(() -> createCodec(false));
    public static final Supplier<MapCodec<ItemLootModifier>> REPLACE_CODEC = Suppliers.memoize(() -> createCodec(true));
    private final Item item;
    private final boolean replacesLoot;

    public ItemLootModifier(LootItemCondition[] conditionsIn, Item item, boolean replacesLoot) {
        super(conditionsIn);
        this.item = item;
        this.replacesLoot = replacesLoot;
    }

    private static MapCodec<ItemLootModifier> createCodec(boolean replacesLoot) {
        return RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(BuiltInRegistries.ITEM.byNameCodec()
                .fieldOf("item").forGetter(m -> m.item)).apply(inst, (conditions, item) -> new ItemLootModifier(conditions, item, replacesLoot)));
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (this.replacesLoot ? context.getRandom().nextFloat() < 0.25f : context.getRandom().nextBoolean()) {
            if (this.replacesLoot)
                generatedLoot.clear();
            generatedLoot.add(new ItemStack(this.item));
        }

        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return this.replacesLoot ? REPLACE_CODEC.get() : ADD_CODEC.get();
    }
}