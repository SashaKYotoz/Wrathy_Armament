package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;

public class HabciakMoveControl extends MoveControl {
    private final Habciak habciak;
    private Vec3 glide = Vec3.ZERO;

    public HabciakMoveControl(Habciak habciak) {
        super(habciak);
        this.habciak = habciak;
    }

    public void glide(Vec3 blocksPerTick) {
        this.glide = blocksPerTick;
    }

    @Override
    public void tick() {
        double speed = this.glide.horizontalDistance();
        if (speed < 1.0E-3) {
            this.habciak.setXxa(0);
            super.tick();
            return;
        }
        float yaw = this.habciak.getYRot() * Mth.DEG_TO_RAD;
        double x = this.glide.x / speed;
        double z = this.glide.z / speed;
        this.habciak.setSpeed((float) (speed * 0.463));
        this.habciak.setZza((float) (z * Mth.cos(yaw) - x * Mth.sin(yaw)));
        this.habciak.setXxa((float) (x * Mth.cos(yaw) + z * Mth.sin(yaw)));
        this.operation = Operation.WAIT;
        this.glide = Vec3.ZERO;
    }

    public boolean canMoveBy(Vec3 offset) {
        AABB moved = this.habciak.getBoundingBox().move(offset);
        boolean free = this.habciak.level().noCollision(this.habciak, moved.move(0, this.habciak.maxUpStep(), 0));
        return free && !this.habciak.level().noCollision(this.habciak, moved.expandTowards(0, -2.5, 0));
    }

    public boolean isPathFree(Vec3 direction, double distance) {
        for (double step = 1; step <= distance; step++) {
            if (!this.canMoveBy(direction.scale(step)))
                return false;
        }
        return true;
    }
}
