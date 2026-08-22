package net.sashakyotoz.wrathy_armament.registers;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.ParadiseBlockEntity;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.WorldshardWorkbenchBlockEntity;

public class WrathyArmamentBlockEntities {
    public static final net.neoforged.neoforge.registries.DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            net.neoforged.neoforge.registries.DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WrathyArmament.MOD_ID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorldshardWorkbenchBlockEntity>> WORLDSHARD_WORKBENCH =
            BLOCK_ENTITIES.register("worldshard_workbench", () ->
                    BlockEntityType.Builder.of(WorldshardWorkbenchBlockEntity::new,
                            WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParadiseBlockEntity>> PARADISE_BLOCK =
            BLOCK_ENTITIES.register("paradise_block", () ->
                    BlockEntityType.Builder.of(ParadiseBlockEntity::new,
                            WrathyArmamentBlocks.PARADISE_BLOCK.get()).build(null));
}