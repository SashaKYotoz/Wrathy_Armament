package net.sashakyotoz.wrathy_armament.common.entities.technical;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.Level;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;

import java.util.List;


public class EyeOfCthulhuProjectile extends AbstractArrow implements ItemSupplier {
    private static final EntityDataAccessor<Integer> TIME_TO_BOOM = SynchedEntityData.defineId(EyeOfCthulhuProjectile.class, EntityDataSerializers.INT);

    public EyeOfCthulhuProjectile(EntityType<EyeOfCthulhuProjectile> type, Level level) {
        super(type, level);
    }

    public EyeOfCthulhuProjectile(EntityType<EyeOfCthulhuProjectile> type, LivingEntity entity, Level level) {
        super(type, level);
        this.setOwner(entity);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TIME_TO_BOOM, 30);
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public void tick() {
        super.tick();
        this.entityData.set(TIME_TO_BOOM, this.entityData.get(TIME_TO_BOOM) - 1);
        if (this.entityData.get(TIME_TO_BOOM) < 0) {
            if (this.getOwner() instanceof LivingEntity entity) {
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.5f, Level.ExplosionInteraction.NONE);
                FireworkRocketEntity firework = new FireworkRocketEntity(this.level(), getFirework(), entity);
                firework.moveTo(this.getOnPos().getCenter());
                this.level().addFreshEntity(firework);
            }
            this.discard();
        }
        if (this.inGround)
            this.discard();
        else if (this.tickCount % 2 == 0)
            this.level().addParticle(new ColorableParticleOption("sparkle", 0f, 0.35f, 1f), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
    }

    public static ItemStack getFirework() {
        ItemStack stack = Items.FIREWORK_ROCKET.getDefaultInstance();
        Fireworks fireworks = new Fireworks(-2,
                List.of(new FireworkExplosion(
                        FireworkExplosion.Shape.BURST,
                        IntList.of(6085589),
                        IntList.of(6724056),
                        true,
                        true
                )));
        stack.set(DataComponents.FIREWORKS, fireworks);
        return stack;
    }

    @Override
    public ItemStack getItem() {
        return Items.GHAST_TEAR.getDefaultInstance();
    }
}
