package net.sashakyotoz.wrathy_armament.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.sashakyotoz.wrathy_armament.common.items.data.WeaponTooltip;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class ItemWithDescription extends Item {
    public static Supplier<@Nullable Level> clientLevel = () -> null;

    private final String description;
    private Component craftedInto;
    private long recheckTime;

    public ItemWithDescription(Properties properties,String s) {
        super(properties);
        description = s;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(stack, context, list, flag);
        if (!description.isEmpty())
            list.add(Component.translatable(description).withStyle(ChatFormatting.DARK_AQUA));
        appendLine(list, "lore", ChatFormatting.GRAY, ChatFormatting.ITALIC);
        appendLine(list, "use", ChatFormatting.GRAY);
        Level level = clientLevel.get();
        if (level != null && !craftedInto(level).getString().isEmpty())
            list.add(Component.translatable("tooltip.wrathy_armament.used_for", craftedInto).withStyle(ChatFormatting.GRAY));
        appendLine(list, "found", ChatFormatting.GRAY);
    }

    private void appendLine(List<Component> list, String kind, ChatFormatting... style) {
        String key = "tooltip.wrathy_armament." + kind + "." + BuiltInRegistries.ITEM.getKey(this).getPath();
        if (Language.getInstance().has(key))
            WeaponTooltip.wrap(Component.translatable(key), "", list, style);
    }

    private Component craftedInto(Level level) {
        if (craftedInto == null || Util.getMillis() > recheckTime) {
            recheckTime = Util.getMillis() + 5000L;
            ItemStack material = new ItemStack(this);
            craftedInto = ComponentUtils.formatList(Stream.concat(
                            level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream(),
                            level.getRecipeManager().getAllRecipesFor(WrathyArmamentMiscRegistries.WORLDSHARD_WORKBENCH_CRAFTING_TYPE.get()).stream())
                    .map(RecipeHolder::value)
                    .filter(recipe -> recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.test(material)))
                    .map(recipe -> recipe.getResultItem(level.registryAccess()).getItem())
                    .distinct().filter(item -> item != Items.AIR).limit(4)
                    .map(item -> item.getName(new ItemStack(item))).toList(), Component.literal(", "));
        }
        return craftedInto;
    }
}