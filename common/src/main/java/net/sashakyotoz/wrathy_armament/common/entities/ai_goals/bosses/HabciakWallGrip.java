package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;
import org.jetbrains.annotations.Nullable;

public record HabciakWallGrip(Vec3 takeoff, Vec3 position, Vec3 normal) {
    private static final int SEARCH_RAYS = 16;
    private static final double[] CLING_HEIGHTS = {2.6, 2, 1.4};
    private static final double WALL_GAP = 0.02;
    private static final int PATH_STEPS = 8;

    @Nullable
    public static HabciakWallGrip find(Habciak habciak, LivingEntity target, double leapRange, double gripHeight) {
        HabciakWallGrip best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < SEARCH_RAYS; i++) {
            Vec3 direction = Vec3.directionFromRotation(0, i * 360F / SEARCH_RAYS);
            for (double height : CLING_HEIGHTS) {
                HabciakWallGrip grip = along(habciak, direction, height, gripHeight);
                if (grip == null)
                    continue;
                double distance = grip.position.distanceToSqr(habciak.position());
                if (distance < bestDistance && grip.canLeapAt(habciak, target, leapRange)) {
                    best = grip;
                    bestDistance = distance;
                }
                break;
            }
        }
        return best;
    }

    @Nullable
    private static HabciakWallGrip along(Habciak habciak, Vec3 direction, double height, double gripHeight) {
        Vec3 from = habciak.position().add(0, height + gripHeight, 0);
        BlockHitResult hit = clip(habciak, from, from.add(direction.scale(18)));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection().getAxis() == Direction.Axis.Y)
            return null;
        if (!habciak.level().getBlockState(hit.getBlockPos()).isFaceSturdy(habciak.level(), hit.getBlockPos(), hit.getDirection()))
            return null;
        Vec3 normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        Vec3 position = hit.getLocation().subtract(0, gripHeight, 0).add(normal.scale(habciak.getBbWidth() / 2 + WALL_GAP));
        double distance = hit.getLocation().subtract(from).length();
        Vec3 takeoff = habciak.position();
        if (distance > 9) {
            double run = distance - 6;
            if (!((HabciakMoveControl) habciak.getMoveControl()).isPathFree(direction, run))
                return null;
            takeoff = takeoff.add(direction.scale(run));
        }
        return isPathFree(habciak, takeoff, position) ? new HabciakWallGrip(takeoff, position, normal) : null;
    }

    private boolean canLeapAt(Habciak habciak, LivingEntity target, double leapRange) {
        Vec3 offset = target.position().subtract(this.position);
        if (offset.dot(this.normal) < 2 || offset.horizontalDistance() > leapRange)
            return false;
        Vec3 eyes = this.position.add(0, habciak.getEyeHeight(), 0);
        return clip(habciak, eyes, target.getEyePosition()).getType() == HitResult.Type.MISS;
    }

    public static boolean isSolid(Habciak habciak, Vec3 position, Vec3 normal, double gripHeight) {
        Vec3 hand = position.add(0, gripHeight, 0);
        return clip(habciak, hand, hand.subtract(normal.scale(habciak.getBbWidth()))).getType() == HitResult.Type.BLOCK;
    }

    @Nullable
    public static Vec3 landing(Habciak habciak, LivingEntity target, double range, double gap) {
        if (!habciak.hasLineOfSight(target))
            return null;
        Vec3 offset = target.position().subtract(habciak.position()).multiply(1, 0, 1);
        double distance = offset.length();
        if (distance > range)
            return null;
        Vec3 shortened = distance < gap ? Vec3.ZERO : offset.scale((distance - gap) / distance);
        for (Vec3 candidate : new Vec3[]{shortened, offset}) {
            Vec3 above = new Vec3(habciak.getX() + candidate.x, target.getY() + 0.5, habciak.getZ() + candidate.z);
            BlockHitResult ground = clip(habciak, above, above.subtract(0, 8, 0));
            if (ground.getType() == HitResult.Type.BLOCK && isPathFree(habciak, habciak.position(), ground.getLocation().add(0, WALL_GAP, 0)))
                return ground.getLocation();
        }
        return null;
    }

    private static boolean isPathFree(Habciak habciak, Vec3 start, Vec3 end) {
        AABB body = habciak.getBoundingBox().move(start.subtract(habciak.position()));
        for (int step = 1; step <= PATH_STEPS; step++) {
            double along = step / (double) PATH_STEPS;
            Vec3 offset = end.subtract(start).scale(along).add(0, 2 * along * (1 - along), 0);
            if (!habciak.level().noCollision(habciak, body.move(offset)))
                return false;
        }
        return true;
    }

    private static BlockHitResult clip(Habciak habciak, Vec3 from, Vec3 to) {
        return habciak.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, habciak));
    }
}
