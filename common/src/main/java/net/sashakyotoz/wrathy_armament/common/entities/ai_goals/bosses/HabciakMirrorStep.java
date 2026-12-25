package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;
import org.jetbrains.annotations.Nullable;

public class HabciakMirrorStep {
    private static final double[] DISTANCES = {2.5, 1.5, 1};
    private static final int[] ANGLES = {0, 45, -45, 90, -90, 135, -135, 180};

    @Nullable
    public static Vec3 find(Habciak habciak, LivingEntity target) {
        Vec3 behind = Vec3.directionFromRotation(0, target.getYRot()).scale(-1);
        for (double distance : DISTANCES) {
            for (int angle : ANGLES) {
                Vec3 column = target.position().add(behind.yRot(angle * Mth.DEG_TO_RAD).scale(distance));
                Vec3 from = column.add(0, 1, 0);
                BlockHitResult floor = clip(habciak, from, column.subtract(0, 2, 0));
                if (floor.getType() == HitResult.Type.BLOCK && !floor.isInside() && isFree(habciak, target, floor.getLocation()))
                    return floor.getLocation();
            }
        }
        return null;
    }

    public static boolean isFree(Habciak habciak, LivingEntity target, Vec3 spot) {
        if (!habciak.level().noCollision(habciak, habciak.getBoundingBox().move(spot.add(0, 0.01, 0).subtract(habciak.position()))))
            return false;
        return clip(habciak, spot.add(0, habciak.getEyeHeight(), 0), target.getEyePosition()).getType() == HitResult.Type.MISS;
    }

    private static BlockHitResult clip(Habciak habciak, Vec3 from, Vec3 to) {
        return habciak.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, habciak));
    }
}
