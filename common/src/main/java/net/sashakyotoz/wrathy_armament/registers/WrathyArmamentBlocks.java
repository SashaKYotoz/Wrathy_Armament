package net.sashakyotoz.wrathy_armament.registers;

import net.lcc.sollib.api.common.registry.holder.BlockHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.sashakyotoz.wrathy_armament.common.blocks.HandlerStoneBlock;
import net.sashakyotoz.wrathy_armament.common.blocks.ParadiseBlock;
import net.sashakyotoz.wrathy_armament.common.blocks.WorldshardWorkbench;

public class WrathyArmamentBlocks {
    public static final BlockHolder HANDLER_STONE = WARegistryHelper.blockWithItem("handler_stone", () -> new HandlerStoneBlock(BlockBehaviour.Properties.of().pushReaction(PushReaction.IGNORE).emissiveRendering((bs, br, bp) -> bs.getValue(HandlerStoneBlock.SWORD_INDEX) > 0).lightLevel(bs -> bs.getValue(HandlerStoneBlock.SWORD_INDEX) > 0 ? 8 : 0).randomTicks().strength(10f,10f).noLootTable().noOcclusion()));
    public static final BlockHolder WORLDSHARD_WORKBENCH = WARegistryHelper.blockWithItem("worldshard_workbench", () -> new WorldshardWorkbench(BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL).noOcclusion().strength(15,15)));
    public static final BlockHolder PARADISE_BLOCK = WARegistryHelper.blockWithItem("paradise_block", () -> new ParadiseBlock(BlockBehaviour.Properties.of().noOcclusion().strength(-1).noCollission().noLootTable()));

    public static void init() {
    }
}