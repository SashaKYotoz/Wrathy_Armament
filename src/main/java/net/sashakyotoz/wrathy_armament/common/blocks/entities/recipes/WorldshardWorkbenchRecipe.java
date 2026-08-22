package net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class WorldshardWorkbenchRecipe implements Recipe<CraftingInput> {
    public final ShapedRecipePattern pattern;
    private final ItemStack result;
    final CraftingBookCategory category;
    final boolean showNotification;

    public WorldshardWorkbenchRecipe(CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
        this.category = category;
        this.pattern = pattern;
        this.result = result;
        this.showNotification = showNotification;
    }

    @Override
    public boolean matches(CraftingInput pContainer, Level pLevel) {
        return this.pattern.matches(pContainer);
    }

    @Override
    public ItemStack assemble(CraftingInput simpleCraftingContainer, HolderLookup.Provider provider) {
        return this.getResultItem(provider).copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> completeInput = NonNullList.create();
        for (int i = 0; i < pattern.ingredients().size(); i++)
            completeInput.add(i, pattern.ingredients().get(i));
        return completeInput;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width >= this.pattern.width() && height >= this.pattern.height();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return this.result;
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
        public static final MapCodec<WorldshardWorkbenchRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.EQUIPMENT).forGetter((recipe) -> {
                return recipe.category;
            }), ShapedRecipePattern.MAP_CODEC.forGetter((recipe) -> {
                return recipe.pattern;
            }), ItemStack.STRICT_CODEC.fieldOf("result").forGetter((recipe) -> {
                return recipe.result;
            }), Codec.BOOL.optionalFieldOf("show_notification", true).forGetter((recipe) -> {
                return recipe.showNotification;
            })).apply(instance, WorldshardWorkbenchRecipe::new);
        });
        public static final StreamCodec<RegistryFriendlyByteBuf, WorldshardWorkbenchRecipe> STREAM_CODEC = StreamCodec.of(WorldshardWorkbenchRecipe.Serializer::toNetwork, WorldshardWorkbenchRecipe.Serializer::fromNetwork);

        private static WorldshardWorkbenchRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            CraftingBookCategory craftingbookcategory = buffer.readEnum(CraftingBookCategory.class);
            ShapedRecipePattern shapedrecipepattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
            ItemStack itemstack = ItemStack.STREAM_CODEC.decode(buffer);
            boolean flag = buffer.readBoolean();
            return new WorldshardWorkbenchRecipe(craftingbookcategory, shapedrecipepattern, itemstack, flag);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, WorldshardWorkbenchRecipe recipe) {
            buffer.writeEnum(recipe.category);
            ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeBoolean(recipe.showNotification);
        }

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