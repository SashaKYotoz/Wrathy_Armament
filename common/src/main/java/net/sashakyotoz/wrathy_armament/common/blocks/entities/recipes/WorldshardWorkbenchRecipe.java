package net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record WorldshardWorkbenchRecipe(CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack output,
                                        boolean notifies) implements Recipe<CraftingInput> {
    @Override
    public boolean matches(CraftingInput input, Level level) {
        return this.pattern.matches(input);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.pattern.ingredients();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return this.output.copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= this.pattern.width() && height >= this.pattern.height();
    }

    @Override
    public boolean showNotification() {
        return this.notifies;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<WorldshardWorkbenchRecipe> {
        private Type() {
        }

        public static final Type INSTANCE = new Type();
    }

    public static class Serializer implements RecipeSerializer<WorldshardWorkbenchRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        private static final MapCodec<WorldshardWorkbenchRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.EQUIPMENT).forGetter(WorldshardWorkbenchRecipe::category),
                ShapedRecipePattern.MAP_CODEC.forGetter(WorldshardWorkbenchRecipe::pattern),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(WorldshardWorkbenchRecipe::output),
                Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(WorldshardWorkbenchRecipe::notifies)
        ).apply(instance, WorldshardWorkbenchRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, WorldshardWorkbenchRecipe> STREAM_CODEC = StreamCodec.composite(
                CraftingBookCategory.STREAM_CODEC, WorldshardWorkbenchRecipe::category,
                ShapedRecipePattern.STREAM_CODEC, WorldshardWorkbenchRecipe::pattern,
                ItemStack.STREAM_CODEC, WorldshardWorkbenchRecipe::output,
                ByteBufCodecs.BOOL, WorldshardWorkbenchRecipe::notifies, WorldshardWorkbenchRecipe::new);

        @Override
        public MapCodec<WorldshardWorkbenchRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, WorldshardWorkbenchRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
