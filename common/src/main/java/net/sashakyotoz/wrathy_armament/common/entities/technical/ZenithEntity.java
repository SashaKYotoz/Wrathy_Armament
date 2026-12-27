package net.sashakyotoz.wrathy_armament.common.entities.technical;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class ZenithEntity extends AbstractArrow {
    private static final EntityDataAccessor<Byte> RETURNING_SPEED = SynchedEntityData.defineId(ZenithEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> INDEX = SynchedEntityData.defineId(ZenithEntity.class, EntityDataSerializers.INT);

    public static final int LIFETIME = 120;
    public static final int RETURN_START = 100;

    public int timer;
    private boolean dealtDamage;
    private final Set<Integer> hitThisLeg = new HashSet<>();

    public ZenithEntity(Level level, LivingEntity livingEntity, int Index) {
        super(WrathyArmamentEntities.ZENITH.get(), livingEntity, level, new ItemStack(WrathyArmamentItems.ZENITH.get()), null);
        this.entityData.set(RETURNING_SPEED, (byte) 4);
        this.entityData.set(INDEX, Index);
        this.setNoGravity(true);
        this.setPierceLevel(Byte.MAX_VALUE);
        timer = LIFETIME;
    }

    public ZenithEntity(EntityType<ZenithEntity> type, Level level) {
        super(type, level);
        timer = LIFETIME;
        this.setNoGravity(true);
        this.setPierceLevel(Byte.MAX_VALUE);
    }

    public int getIndex() {
        return this.entityData.get(INDEX);
    }

    public void tick() {
        if (timer > 0)
            timer--;
        else
            this.discard();
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        Entity entity = this.getOwner();
        int i = this.entityData.get(RETURNING_SPEED);
        if (timer == RETURN_START - 1)
            this.hitThisLeg.clear();
        if (entity != null && timer < RETURN_START) {
            if (!this.isAcceptableReturnOwner()) {
                this.discard();
            } else if (!this.level().isClientSide() && this.reachedOwner(entity)) {
                this.discard();
                return;
            } else {
                this.setNoPhysics(true);
                Vec3 vec3 = entity.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + vec3.y * 0.015D * i, this.getZ());
                if (this.level().isClientSide) {
                    this.yOld = this.getY();
                }
                double d0 = 0.05D * (double) i;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95D).add(vec3.normalize().scale(d0)));
            }
        }
        if (!this.level().isClientSide() && this.isNoPhysics() && !this.isRemoved())
            this.hitAlongPath();
        super.tick();
    }

    private void hitAlongPath() {
        AABB sweep = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(0.3D);
        for (Entity target : this.level().getEntities(this, sweep, this::canHitEntity))
            this.onHitEntity(new EntityHitResult(target));
    }

    private boolean reachedOwner(Entity owner) {
        AABB catchBox = owner.getBoundingBox().inflate(0.5D);
        Vec3 from = this.position();
        Vec3 to = from.add(this.getDeltaMovement());
        return catchBox.contains(from) || catchBox.clip(from, to).isPresent();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity != this.getOwner() && !this.hitThisLeg.contains(entity.getId()) && super.canHitEntity(entity);
    }

    private boolean isAcceptableReturnOwner() {
        Entity entity = this.getOwner();
        return entity != null && entity.isAlive();
    }

    @Nullable
    protected EntityHitResult findHitEntity(Vec3 vec3, Vec3 vec31) {
        return this.dealtDamage || this.isNoPhysics() ? null : super.findHitEntity(vec3, vec31);
    }

    @Override
    protected void onInsideBlock(BlockState state) {
        super.onInsideBlock(state);
        setNoPhysics(!state.is(Blocks.AIR));
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        setNoPhysics(!level().getBlockState(blockHitResult.getBlockPos()).is(Blocks.AIR));
    }

    protected void onHitEntity(EntityHitResult hitResult) {
        Entity entity = hitResult.getEntity();
        float f = 15f + getIndex();
        Entity owner = this.getOwner();
        DamageSource damagesource = this.damageSources().thrown(this, owner == null ? this : owner);
        this.hitThisLeg.add(entity.getId());
        if (entity.hurt(damagesource, f)) {
            if (entity.getType() == EntityType.ENDERMAN) {
                return;
            }
            if (entity instanceof LivingEntity livingEntity) {
                if (owner instanceof LivingEntity)
                    entity.hurt(this.damageSources().magic(), f);
                this.doPostHurtEffects(livingEntity);
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(WrathyArmamentItems.ZENITH.get());
    }

    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.ANVIL_HIT;
    }

    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    protected float getWaterInertia() {
        return 1.1F;
    }

    public boolean shouldRender(double pX, double pY, double pZ) {
        return true;
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RETURNING_SPEED, (byte) 0);
        builder.define(INDEX, 0);
    }
}