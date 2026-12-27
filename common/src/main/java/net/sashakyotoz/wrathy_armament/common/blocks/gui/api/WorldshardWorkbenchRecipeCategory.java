package net.sashakyotoz.wrathy_armament.common.blocks.gui.api;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes.WorldshardWorkbenchRecipe;
import net.sashakyotoz.wrathy_armament.common.blocks.gui.WorldshardWorkbenchScreen;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlocks;

public class WorldshardWorkbenchRecipeCategory implements IRecipeCategory<RecipeHolder<WorldshardWorkbenchRecipe>> {
    public final static ResourceLocation UID = WrathyArmament.makeId("worldshard_workbench_crafting");
    public static RecipeType<RecipeHolder<WorldshardWorkbenchRecipe>> WORLDSHARD_WORKBENCH_RECIPE = RecipeType.createRecipeHolderType(WorldshardWorkbenchRecipeCategory.UID);

    private final IDrawable icon;
    private final IDrawable background;

    public WorldshardWorkbenchRecipeCategory(IGuiHelper helper) {
        this.background = helper.createDrawable(WorldshardWorkbenchScreen.BACKGROUND_LOCATION, 0, 0, 176, 197);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get()));
    }

    @Override
    public RecipeType<RecipeHolder<WorldshardWorkbenchRecipe>> getRecipeType() {
        return WORLDSHARD_WORKBENCH_RECIPE;
    }
    @Override
    public Component getTitle() {
        return Component.translatable("block.wrathy_armament.worldshard_workbench");
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public int getWidth() {
        return this.background.getWidth();
    }

    @Override
    public int getHeight() {
        return this.background.getHeight();
    }

    @Override
    public void draw(RecipeHolder<WorldshardWorkbenchRecipe> holder, IRecipeSlotsView slotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        this.background.draw(graphics);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<WorldshardWorkbenchRecipe> holder, IFocusGroup iFocusGroup) {
        WorldshardWorkbenchRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, 53, 42).addIngredients(recipe.getIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.INPUT, 53, 13).addIngredients(recipe.getIngredients().get(1));
        builder.addSlot(RecipeIngredientRole.INPUT, 77, 17).addIngredients(recipe.getIngredients().get(2));
        builder.addSlot(RecipeIngredientRole.INPUT, 81, 42).addIngredients(recipe.getIngredients().get(3));
        builder.addSlot(RecipeIngredientRole.INPUT, 77, 67).addIngredients(recipe.getIngredients().get(4));
        builder.addSlot(RecipeIngredientRole.INPUT, 53, 71).addIngredients(recipe.getIngredients().get(5));
        builder.addSlot(RecipeIngredientRole.INPUT, 29, 67).addIngredients(recipe.getIngredients().get(6));
        builder.addSlot(RecipeIngredientRole.INPUT, 25, 42).addIngredients(recipe.getIngredients().get(7));
        builder.addSlot(RecipeIngredientRole.INPUT, 29, 17).addIngredients(recipe.getIngredients().get(8));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 146, 42).addItemStack(recipe.getResultItem(null));
    }
}