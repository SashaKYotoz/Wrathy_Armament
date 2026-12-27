package net.sashakyotoz.wrathy_armament.common.datagen.builders;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes.WorldshardWorkbenchRecipe;

import java.util.List;
import java.util.Map;

public class WorkbenchRecipeBuilder implements RecipeBuilder {
    private final Item result;
    private final int count;
    private final List<String> rows = Lists.newArrayList();
    private final Map<Character, Ingredient> key = Maps.newLinkedHashMap();
    private final Map<String, Criterion<?>> criteria = Maps.newLinkedHashMap();
    private boolean showNotification = true;

    public WorkbenchRecipeBuilder(ItemLike pResult, int pCount) {
        this.result = pResult.asItem();
        this.count = pCount;
    }

    public static WorkbenchRecipeBuilder shaped(ItemLike pResult) {
        return shaped(pResult, 1);
    }

    public static WorkbenchRecipeBuilder shaped(ItemLike pResult, int pCount) {
        return new WorkbenchRecipeBuilder(pResult, pCount);
    }

    public WorkbenchRecipeBuilder define(Character pSymbol, ItemLike pItem) {
        return this.define(pSymbol, Ingredient.of(pItem));
    }

    public WorkbenchRecipeBuilder define(Character pSymbol, Ingredient pIngredient) {
        if (this.key.containsKey(pSymbol)) {
            throw new IllegalArgumentException("Symbol '" + pSymbol + "' is already defined!");
        } else if (pSymbol == ' ') {
            throw new IllegalArgumentException("Symbol ' ' (whitespace) is reserved and cannot be defined");
        } else {
            this.key.put(pSymbol, pIngredient);
            return this;
        }
    }

    public WorkbenchRecipeBuilder pattern(String pPattern) {
        if (!this.rows.isEmpty() && pPattern.length() != this.rows.get(0).length()) {
            throw new IllegalArgumentException("Pattern must be the same width on every line!");
        } else {
            this.rows.add(pPattern);
            return this;
        }
    }

    public WorkbenchRecipeBuilder unlockedBy(String pCriterionName, Criterion<?> pCriterionTrigger) {
        this.criteria.put(pCriterionName, pCriterionTrigger);
        return this;
    }

    public WorkbenchRecipeBuilder group(@javax.annotation.Nullable String pGroupName) {
        return this;
    }

    public WorkbenchRecipeBuilder showNotification(boolean pShowNotification) {
        this.showNotification = pShowNotification;
        return this;
    }

    public Item getResult() {
        return this.result;
    }

    @Override
    public void save(RecipeOutput pRecipeOutput, ResourceLocation pRecipeId) {
        if (this.criteria.isEmpty())
            throw new IllegalStateException("No way of obtaining recipe " + pRecipeId);
        Advancement.Builder advancement = pRecipeOutput.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(pRecipeId)).rewards(AdvancementRewards.Builder.recipe(pRecipeId)).requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(advancement::addCriterion);
        WorldshardWorkbenchRecipe recipe = new WorldshardWorkbenchRecipe(CraftingBookCategory.EQUIPMENT, ShapedRecipePattern.of(this.key, this.rows), new ItemStack(this.result, this.count), this.showNotification);
        pRecipeOutput.accept(pRecipeId, recipe, advancement.build(pRecipeId.withPrefix("recipes/" + RecipeCategory.COMBAT.getFolderName() + "/")));
    }
}
