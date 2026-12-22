package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PhantomLancer extends SwordLikeItem {
    public PhantomLancer(Properties properties) {
        super(properties, 7.5, -2.4);
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0x405088, true, 2.5F, WrathyArmamentMiscRegistries.PHANTOM_RAY.get(), 3);
    }

    @Override
    public int getUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        releaseCharge(stack, level, entity, this.getUseDuration(stack) - timeLeft);
    }

    public void releaseCharge(ItemStack stack, Level level, LivingEntity entity, int i) {
        if (i < 0)
            return;
        var f = OnActionsTrigger.getPowerOverTime(i);
        if (!((double) f < 0.75D)) {
            if (entity instanceof Player player)
                OnActionsTrigger.playPlayerAnimation(level, player, "phantom_lancer_thrust", true);
            entity.playSound(SoundEvents.PHANTOM_SWOOP);
            double d0 = -Mth.sin(entity.getYRot() * ((float) Math.PI / 180F));
            double d1 = Mth.cos(entity.getYRot() * ((float) Math.PI / 180F));
            int tmp;
            int Int = EnchantmentHelper.getItemEnchantmentLevel(WrathyArmamentMiscRegistries.PHANTOM_FURY.get(), stack);
            if (Int > 0)
                tmp = Int;
            else
                tmp = 1;
            OnActionsTrigger.walkBeam(level, entity, 15 + tmp * 3, pos1 -> {
                level.addParticle(WrathyArmamentMiscRegistries.PHANTOM_RAY.get(), pos1.getX(), pos1.getY(), pos1.getZ(), d0, 0.1, d1);
                final Vec3 center = pos1.getCenter();
                List<Entity> entityList = OnActionsTrigger.findEntitiesAround(level, Entity.class, center, (1.5 + tmp) / 2d);
                for (Entity entityIterator : entityList) {
                    if (!(entityIterator == entity)) {
                        if (entityIterator instanceof LivingEntity livingEntity) {
                            float damage = livingEntity.getMaxHealth() - livingEntity.getHealth() + 2;
                            if (damage > 100)
                                damage = damage / 4;
                            damage = (float) (damage * Config.maxPhantomLancerDamageMul.get());
                            livingEntity.hurt(OnActionsTrigger.genericDamage(livingEntity.level(), Component.translatable("death.attack.wrathy_armament.phantom_shock_message")), damage);
                            if (entity instanceof Player player)
                                player.getCooldowns().addCooldown(stack.getItem(), Mth.randomBetweenInclusive(RandomSource.create(), 60, 140));
                        }
                        damageBlade(stack);
                    }
                }
            });
        }
    }

    @Override
    public void appendSwordsDesc(ItemStack itemstack, Level pLevel, List<Component> list) {
        addAbilityHeader(list, null, "left_hand");
        addAbility(list, "phantom_lancer_hint", WrathyArmamentItems.AQUA_TITLE_FORMAT, "phantom_lancer_circular_attack");
        list.add(CommonComponents.EMPTY);
        addAbility(list, "phantom_lancer_hint1", WrathyArmamentItems.AQUA_TITLE_FORMAT, "phantom_lancer_sweep_attack");
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int pRemainingUseDuration) {
        if (entity instanceof Player player) {
            int i = this.getUseDuration(stack) - pRemainingUseDuration;
            if (i == 0 && (!level.isClientSide() || player.isLocalPlayer()))
                OnActionsTrigger.playPlayerAnimation(level, player, "phantom_lancer_swinging", false);
        }
        super.onUseTick(level, entity, stack, pRemainingUseDuration);
    }

    public void onStopUsing(ItemStack stack, LivingEntity entity, int i1) {
        if (entity instanceof Player player) {
            final Vec3 center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
            List<Entity> entities = OnActionsTrigger.findEntitiesAround(player.level(), Entity.class, center, 6 / 2d);
            for (Entity entityIterator : entities) {
                if (entityIterator != null && entityIterator != entity) {
                    if (player.getItemBySlot(EquipmentSlot.MAINHAND).is(stack.getItem()) && !player.getCooldowns().isOnCooldown(stack.getItem())) {
                        player.playSound(WrathyArmamentSounds.ITEM_LANCER_SHOT.get());
                        player.swing(InteractionHand.MAIN_HAND);
                        OnActionsTrigger.addParticles(ParticleTypes.SONIC_BOOM, entity.level(), entity.getX(), entity.getY() + 1, entity.getZ(), 1.25f);
                        float damage = player.getHealth() / 2;
                        if (damage <= 0.5)
                            damage = 4;
                        entityIterator.hurt(entityIterator.damageSources().generic(), damage);
                    }
                }
            }
            stack.hurtAndBreak(1, player, (entity1) -> entity1.broadcastBreakEvent(player.getUsedItemHand()));
        }
    }

    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return stack.is(WrathyArmamentItems.PHANTOM_LANCER.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return startCharging(player, hand);
    }
}