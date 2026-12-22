package net.sashakyotoz.wrathy_armament.common.datagen.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ItemLootModifier extends LootModifier {
    public static final Supplier<Codec<ItemLootModifier>> ADD_CODEC = Suppliers.memoize(() -> createCodec(false));
    public static final Supplier<Codec<ItemLootModifier>> REPLACE_CODEC = Suppliers.memoize(() -> createCodec(true));
    private final Item item;
    private final boolean replacesLoot;

    public ItemLootModifier(LootItemCondition[] conditionsIn, Item item, boolean replacesLoot) {
        super(conditionsIn);
        this.item = item;
        this.replacesLoot = replacesLoot;
    }

    private static Codec<ItemLootModifier> createCodec(boolean replacesLoot) {
        return RecordCodecBuilder.create(inst -> codecStart(inst).and(ForgeRegistries.ITEMS.getCodec()
                .fieldOf("item").forGetter(m -> m.item)).apply(inst, (conditions, item) -> new ItemLootModifier(conditions, item, replacesLoot)));
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        for(LootItemCondition condition : this.conditions) {
            if(!condition.test(context)) {
                return generatedLoot;
            }
        }

        if (this.replacesLoot ? context.getRandom().nextFloat() < 0.25f : context.getRandom().nextBoolean()) {
            if (this.replacesLoot)
                generatedLoot.clear();
            generatedLoot.add(new ItemStack(this.item));
        }

        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return this.replacesLoot ? REPLACE_CODEC.get() : ADD_CODEC.get();
    }
}