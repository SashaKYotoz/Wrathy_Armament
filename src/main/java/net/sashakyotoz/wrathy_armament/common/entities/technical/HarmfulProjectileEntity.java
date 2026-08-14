package net.sashakyotoz.wrathy_armament.common.entities.technical;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

import java.util.List;

public class HarmfulProjectileEntity extends VanishableEntity {
    private static final EntityDataAccessor<String> PROJECTILE_TYPE = SynchedEntityData.defineId(HarmfulProjectileEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DAMAGE = SynchedEntityData.defineId(HarmfulProjectileEntity.class, EntityDataSerializers.INT);
    private Vec3 vec3 = null;
    public static final EntityDimensions LARGE_SIZE = EntityDimensions.fixed(2.5F, 2.5F);
    public static final EntityDimensions HUGE_SIZE = EntityDimensions.fixed(3F, 3F);

    public HarmfulProjectileEntity(EntityType<?> type, Level level, int damage, String s) {
        super(type, level);
        this.entityData.set(DAMAGE, damage);
        this.setProjectileType(s);
        this.setNoGravity(s.equals("huge_sword"));
        if (s.equals("vertical_circle")) {
            this.noPhysics = true;
            this.vec3 = new Vec3(this.level().random.nextInt(-1, 2), 0.25f, this.level().random.nextInt(-1, 2));
        }
    }

    public HarmfulProjectileEntity(EntityType<HarmfulProjectileEntity> type, Level level) {
        super(type, level);
    }

    public String getProjectileType() {
        return this.entityData.get(PROJECTILE_TYPE);
    }

    public void setProjectileType(String s) {
        this.entityData.set(PROJECTILE_TYPE, s);
    }

    private int getDamage() {
        return this.entityData.get(DAMAGE);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PROJECTILE_TYPE, "dagger");
        this.entityData.define(DAMAGE, 5);
    }

