package net.sashakyotoz.wrathy_armament.common.entities.technical;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;

public class EyeOfCthulhuProjectile extends AbstractArrow implements ItemSupplier {
    private static final EntityDataAccessor<Integer> TIME_TO_BOOM = SynchedEntityData.defineId(EyeOfCthulhuProjectile.class, EntityDataSerializers.INT);

    public EyeOfCthulhuProjectile(EntityType<EyeOfCthulhuProjectile> type, Level level) {
        super(type, level);
    }

    public EyeOfCthulhuProjectile(EntityType<EyeOfCthulhuProjectile> type, LivingEntity entity, Level level) {
        super(type, entity, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TIME_TO_BOOM, 30);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public void tick() {
        super.tick();
        this.entityData.set(TIME_TO_BOOM, this.entityData.get(TIME_TO_BOOM) - 1);
        if (this.entityData.get(TIME_TO_BOOM) < 0) {
            if (this.getOwner() instanceof LivingEntity)
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.5f, Level.ExplosionInteraction.NONE);
            this.discard();
        }
        if (this.inGround)
            this.discard();
        else if (this.tickCount % 2 == 0)
            this.level().addParticle(new ColorableParticleOption("sparkle", 0f, 0.35f, 1f), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
    }

    @Override
    public ItemStack getItem() {
        return Items.GHAST_TEAR.getDefaultInstance();
    }
}
