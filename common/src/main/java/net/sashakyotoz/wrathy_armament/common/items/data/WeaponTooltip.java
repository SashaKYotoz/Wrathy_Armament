package net.sashakyotoz.wrathy_armament.common.items.data;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.swords.MistsplitterReforged;
import net.sashakyotoz.wrathy_armament.common.items.swords.Murasama;
import net.sashakyotoz.wrathy_armament.common.items.swords.PureNail;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;

public record WeaponTooltip(int iconRow, int color, @Nullable String game, String type, List<Ability> abilities) {
    public record Ability(String id, String... inputs) {
    }

    public static BooleanSupplier detailed = () -> false;

    private static final String KEY = "tooltip.wrathy_armament.";
    private static final Style ICONS = Style.EMPTY.withFont(WrathyArmament.makeId("tooltip"));
    private static final int LINE_LENGTH = 44;
    private static final Map<String, WeaponTooltip> WEAPONS = new HashMap<>();

    static {
        add("phantom_lancer", 0x8C9CE0, null, "lance",
                new Ability("circular_attack", "tap_use"),
                new Ability("ranged_sweep", "hold_use_085"));
        add("mirror_sword", 0xF0F0F0, null, "longsword",
                new Ability("sight_of_reflection", "hold_use_06"),
                new Ability("repel", "sneak", "use"));
        add("zenith", 0xA592F0, "Terraria", "greatsword",
                new Ability("oo_zenith", "use"));
        add("johannes_sword", 0xE0605C, "Rogue Legacy", "greatsword",
                new Ability("dash", "use"),
                new Ability("spear_attack", "attack_block"),
                new Ability("dagger_backstep", "sneak", "use"));
        add("master_sword", 0xB0E0E0, "The Legend of Zelda", "longsword",
                new Ability("gale_strike", "sneak", "use"),
                new Ability("alter_time", "use"),
                new Ability("warding_light", "sneak", "hold_use"),
                new Ability("sword_beam", "sneak", "attack_air"));
        add("blade_of_chaos", 0xE0A060, "God of War", "chained_blades",
                new Ability("rising_fury", "sneak", "hold_use_1"),
                new Ability("gods_combo", "use"));
        add("frostmourne", 0x8AF0F0, "World of Warcraft", "runeblade",
                new Ability("frozen_somersault", "tap_use"),
                new Ability("soulstorm_barrage", "hold_use_1"),
                new Ability("rising_of_the_fallen", "sneak", "use"));
        add("murasama", 0xFF5A6E, "Metal Gear", "katana",
                new Ability("ripper_whirlwind", "use"),
                new Ability("blade_blink", "sneak", "attack_air"),
                new Ability("hf_absorption", "passive"));
        add("mistsplitter_reforged", 0xE8F4FF, "Genshin Impact", "sword",
                new Ability("element_shift", "use"),
                new Ability("elemental_ward", "sneak", "use"),
                new Ability("time_charger", "passive"));
        add("half_zatoichi", 0xF0E68C, "Team Fortress 2", "katana",
                new Ability("charge_dash", "use"),
                new Ability("adrenalin", "sneak", "use"),
                new Ability("hostage_of_weapon", "passive"));
        add("blackrazor", 0xB98CF0, "Dungeons & Dragons", "greatsword",
                new Ability("soul_hunter", "sneak", "use"),
                new Ability("devour", "passive"));
        add("pure_nail", 0xF4F4FF, "Hollow Knight", "",
                new Ability("falling_strike", "attack_falling"),
                new Ability("nail_arts", "hold_use_1"),
                new Ability("mend", "sneak", "hold_use"));
    }

    private static void add(String id, int color, @Nullable String game, String type, Ability... abilities) {
        WEAPONS.put(id, new WeaponTooltip(WEAPONS.size(), color, game, type, List.of(abilities)));
    }

    public static @Nullable WeaponTooltip of(Item item) {
        return WEAPONS.get(BuiltInRegistries.ITEM.getKey(item).getPath());
    }

    public void append(SwordLikeItem item, ItemStack stack, List<Component> list) {
        int accent = item instanceof MistsplitterReforged ? lighten(MistsplitterReforged.elementColor(SwordsData.getDefenceType(stack))) : color;
        list.add(origin(item, stack).append(" · ").append(item instanceof PureNail nail
                ? Component.translatable("item.wrathy_armament.pure_nail_tier" + nail.getNailTier(stack))
                : Component.translatable(KEY + "type." + type)).withStyle(ChatFormatting.GRAY));
        list.add(sparkles(item, stack));
        boolean expanded = detailed.getAsBoolean();
        for (int i = 0; i < abilities.size(); i++) {
            Ability ability = abilities.get(i);
            MutableComponent line = Component.empty()
                    .append(icon(iconRow * 4 + i, 1).withStyle(style -> style.withColor(accent)))
                    .append(" ")
                    .append(Component.translatable(KEY + "ability." + ability.id()).withStyle(style -> style.withColor(accent)));
            list.add(line);
            if (expanded) {
                line.append(inputs(ability));
                wrap(Component.translatable(KEY + "ability." + ability.id() + ".desc"), "   ", list, ChatFormatting.GRAY);
            }
        }
        appendCounters(item, stack, list);
        if (!expanded)
            list.add(Component.translatable("tooltip.press_shift").withStyle(ChatFormatting.DARK_GRAY));
        else if (OnActionsTrigger.isEpicFightIn())
            wrap(Component.translatable(KEY + "epic_fight"), "", list, ChatFormatting.DARK_GRAY);
    }

