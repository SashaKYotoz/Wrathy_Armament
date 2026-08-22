package net.sashakyotoz.wrathy_armament.common.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.ParadiseBlockEntity;
import org.jetbrains.annotations.Nullable;

public class ParadiseBlock extends BaseEntityBlock {
    public static final MapCodec<ParadiseBlock> CODEC = simpleCodec(ParadiseBlock::new);
    public ParadiseBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new ParadiseBlockEntity(pPos,pState);
    }

    @Override
    public void attack(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer) {
        super.attack(pState, pLevel, pPos, pPlayer);
        if (!pLevel.isClientSide())
            pLevel.setBlock(pPos,pLevel.getBlockState(pPos.below()),3);
    }
}