package net.sashakyotoz.wrathy_armament.common.entities.technical;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;


public class VanishableEntity extends Entity {
    public int timeToVanish = 0;
    @Nullable
    public LivingEntity owner;

    public VanishableEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    public void setOwner(LivingEntity owner) {
        this.owner = owner;
    }

    public float rotationRelativelyToY() {
        return this.owner != null ? this.owner.getYRot() : 0;
    }

    public Player getNearestPlayer() {
        return OnActionsTrigger.findNearest(this.level(), Player.class, new AABB(this.position(), this.position()).inflate(24), this.position());
    }

    public double getXVector(double yaw) {
        return Math.cos((yaw + 90) * (Math.PI / 180));
    }

    public double getYVector(double xRot) {
        return (xRot * (-0.025)) + 0.25;
    }

    public double getZVector(double yaw) {
        return Math.sin((yaw + 90) * (Math.PI / 180));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        timeToVanish = tag.getInt("timeToVanish");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (timeToVanish > 0)
            tag.putInt("timeToVanish", this.timeToVanish);
    }
}
