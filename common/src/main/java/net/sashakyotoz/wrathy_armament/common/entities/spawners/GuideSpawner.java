package net.sashakyotoz.wrathy_armament.common.entities.spawners;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.entities.alive.Guide;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GuideSpawner implements CustomSpawner {
    private static final int DOOR_RADIUS = 16;
    private int pastTick;

    public GuideSpawner() {
        WrathyArmament.log().debug("Guide's spawner was set up");
    }

    public int tick(ServerLevel pLevel, boolean pSpawnEnemies, boolean pSpawnFriendlies) {
        if (pLevel.getDifficulty() == Difficulty.PEACEFUL)
            return pastTick;
        List<ServerPlayer> players = pLevel.getPlayers(Player::onGround);
        for (ServerPlayer player : players) {
            for (BlockPos pos : findDoors(pLevel, player.getOnPos())) {
                if (this.pastTick < Config.timeToSpawnGuide.get())
                    pastTick++;
                else {
                    Guide guide = WrathyArmamentEntities.THE_GUIDE.get().create(pLevel);
                    BlockPos blockpos1 = pos.relative(player.getDirection().getOpposite(), 1);
                    if (guide != null && pLevel.getBlockState(blockpos1.below()).canOcclude() && pLevel.getBlockState(blockpos1.above()).isAir()) {
                        guide.moveTo(blockpos1, 0.0F, 0.0F);
                        pLevel.addFreshEntity(guide);
                        pastTick = 0;
                        break;
                    }
                }
            }
        }
        return pastTick;
    }

    private static List<BlockPos> findDoors(ServerLevel level, BlockPos center) {
        List<BlockPos> doors = new ArrayList<>();
        BlockPos min = center.offset(-DOOR_RADIUS, -DOOR_RADIUS, -DOOR_RADIUS);
        BlockPos max = center.offset(DOOR_RADIUS, DOOR_RADIUS, DOOR_RADIUS);
        int minSection = Math.max(SectionPos.blockToSectionCoord(min.getY()), level.getMinSection());
        int maxSection = Math.min(SectionPos.blockToSectionCoord(max.getY()), level.getMaxSection() - 1);
        for (int chunkX = SectionPos.blockToSectionCoord(min.getX()); chunkX <= SectionPos.blockToSectionCoord(max.getX()); chunkX++) {
            for (int chunkZ = SectionPos.blockToSectionCoord(min.getZ()); chunkZ <= SectionPos.blockToSectionCoord(max.getZ()); chunkZ++) {
                LevelChunk chunk = level.getChunk(chunkX, chunkZ);
                for (int sectionY = minSection; sectionY <= maxSection; sectionY++) {
                    if (chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY)).maybeHas(state -> state.is(BlockTags.DOORS)))
                        addDoors(chunk, SectionPos.of(chunkX, sectionY, chunkZ), min, max, doors);
                }
            }
        }
        doors.sort(Comparator.<BlockPos>comparingInt(BlockPos::getZ).thenComparingInt(BlockPos::getY).thenComparingInt(BlockPos::getX));
        return doors;
    }

    private static void addDoors(LevelChunk chunk, SectionPos section, BlockPos min, BlockPos max, List<BlockPos> doors) {
        for (BlockPos pos : BlockPos.betweenClosed(
                Math.max(min.getX(), section.minBlockX()), Math.max(min.getY(), section.minBlockY()), Math.max(min.getZ(), section.minBlockZ()),
                Math.min(max.getX(), section.maxBlockX()), Math.min(max.getY(), section.maxBlockY()), Math.min(max.getZ(), section.maxBlockZ()))) {
            if (chunk.getBlockState(pos).is(BlockTags.DOORS))
                doors.add(pos.immutable());
        }
    }
}
