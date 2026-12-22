package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentTags;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class KeeperStructures {
    private static final int SEARCH_RADIUS = 96;
    private static final Map<ServerLevel, Map<ChunkPos, Optional<BlockPos>>> nearestByCell = new HashMap<>();

    public static @Nullable BlockPos findNearest(ServerLevel level, BlockPos pos) {
        int spacing = getSharedSpacing(level);
        if (spacing <= 0)
            return search(level, pos);
        ChunkPos cell = new ChunkPos(Math.floorDiv(SectionPos.blockToSectionCoord(pos.getX()), spacing), Math.floorDiv(SectionPos.blockToSectionCoord(pos.getZ()), spacing));
        Map<ChunkPos, Optional<BlockPos>> cells = nearestByCell.computeIfAbsent(level, key -> new HashMap<>());
        Optional<BlockPos> nearest = cells.get(cell);
        if (nearest == null) {
            nearest = Optional.ofNullable(search(level, pos));
            cells.put(cell, nearest);
        }
        return nearest.orElse(null);
    }

    public static void clear() {
        nearestByCell.clear();
    }

    private static @Nullable BlockPos search(ServerLevel level, BlockPos pos) {
        return level.findNearestMapStructure(WrathyArmamentTags.Structures.VISIBLE_FOR_MASTER_SWORD, pos, SEARCH_RADIUS, false);
    }

    private static int getSharedSpacing(ServerLevel level) {
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        Set<StructurePlacement> placements = new HashSet<>();
        level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(WrathyArmamentTags.Structures.VISIBLE_FOR_MASTER_SWORD)
                .ifPresent(structures -> structures.forEach(structure -> placements.addAll(state.getPlacementsForStructure(structure))));
        return placements.size() == 1 && placements.iterator().next() instanceof RandomSpreadStructurePlacement placement ? placement.spacing() : 0;
    }
}
