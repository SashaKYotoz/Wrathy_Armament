package net.sashakyotoz.wrathy_armament.registers;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.ParadiseBlockEntity;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.WorldshardWorkbenchBlockEntity;
import net.sashakyotoz.wrathy_armament.registers.holder.WAHolders;

public class WrathyArmamentBlockEntities {
    public static final WAHolders.BlockEntityTypeHolder<WorldshardWorkbenchBlockEntity> WORLDSHARD_WORKBENCH =
            WARegistryHelper.blockEntity("worldshard_workbench", () ->
                    BlockEntityType.Builder.of(WorldshardWorkbenchBlockEntity::new,
                            WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get()).build(null));
    public static final WAHolders.BlockEntityTypeHolder<ParadiseBlockEntity> PARADISE_BLOCK =
            WARegistryHelper.blockEntity("paradise_block", () ->
                    BlockEntityType.Builder.of(ParadiseBlockEntity::new,
                            WrathyArmamentBlocks.PARADISE_BLOCK.get()).build(null));

    public static void init() {
    }
}
