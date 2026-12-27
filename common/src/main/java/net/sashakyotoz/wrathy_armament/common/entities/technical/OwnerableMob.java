package net.sashakyotoz.wrathy_armament.common.entities.technical;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;


public class OwnerableMob extends PathfinderMob implements Enemy {
    private LivingEntity owner;
    private boolean haveToFindOwner = false;

    public OwnerableMob(EntityType<? extends OwnerableMob> type, Level level) {
        super(type, level);
    }

    public LivingEntity getOwner() {
        return this.owner;
    }

    public boolean isHaveToFindOwner() {
        return this.haveToFindOwner;
    }

    public void setHaveToFindOwner(boolean b) {
        this.haveToFindOwner = b;
    }

    public void setOwner(LivingEntity entity) {
        this.owner = entity;
    }

    public Player getNearestPlayer() {
        return OnActionsTrigger.findNearest(this.level(), Player.class, new AABB(this.position(), this.position()).inflate(24), this.position());
    }
}