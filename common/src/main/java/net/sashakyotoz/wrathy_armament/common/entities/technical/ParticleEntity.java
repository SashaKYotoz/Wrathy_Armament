package net.sashakyotoz.wrathy_armament.common.entities.technical;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.alive.LichMyrmidon;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;


public class ParticleEntity extends VanishableEntity {
    private static final EntityDataAccessor<Boolean> TO_MODIFY_SIZE = SynchedEntityData.defineId(ParticleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TURN_PARTICLE = SynchedEntityData.defineId(ParticleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ID_OF_COLOR = SynchedEntityData.defineId(ParticleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(ParticleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> PARTICLE_TYPE = SynchedEntityData.defineId(ParticleEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<ParticleOptions> TAIL_PARTICLE = SynchedEntityData.defineId(ParticleEntity.class, EntityDataSerializers.PARTICLE);

    public static final String PLAYER_RAIN = "rain";
    public static final String LICH_RAIN = "lich_rain";

    private LichKing lich;

    public ParticleEntity(EntityType<?> type, Level level, float size, boolean modifySize, boolean turnParticle, int idOfColor, ParticleOptions particleOptions, String particleType) {
        super(type, level);
        this.setStandardSize(size);
        this.setToModifySize(modifySize);
        this.setToTurnParticle(turnParticle);
        this.setTailParticle(particleOptions);
        this.setParticleType(particleType);
        this.entityData.set(ID_OF_COLOR, idOfColor);
        this.noPhysics = true;
    }

    public ParticleEntity(EntityType<ParticleEntity> type, Level level) {
        super(type, level);
        this.setStandardSize(1);
        this.entityData.set(ID_OF_COLOR, 3);
        this.setToModifySize(true);
        this.setParticleType(PLAYER_RAIN);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TO_MODIFY_SIZE, false);
        this.entityData.define(TURN_PARTICLE, false);
        this.entityData.define(SIZE, 1f);
        this.entityData.define(PARTICLE_TYPE, PLAYER_RAIN);
        this.entityData.define(TAIL_PARTICLE, ParticleTypes.ASH);
        this.entityData.define(ID_OF_COLOR, 0);
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    public String getParticleType() {
        return this.entityData.get(PARTICLE_TYPE);
    }

    public boolean toModifySize() {
        return this.entityData.get(TO_MODIFY_SIZE);
    }

    public boolean toTurnParticle() {
        return this.entityData.get(TURN_PARTICLE);
    }

    private ParticleOptions tailParticle() {
        return this.entityData.get(TAIL_PARTICLE);
    }

    private void setToModifySize(boolean b) {
        this.entityData.set(TO_MODIFY_SIZE, b);
    }

    private void setToTurnParticle(boolean b) {
        this.entityData.set(TURN_PARTICLE, b);
    }

    private void setParticleType(String s) {
        this.entityData.set(PARTICLE_TYPE, s);
    }

    private void setStandardSize(float size) {
        this.entityData.set(SIZE, size);
    }

    private void setTailParticle(ParticleOptions particle) {
        this.entityData.set(TAIL_PARTICLE, particle);
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (toModifySize() && this.getSize() < 3)
            this.setStandardSize(this.getSize() + 0.1f);
        if (this.timeToVanish < 100)
            this.timeToVanish++;
        else
            this.discard();
        if (this.level() instanceof ServerLevel level) {
            if (this.getParticleType().equals(PLAYER_RAIN) && this.owner != null)
                this.rainAround(level, this.owner, 60, 5);
            else if (this.getParticleType().equals(LICH_RAIN) && this.lich != null)
                this.rainAround(level, this.lich, 160, 6);
        }
        if (toTurnParticle() && this.owner == null) {
            this.owner = getNearestPlayer();
        }
        if (this.getParticleType().equals(LICH_RAIN) && this.lich == null) {
            this.lich = getNearestLich();
        }
    }

    private void rainAround(ServerLevel level, LivingEntity caster, int frozenTicks, float damage) {
        level.sendParticles(this.tailParticle(), this.getX() + getXVector(this.getYRot()), this.getY() - 1, this.getZ() + getZVector(this.getYRot()), 21, 1 + getXVector(this.getYRot()), -1, 1 + getZVector(this.getYRot()), 1);
        if (this.tickCount % 10 != 0)
            return;
        this.setDeltaMovement(new Vec3(this.getXVector(caster.getYRot()) * 4, this.getYVector(caster.getXRot()), this.getZVector(caster.getYRot()) * 4));
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (caster == this.lich)
            this.hasImpulse = true;
        for (LivingEntity target : OnActionsTrigger.findEntitiesAround(level, LivingEntity.class, this.position().subtract(0, 1, 0), 5)) {
            if (target != caster && !(caster == this.lich && target instanceof LichMyrmidon)) {
                target.setTicksFrozen(frozenTicks);
                target.hurt(this.damageSources().magic(), damage);
            }
        }
    }

    private LichKing getNearestLich() {
        return OnActionsTrigger.findNearest(this.level(), LichKing.class, new AABB(this.position(), this.position()).inflate(16), this.position());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setStandardSize(tag.getFloat("actualSize"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("actualSize", this.getSize());
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void push(double x, double y, double z) {
    }
}