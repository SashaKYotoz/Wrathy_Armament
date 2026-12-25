package net.sashakyotoz.wrathy_armament.registers;

import net.lcc.sollib.api.common.registry.holder.ItemHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.sashakyotoz.wrathy_armament.common.items.ItemWithDescription;
import net.sashakyotoz.wrathy_armament.common.items.data.ModRarity;
import net.sashakyotoz.wrathy_armament.common.items.swords.*;
import net.sashakyotoz.wrathy_armament.common.items.tools.LunarVoodooDollItem;

public class WrathyArmamentItems {
    public static final ChatFormatting RED_DESCRIPTION_FORMAT = ChatFormatting.DARK_RED;
    public static final ChatFormatting TITLE_FORMAT = ChatFormatting.GRAY;
    public static final ChatFormatting AQUA_TITLE_FORMAT = ChatFormatting.DARK_AQUA;
    public static final ChatFormatting DARK_GREY_TITLE_FORMAT = ChatFormatting.DARK_GRAY;
    public static final ChatFormatting PURPLE_TITLE_FORMAT = ChatFormatting.DARK_PURPLE;
    public static final ChatFormatting GOLD_TITLE_FORMAT = ChatFormatting.GOLD;


    public static final ItemHolder PHANTOM_LANCER = WARegistryHelper.item("phantom_lancer", () -> new PhantomLancer(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(2400).fireResistant()));
    public static final ItemHolder ZENITH = WARegistryHelper.item("zenith", () -> new Zenith(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder JOHANNES_SWORD = WARegistryHelper.item("johannes_sword", () -> new JohannesSword(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder MASTER_SWORD = WARegistryHelper.item("master_sword", () -> new MasterSword(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder BLADE_OF_CHAOS = WARegistryHelper.item("blade_of_chaos", () -> new BladeOfChaos(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder FROSTMOURNE = WARegistryHelper.item("frostmourne", () -> new Frostmourne(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder MURASAMA = WARegistryHelper.item("murasama", () -> new Murasama(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder MISTSPLITTER_REFORGED = WARegistryHelper.item("mistsplitter_reforged", () -> new MistsplitterReforged(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder HALF_ZATOICHI = WARegistryHelper.item("half_zatoichi", () -> new HalfZatoichi(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder MIRROR_SWORD = WARegistryHelper.item("mirror_sword", () -> new MirrorSword(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder BLACKRAZOR = WARegistryHelper.item("blackrazor", () -> new Blackrazor(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));
    public static final ItemHolder PURE_NAIL = WARegistryHelper.item("pure_nail", () -> new PureNail(new Item.Properties().rarity(ModRarity.LEGENDARY).stacksTo(1).durability(3200).fireResistant()));

    public static final ItemHolder COPPER_SWORD = WARegistryHelper.item("copper_sword", () -> new ItemWithDescription(new Item.Properties().stacksTo(1), "item.wrathy_armament.material"));
    public static final ItemHolder MEOWMERE = WARegistryHelper.item("meowmere", () -> new ItemWithDescription(new Item.Properties().stacksTo(1), "item.wrathy_armament.material"));
    public static final ItemHolder CRACKED_NAIL = WARegistryHelper.item("cracked_nail", () -> new ItemWithDescription(new Item.Properties().stacksTo(1), "item.wrathy_armament.material"));
    public static final ItemHolder MYTHRIL_INGOT = WARegistryHelper.item("mythril_ingot", () -> new ItemWithDescription(new Item.Properties(), "item.wrathy_armament.material"));
    public static final ItemHolder SHARD_OF_CLEAR_MYTHRIL = WARegistryHelper.item("shard_of_clear_mythril", () -> new ItemWithDescription(new Item.Properties(), "item.wrathy_armament.material"));
    public static final ItemHolder SHARD_OF_ORICHALCUM = WARegistryHelper.item("shard_of_orichalcum", () -> new ItemWithDescription(new Item.Properties(), "item.wrathy_armament.material"));
    public static final ItemHolder SHARD_OF_MECHANVIL = WARegistryHelper.item("shard_of_mechanvil", () -> new ItemWithDescription(new Item.Properties(), "item.wrathy_armament.material"));
    public static final ItemHolder SHARD_OF_NETHERNESS = WARegistryHelper.item("shard_of_netherness", () -> new ItemWithDescription(new Item.Properties(), "item.wrathy_armament.material"));

    public static final ItemHolder MERIDIA_BEACON = WARegistryHelper.item("meridia_beacon", () -> new ItemWithDescription(new Item.Properties(), "item.wrathy_armament.action_item"));

    public static final ItemHolder LUNAR_VOODOO_DOLL = WARegistryHelper.item("lunar_voodoo_doll", () -> new LunarVoodooDollItem(new Item.Properties(), "item.wrathy_armament.action_item"));

    public static void init() {
    }
}