    public static void wrap(Component text, String indent, List<Component> list, ChatFormatting... style) {
        StringBuilder line = new StringBuilder(indent);
        for (String word : text.getString().split(" ")) {
            if (line.length() > indent.length() && line.length() + word.length() > LINE_LENGTH) {
                list.add(Component.literal(line.toString().stripTrailing()).withStyle(style));
                line = new StringBuilder(indent);
            }
            line.append(word).append(' ');
        }
        list.add(Component.literal(line.toString().stripTrailing()).withStyle(style));
    }

    private MutableComponent origin(SwordLikeItem item, ItemStack stack) {
        if (game == null)
            return Component.translatable(KEY + "original");
        return Component.literal(item instanceof Murasama && stack.getHoverName().getString().contains("Blue") ? "Terraria" : game);
    }

    private static MutableComponent sparkles(SwordLikeItem item, ItemStack stack) {
        int sparkles = Math.min(item.getCurrentSparkles(stack), 5);
        MutableComponent line = Component.empty()
                .append(icon(48, sparkles).withStyle(ChatFormatting.GOLD))
                .append(icon(49, 5 - sparkles).withStyle(ChatFormatting.DARK_GRAY));
        if (sparkles < 5) {
            int needed = XPTiers.values()[sparkles].getNeededXP();
            int stored = item.getStoredXP(stack);
            line.append(Component.literal(" ").append(Component.translatable(KEY + "xp", stored, needed))
                    .withStyle(stored > needed ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        }
        return line;
    }

    private static MutableComponent inputs(Ability ability) {
        MutableComponent line = Component.literal(" [").withStyle(ChatFormatting.GOLD);
        for (int i = 0; i < ability.inputs().length; i++)
            line.append(i == 0 ? "" : " + ").append(Component.translatable(KEY + "input." + ability.inputs()[i]));
        return line.append("]");
    }

    private static MutableComponent icon(int index, int count) {
        return Component.literal(String.valueOf((char) (0xE000 + index)).repeat(count)).withStyle(ICONS);
    }

    private static void appendCounters(SwordLikeItem item, ItemStack stack, List<Component> list) {
        switch (BuiltInRegistries.ITEM.getKey(item).getPath()) {
            case "frostmourne" -> counter(list, "item.wrathy_armament.frostmourne_charge", SwordsData.getCharge(stack));
            case "blackrazor" -> {
                counter(list, "item.wrathy_armament.frostmourne_charge", SwordsData.getCharge(stack));
                counter(list, "item.wrathy_armament.blackrazor_hungry_timer", SwordsData.getHungryTimer(stack));
            }
            case "half_zatoichi" -> counter(list, "item.wrathy_armament.half_zatoichi_charge", SwordsData.getCharge(stack));
            case "pure_nail" -> counter(list, "item.wrathy_armament.pure_nail_charge", SwordsData.getCharge(stack));
            case "mirror_sword" -> counter(list, "item.wrathy_armament.mirror_sword_charge", String.format(Locale.ROOT, "%.1f", SwordsData.getDamageKeep(stack)));
            case "blade_of_chaos" -> {
                BladeOfChaosEntity.PossibleBehavior[] moves = BladeOfChaosEntity.PossibleBehavior.values();
                counter(list, KEY + "counter.move", Component.translatable("item.wrathy_armament.abilities."
                        + moves[Math.floorMod(SwordsData.getStateIndex(stack), moves.length)].behaviorName));
            }
            case "mistsplitter_reforged" -> {
                String element = SwordsData.getDefenceType(stack);
                if (!element.isEmpty())
                    counter(list, KEY + "counter.element", Component.translatable("item.wrathy_armament.abilities." + element));
                counter(list, KEY + "counter.ward", Component.translatable(SwordsData.isDefenseModeOn(stack) ? "options.on" : "options.off"));
                counter(list, KEY + "counter.rest_power", SwordsData.getRestPower(stack));
            }
        }
    }

    private static void counter(List<Component> list, String label, Object value) {
        list.add(Component.translatable(label).withStyle(ChatFormatting.AQUA)
                .append((value instanceof MutableComponent text ? text : Component.literal(String.valueOf(value))).withStyle(ChatFormatting.WHITE)));
    }

    private static int lighten(int color) {
        return (color >> 1 & 0x7F7F7F) + 0x7F7F7F;
    }
}
