package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.common.entities.technical.HarmfulProjectileEntity;
import net.sashakyotoz.wrathy_armament.common.compat.WACompatHooks;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;
import net.sashakyotoz.wrathy_armament.utils.KeeperStructures;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MasterSword extends SwordLikeItem {
    public static final int RECALL_DELAY = 20;
    public static final int CIRCULAR_SPIN_TICKS = 8;
    public static final int[] CIRCULAR_SPIN_STARTS = {0};

    public MasterSword(Properties properties) {
        super(properties, 13.5, -2.4);
    }

    @Override
    public void leftClickAttack(Player player, ItemStack stack) {
        if (player.isCrouching()){
            OnActionsTrigger.walkBeam(player.level(), player, 8, pos1 -> {
                player.level().addParticle(new ColorableParticleOption("wisp", 0.5f, 0.5f, 1f), pos1.getX(), pos1.getY() + 0.5f, pos1.getZ(),
                        OnActionsTrigger.getXVector(2, player.getYRot()),
                        OnActionsTrigger.getYVector(1, player.getXRot()),
                        OnActionsTrigger.getZVector(2, player.getYRot()));
                final Vec3 center = new Vec3(pos1.getX(), pos1.getY(), pos1.getZ());
                List<LivingEntity> entityList = OnActionsTrigger.findEntitiesAround(player.level(), LivingEntity.class, center, 3d);
                for (LivingEntity entity : entityList) {
                    if (entity != player) {
                        entity.hurt(player.damageSources().mobAttack(player), 5 + getCurrentSparkles(stack));
                        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20, 0));
                        break;
                    }
                }
            });
        }
    }

    @Override
    public void rightClick(Player player, ItemStack stack) {
        OnActionsTrigger.addParticles(ParticleTypes.END_ROD, player.level(), player.getX(), player.getY(), player.getZ(), 4);
        CompoundTag tag = stack.getOrCreateTag();
        playAnimAndEffects(player.level(), player, "right_handed_circular_swing", WrathyArmamentSounds.LIGHT_SWING.get(), null, true);
        if (player.level().isClientSide()) {
            if (OnActionsTrigger.isPlayerAnimatorIn() && Config.compatPlayerAnimatorAbilities.get() && !WACompatHooks.isCompatAnimating(player))
                OnClientActionsTrigger.playCameraSpins(player, CIRCULAR_SPIN_STARTS, CIRCULAR_SPIN_TICKS, 360.0F, 0.0F, true);
        } else {
            OnActionsTrigger.queueServerWork(RECALL_DELAY, () -> {
                if (tag.getDouble("playerX") != 0 && tag.getDouble("playerZ") != 0)
                    player.teleportTo(tag.getDouble("playerX"), tag.getDouble("playerY"), tag.getDouble("playerZ"));
            });
        }
        player.getCooldowns().addCooldown(stack.getItem(), 20);
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        if (!player.getCooldowns().isOnCooldown(stack.getItem())) {
            if (player.level() instanceof ServerLevel level) {
                HarmfulProjectileEntity entity = new HarmfulProjectileEntity(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), level, 7 + getCurrentSparkles(stack), "shield_dash");
                entity.moveTo(player.getX() + OnActionsTrigger.getXVector(0.5f, player.getYRot()), player.getY() + 0.25f, player.getZ() + OnActionsTrigger.getZVector(0.5f, player.getYRot()));
                entity.setOwner(player);
                level.addFreshEntity(entity);
            }
            playAnimAndEffects(player.level(), player, "right_handed_wind_swing", SoundEvents.BEACON_DEACTIVATE, new ColorableParticleOption("sparkle", 0, 0.5f, 1), true);
            player.setDeltaMovement(-OnActionsTrigger.getXVector(1.25f, player.getYRot()), -OnActionsTrigger.getYVector(0.675f, player.getXRot()) + 0.25f, -OnActionsTrigger.getZVector(1.25f, player.getYRot()));
            player.getCooldowns().addCooldown(stack.getItem(), 50);
        }
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0xB0E0E0, false, 1.64F);
    }

    @Override
    public void appendSwordsDesc(ItemStack itemstack, Level pLevel, List<Component> list) {
        addAbilityHeader(list, "master_sword", "right_hand");
        addAbility(list, "master_sword_hint", WrathyArmamentItems.AQUA_TITLE_FORMAT, "master_sword_attack");
        list.add(CommonComponents.EMPTY);
        addAbility(list, "master_sword_hint1", WrathyArmamentItems.AQUA_TITLE_FORMAT, "master_sword_alter_time");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
        return startCharging(entity, hand);
    }

    @Override
    public int getUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int i) {
        if (i > 20 && entity.isCrouching() && entity instanceof Player player) {
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new ColorableParticleOption("wisp", 1f, 1f, 1f),
                        entity.getX() + OnActionsTrigger.getXVector(2, entity.getYRot()),
                        entity.getY() + 1,
                        entity.getZ() + OnActionsTrigger.getZVector(2, entity.getYRot()),
                        9,
                        OnActionsTrigger.getXVector(2, entity.getYRot()),
                        0.25f,
                        OnActionsTrigger.getZVector(2, entity.getYRot()),
                        0.5f
                );
            }
            final Vec3 center = new Vec3(entity.getX() + OnActionsTrigger.getXVector(2, entity.getYRot()), entity.getY(), entity.getZ() + OnActionsTrigger.getZVector(2, entity.getYRot()));
            List<Entity> entities = OnActionsTrigger.findEntitiesAround(level, Entity.class, center, 3);
            for (Entity entityIterator : entities) {
                if (entityIterator instanceof LivingEntity target && target != entity && target.getMobType().equals(MobType.UNDEAD)) {
                    if (player.getItemBySlot(EquipmentSlot.MAINHAND).is(stack.getItem()) && !player.getCooldowns().isOnCooldown(stack.getItem())) {
                        entityIterator.hurt(entityIterator.damageSources().magic(), 8);
                        damageBlade(stack);
                    }
                }
            }
        }
        super.onUseTick(level, entity, stack, i);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean isSelected) {
        if (entity instanceof Player player) {
            if (player.tickCount % 400 == 0 && player.onGround() && level.loadedAndEntityCanStandOn(player.getOnPos(), player)) {
                stack.getOrCreateTag().putDouble("playerX", player.getX());
                stack.getOrCreateTag().putDouble("playerY", player.getY());
                stack.getOrCreateTag().putDouble("playerZ", player.getZ());
            }
            if (level instanceof ServerLevel serverLevel && player.tickCount % 10 == 0 && !player.getCooldowns().isOnCooldown(stack.getItem())) {
                BlockPos pos = KeeperStructures.findNearest(serverLevel, player.getOnPos());
                if (pos != null) {
                    double distanceSquared = player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ());
                    double normalizedDistance = Math.min(distanceSquared / 4613, 10.0);
                    double lightsValue = 10.0 - normalizedDistance;
                    stack.getOrCreateTag().putInt("Lights", (int) Math.round(lightsValue));
                }
            }
        }
    }
}