package net.sashakyotoz.wrathy_armament.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;

import java.util.ArrayList;
import java.util.List;

public class HandlerStoneBlock extends Block {
    public static final IntegerProperty SWORD_INDEX = IntegerProperty.create("sword_index", 0, 5);
    public static final BooleanProperty CONTAINS_KEEPER = BooleanProperty.create("contains_keeper");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final int AWAKENING_EVENT = 0;
    private static final int COLLAPSE_SOUND_INTERVAL = 5;
    private static final float[] COLLAPSE_PITCHES = {2, 1.5f, 1};
    private static final VoxelShape BASE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private final VoxelShape SWORD_SHAPE = Shapes.or(BASE, new VoxelShape[]{box(4.0, 6.0, 4.0, 12.0, 16.0, 12.0)});

    public HandlerStoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SWORD_INDEX, 0).setValue(CONTAINS_KEEPER, false));
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return state.getValue(SWORD_INDEX) > 0 ? 8 : 0;
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return state.getValue(SWORD_INDEX) > 0 ? SWORD_SHAPE : BASE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
        builder.add(SWORD_INDEX);
        builder.add(CONTAINS_KEEPER);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource source) {
        if (state.getValue(CONTAINS_KEEPER) && source.nextBoolean())
            OnActionsTrigger.addParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(pos.below())), level, pos.getX(), pos.getY() + 0.5f, pos.getZ(), 2);
        super.randomTick(state, level, pos, source);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
        if (state.getValue(CONTAINS_KEEPER) && level.getBlockState(pos.above()).isAir()) {
            int swordIndex = state.getValue(SWORD_INDEX);
            switch (swordIndex) {
                case 1 -> releaseSword(player, level, pos, WrathyArmamentItems.MASTER_SWORD.get().getDefaultInstance(), 18, 20);
                case 2 -> summonKeeper(level, WrathyArmamentEntities.LICH_KING.get(), pos.above().getCenter());
                case 3 -> summonKeeper(level, WrathyArmamentEntities.JOHANNES_KNIGHT.get(), pos.getCenter());
                case 4 -> summonKeeper(level, WrathyArmamentEntities.HABCIAK.get(), pos.getCenter());
                case 5 -> releaseSword(player, level, pos, WrathyArmamentItems.BLACKRAZOR.get().getDefaultInstance(), 16, 8);
            }
            if (!level.isClientSide())
                level.blockEvent(pos, this, AWAKENING_EVENT, swordIndex);
            level.setBlock(pos, this.defaultBlockState().setValue(SWORD_INDEX, 0), 3);
            level.setBlock(pos, this.defaultBlockState().setValue(CONTAINS_KEEPER, false), 3);
        }
        return super.use(state, level, pos, player, hand, result);
    }

    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int swordIndex) {
        if (id != AWAKENING_EVENT)
            return super.triggerEvent(state, level, pos, id, swordIndex);
        if (level.isClientSide()) {
            switch (swordIndex) {
                case 1 -> {
                    OnClientActionsTrigger.shakeCamera(pos.getCenter(), 100);
                    waveFlaming(level, pos, 20);
                }
                case 2, 3 -> waveFlaming(level, pos, 0);
                case 4 -> {
                    OnClientActionsTrigger.shakeCamera(pos.getCenter(), 80);
                    waveFlaming(level, pos, 0);
                    waveFlaming(level, pos, 20);
                }
                case 5 -> OnClientActionsTrigger.shakeCamera(pos.getCenter(), 100);
            }
        }
        return true;
    }

    private void releaseSword(Player player, Level level, BlockPos pos, ItemStack stack, int radius, int yOffset) {
        player.getCooldowns().addCooldown(stack.getItem(), 200);
        player.spawnAtLocation(stack);
        provokeCollapse(level, pos, radius, yOffset);
    }

    private void summonKeeper(Level level, EntityType<? extends Mob> type, Vec3 position) {
        if (level instanceof ServerLevel serverLevel)
            OnActionsTrigger.queueServerWork(30, () -> {
                Mob keeper = type.create(serverLevel);
                if (keeper != null) {
                    keeper.moveTo(position.offsetRandom(RandomSource.create(), 3));
                    serverLevel.addFreshEntity(keeper);
                }
            });
    }

    public static void provokeCollapse(Level level, BlockPos pos, int radius, int yOffset) {
        List<BlockPos> blocks = new ArrayList<>();
        for (int y = -radius + yOffset; y < radius - yOffset / 3; y++) {
            for (int x = -radius; x < radius; x++) {
                for (int z = -radius; z < radius; z++) {
                    blocks.add(pos.offset(x, y, z));
                }
            }
        }
        if (level instanceof ServerLevel serverLevel) {
            for (int i = 0; i < COLLAPSE_PITCHES.length; i++) {
                float pitch = COLLAPSE_PITCHES[i];
                OnActionsTrigger.queueServerWork(COLLAPSE_SOUND_INTERVAL * i, () -> serverLevel.playSound(null, pos, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 2, pitch));
            }
            OnActionsTrigger.queueServerWork(10, () -> blocks.forEach(block -> dropBlock(serverLevel, block)));
        }
    }

    private static void dropBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.canOcclude() && level.random.nextFloat() <= 0.65)
            FallingBlockEntity.fall(level, pos, state);
    }

    private void waveFlaming(Level level, BlockPos pos, int delay) {
        for (int i = 0; i < 3; i++) {
            int finalI = i;
            OnActionsTrigger.queueWork(level, delay + 20 + 10 * i, () -> OnActionsTrigger.addParticles(ParticleTypes.END_ROD, level, pos.getX(), pos.getY(), pos.getZ(), 2 * finalI));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirrorIn) {
        return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
    }
}