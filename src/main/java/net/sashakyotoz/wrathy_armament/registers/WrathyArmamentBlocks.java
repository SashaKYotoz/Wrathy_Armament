package net.sashakyotoz.wrathy_armament.registers;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.blocks.HandlerStoneBlock;
import net.sashakyotoz.wrathy_armament.common.blocks.ParadiseBlock;
import net.sashakyotoz.wrathy_armament.common.blocks.WorldshardWorkbench;

import java.util.function.Supplier;

public class WrathyArmamentBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(WrathyArmament.MOD_ID);
    public static final DeferredBlock<Block> HANDLER_STONE = registerBlock("handler_stone", () -> new HandlerStoneBlock(BlockBehaviour.Properties.of().pushReaction(PushReaction.IGNORE).emissiveRendering((bs, br, bp) -> bs.getValue(HandlerStoneBlock.SWORD_INDEX) > 0).randomTicks().strength(10f,10f).noLootTable().noOcclusion()));
    public static final DeferredBlock<Block> WORLDSHARD_WORKBENCH = registerBlock("worldshard_workbench", () -> new WorldshardWorkbench(BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL).noOcclusion().strength(15,15)));
    public static final DeferredBlock<Block> PARADISE_BLOCK = registerBlock("paradise_block", () -> new ParadiseBlock(BlockBehaviour.Properties.of().noOcclusion().strength(-1).noCollission().noLootTable()));

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }
    private static <T extends Block> DeferredItem<Item> registerBlockItem(String name, DeferredBlock<T> block) {
        return WrathyArmamentItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}