    private void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            this.onHitEntity((EntityHitResult) result);
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, result.getLocation(), GameEvent.Context.of(this, null));
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        String type = this.getProjectileType();
        if (type.equals("huge_sword")) return LARGE_SIZE;
        if (type.equals("shield_dash")) return HUGE_SIZE;
        return super.getDimensions(pose);
    }

    private void onHitEntity(EntityHitResult hitResult) {
        Entity entity = hitResult.getEntity();
        if (entity instanceof LivingEntity livingEntity && this.owner != null) {
            livingEntity.hurt(this.owner.damageSources().mobAttack(this.owner), this.getDamage());
            if (this.getProjectileType().equals("shield_dash")) {
                livingEntity.setDeltaMovement(this.getXVector(this.getYRot()), this.getYVector(this.getXRot()) + 0.25f, this.getZVector(this.getYRot()));
                if (!this.level().isClientSide()) {
                    this.level().explode(this, this.getX(), this.getY(), this.getZ(), 4, Level.ExplosionInteraction.NONE);
                }
            }
            this.discard();
        }
    }

    private boolean canHitEntity(Entity entity) {
        return entity.canBeHitByProjectile() || (this.owner != null && this.owner != entity);
    }

    private void explode() {
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.5f, Level.ExplosionInteraction.NONE);
        if (this.owner != null) {
            OnActionsTrigger.addParticlesWithDelay(WrathyArmamentMiscRegistries.BEAM_SPARKLES.get(),
                    this.level(),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    2,
                    20);
        }
        this.discard();
    }

    private int getMaxLife(String type) {
        return switch (type) {
            case "axe" -> 80;
            case "dagger", "knight_dagger" -> 100;
            case "knight_axe" -> 90;
            case "huge_sword" -> 200;
            case "shield_dash" -> 30;
            case "vertical_circle" -> 50;
            default -> 20;
        };
    }

    @Override
    public void baseTick() {
        super.baseTick();
        this.timeToVanish++;

        String type = this.getProjectileType();

        if (this.timeToVanish >= getMaxLife(type)) {
            if (type.equals("vertical_circle")) {
                this.explode();
            } else {
                this.discard();
            }
            return;
        }

        if (this.timeToVanish > 15) {
            this.refreshDimensions();
            this.move(MoverType.SELF, this.getDeltaMovement());

            if (this.owner == null) {
                if (type.equals("dagger") || type.equals("axe") || type.equals("shield_dash")) {
                    this.owner = this.getNearestPlayer();
                } else if (type.equals("knight_dagger") || type.equals("knight_axe")) {
                    this.owner = this.getNearestKnight();
                }
            }

            if (this.tickCount % 5 == 0) {
                Vec3 moveVec = this.getDeltaMovement();
                this.level().addParticle(ParticleTypes.CRIT, this.getX() - moveVec.x, this.getY() - moveVec.y + 0.5D, this.getZ() - moveVec.z, 0.0D, 0.0D, 0.0D);
            }

            if (type.equals("huge_sword")) {
                List<Player> players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(0.75D));
                for (Player player : players) {
                    if (player.distanceToSqr(this) <= 0.5625D) {
                        if (this.owner != null) {
                            player.hurt(this.owner.damageSources().mobAttack(this.owner), this.getDamage());
                        }
                    }
                }
            }

            HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            boolean hitPortal = false;

            if (hitresult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockpos = ((BlockHitResult) hitresult).getBlockPos();
                BlockState blockstate = this.level().getBlockState(blockpos);

                if (type.equals("vertical_circle")) {
                    this.explode();
                }

                if (blockstate.is(Blocks.NETHER_PORTAL)) {
                    this.handleInsidePortal(blockpos);
                    hitPortal = true;
                } else if (blockstate.is(Blocks.END_GATEWAY)) {
                    BlockEntity blockentity = this.level().getBlockEntity(blockpos);
                    if (blockentity instanceof TheEndGatewayBlockEntity gateway && TheEndGatewayBlockEntity.canEntityTeleport(this)) {
                        TheEndGatewayBlockEntity.teleportEntity(this.level(), blockpos, blockstate, this, gateway);
                    }
                    hitPortal = true;
                } else {
                    this.discard();
                }
            }

            if (hitresult.getType() != HitResult.Type.MISS && !hitPortal) this.onHit(hitresult);

            switch (type) {
                case "axe", "knight_axe" -> {
                    if (this.vec3 == null && this.owner != null) {
                        this.vec3 = new Vec3(this.getXVector(this.owner.getYRot()), -0.16D, this.getZVector(this.owner.getYRot()));
                    }
                    if (this.vec3 != null) {
                        this.setDeltaMovement(this.vec3);
                    }
                }
                case "shield_dash" -> {
                    if (this.vec3 == null && this.owner != null) {
                        this.vec3 = new Vec3(this.getXVector(this.owner.getYRot()), 0, this.getZVector(this.owner.getYRot()));
                    }
                    if (this.vec3 != null) {
                        this.setDeltaMovement(this.vec3);
                        if (this.tickCount % 10 == 0 && this.level() instanceof ServerLevel level) {
                            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 3, this.getXVector(-this.getYRot()), this.getYVector(this.getXRot()), this.getZVector(-this.getYRot()), 1.5f);
                        }
                    }
                }
                case "dagger", "knight_dagger" -> {
                    if (this.vec3 == null && this.owner != null) {
                        this.vec3 = new Vec3(this.getXVector(this.owner.getYRot()), 0f, this.getZVector(this.owner.getYRot()));
                    }
                    if (this.vec3 != null) {
                        this.setDeltaMovement(this.vec3);
                    }
                }
                case "huge_sword" -> this.setDeltaMovement(0, 0.15, 0);
                case "vertical_circle" -> {
                    if (this.tickCount % 2 == 0) {
                        this.addDeltaMovement(new Vec3(0, -0.04f, 0));
                        this.level().addParticle(WrathyArmamentMiscRegistries.BEAM_SPARKLES.get(), this.getX(), this.getY(), this.getZ(), 0, 0.25f, 0);
                    }
                }
            }
        }
    }

    public JohannesKnight getNearestKnight() {
        List<JohannesKnight> knights = this.level().getEntitiesOfClass(JohannesKnight.class, this.getBoundingBox().inflate(24.0D));
        if (knights.isEmpty()) return null;

        JohannesKnight nearest = knights.get(0);
        double minDist = nearest.distanceToSqr(this);

        for (int i = 1; i < knights.size(); i++) {
            JohannesKnight k = knights.get(i);
            double dist = k.distanceToSqr(this);
            if (dist < minDist) {
                minDist = dist;
                nearest = k;
            }
        }
        return nearest;
    }
}