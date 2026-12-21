package net.sashakyotoz.wrathy_armament.utils;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.lcc.sollib.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.compat.BetterCombatCompat;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.client.fx.WeaponTrailHooks;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.common.compat.WACompatHooks;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.packets.AbilityStartedPacket;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentTags;

public class OnActionsTrigger {

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
    }

    public static void queueWork(Level level, int tick, Runnable action) {
        if (level.isClientSide())
            OnClientActionsTrigger.queueClientWork(tick, action);
        else
            queueServerWork(tick, action);
    }

    public static void onServerTickEnd() {
        List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
        workQueue.forEach(work -> {
            work.setValue(work.getValue() - 1);
            if (work.getValue() == 0)
                actions.add(work);
        });
        actions.forEach(e -> e.getKey().run());
        workQueue.removeAll(actions);
    }

    public static void onAttackEntity(Player player, Entity targetEntity) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem && !WACompatHooks.isCompatDrivenAttack(player))
            swordLikeItem.leftClickAttack(player, stack);
        if (stack.is(WrathyArmamentItems.MISTSPLITTER_REFORGED.get())) {
            if (player.isAlive() && targetEntity instanceof LivingEntity target) {
                if (SwordsData.isDefenseModeOn(stack)) {
                    if (target.getMobType() == MobType.UNDEAD && SwordsData.getDefenceType(stack).equals("earth"))
                        target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                    if (target.getMobType() == MobType.WATER && SwordsData.getDefenceType(stack).equals("water"))
                        target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                    if (target instanceof FlyingMob && SwordsData.getDefenceType(stack).equals("air"))
                        target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                    if (target.fireImmune() && SwordsData.getDefenceType(stack).equals("fire"))
                        target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                    if (target.getMobType() == MobType.UNDEFINED && SwordsData.getDefenceType(stack).equals("elemental"))
                        target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                    stack.hurtAndBreak(2, player, player1 -> player1.broadcastBreakEvent(InteractionHand.MAIN_HAND));
                    if (player.getRandom().nextFloat() > 0.875)
                        SwordsData.setDefenseMode(stack, false);
                }
            }
        }
    }

    public static void onLeftClickEmpty(Player player, ItemStack stack) {
        if (stack.getItem() instanceof SwordLikeItem item && !WACompatHooks.isCompatDrivenAttack(player))
            item.leftClickAttack(player, stack);
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (source.getEntity() instanceof Player player) {
            if (player.getMainHandItem().is(WrathyArmamentItems.HALF_ZATOICHI.get())) {
                if (player.getMainHandItem().getOrCreateTag().getInt("charge") < 3)
                    player.getMainHandItem().getOrCreateTag().putInt("charge", player.getMainHandItem().getOrCreateTag().getInt("charge") + 1);
                player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1 + player.getMainHandItem().getOrCreateTag().getInt("charge")));
            }
            if (player.getMainHandItem().is(WrathyArmamentItems.FROSTMOURNE.get())) {
                if (player.getMainHandItem().getOrCreateTag().getInt("charge") < 5)
                    player.getMainHandItem().getOrCreateTag().putInt("charge", player.getMainHandItem().getOrCreateTag().getInt("charge") + 1);
                CapturedSoulParticleOption option = new CapturedSoulParticleOption(new EntityPositionSource(entity, 0), 30, 0.25f, 0.25f, 0.75f);
                if (player.level() instanceof ServerLevel level)
                    level.sendParticles(option, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
            }
            if (player.getMainHandItem().is(WrathyArmamentItems.BLACKRAZOR.get())) {
                if (player.getMainHandItem().getOrCreateTag().getInt("charge") < 20)
                    player.getMainHandItem().getOrCreateTag().putInt("charge", player.getMainHandItem().getOrCreateTag().getInt("charge") + 1);
                CapturedSoulParticleOption option = new CapturedSoulParticleOption(new EntityPositionSource(entity, 0), 30, 0.25f, 0.25f, 0.25f);
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(option, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1, player.getZ(), 5, 0, 1, 0, 1);
                    player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
                }
            }
        }
    }

    public static void onRightClickItem(Player player, InteractionHand hand, ItemStack stack) {
        if (hand != InteractionHand.MAIN_HAND) return;
        if (WACompatHooks.isAbilityInputTakenOver(player)) return;

        performRightClickAbility(player, stack, player.isCrouching());
    }

    public static void performRightClickAbility(Player player, ItemStack stack, boolean sneaking) {
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem) {
            if (!sneaking)
                swordLikeItem.rightClick(player, stack);
            else
                swordLikeItem.rightClickOnShiftClick(player, stack);
        }
    }

    public static void onLeftClickBlock(Player player, Level level, BlockPos pos, InteractionHand hand, ItemStack stack) {
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem)
            swordLikeItem.rightClickBlock(player, stack);
        if (EnchantmentHelper.getItemEnchantmentLevel(WrathyArmamentMiscRegistries.PHANTOQUAKE.get(), stack) > 0 && hand == InteractionHand.MAIN_HAND && level.getBlockState(pos.above(3)).isAir() && !player.getCooldowns().isOnCooldown(stack.getItem())) {
            player.setDeltaMovement(0, 0.5, 0);
            player.playSound(SoundEvents.PHANTOM_BITE);
            player.getCooldowns().addCooldown(stack.getItem(), Mth.randomBetweenInclusive(RandomSource.create(), 20, 80));
            addParticles(ParticleTypes.EXPLOSION, level, player.getX(), player.getY(), player.getZ(), 3);
            final Vec3 center = new Vec3(pos.getX(), pos.getY() + 1, pos.getZ());
            List<Entity> entities = level.getEntitiesOfClass(Entity.class, new AABB(center, center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(center))).toList();
            for (Entity entityIterator : entities) {
                if (!(entityIterator == player)) {
                    if (entityIterator instanceof LivingEntity entity) {
                        entity.setSecondsOnFire(20);
                        entity.setDeltaMovement(RandomSource.create().nextInt(0, 2) - 1, 0.75f, RandomSource.create().nextInt(0, 2) - 1);
                        player.getCooldowns().addCooldown(stack.getItem(), Mth.randomBetweenInclusive(RandomSource.create(), 60, 120));
                    }
                }
            }
        }
    }

    public static boolean canBreakBlock(Player player) {
        if (!player.level().isClientSide() && !player.isCreative() && isCloseToProtectedStructure(player)) {
            player.displayClientMessage(Component.translatable("structure.wrathy_armament.protection"), true);
            return false;
        }
        return true;
    }

    private static boolean isCloseToProtectedStructure(Player player) {
        if (player.level() instanceof ServerLevel serverLevel && !player.isCreative()) {
            BlockPos pos = serverLevel.findNearestMapStructure(WrathyArmamentTags.Structures.VISIBLE_FOR_MASTER_SWORD, player.getOnPos(), 96, false);
            if (pos != null) {
                double distanceSquared = player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ());
                double normalizedDistance = Math.min(distanceSquared / 4613, 10.0);
                double lightsValue = 10.0 - normalizedDistance;
                return lightsValue > 8;
            }
        }
        return false;
    }

    public static void onLivingAttack(LivingEntity entity, DamageSource source, float amount) {
        int damage = 0;
        if (source.getEntity() instanceof Player player && EnchantmentHelper.getItemEnchantmentLevel(WrathyArmamentMiscRegistries.NIGHTMARE_JUMPING.get(), player.getItemInHand(InteractionHand.MAIN_HAND)) > 0) {
            if (Math.random() > 0.75)
                damage = RandomSource.create().nextInt(3, 6);
            player.teleportTo(entity.getX(), entity.getY(), entity.getZ());
            player.playSound(WrathyArmamentSounds.ITEM_LANCER_SHOT.get());
            entity.hurt(new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)) {
                @Override
                public Component getLocalizedDeathMessage(LivingEntity entity1) {
                    return Component.translatable("death.attack.wrathy_armament.nightmare_jumping");
                }
            }, amount + damage);
            if (entity.isAlive())
                entity.setDeltaMovement(0, RandomSource.create().nextInt(5, 15) / 10f, 0);
        }
    }

    public static double getXVector(double speed, double yaw) {
        return speed * Math.cos((yaw + 90) * (Math.PI / 180));
    }

    public static double getYVector(double speed, double pitch) {
        return pitch * (-0.025) * speed;
    }

    public static double getZVector(double speed, double yaw) {
        return speed * Math.sin((yaw + 90) * (Math.PI / 180));
    }

    public static void addParticles(ParticleOptions type, Level level, double x, double y, double z, float modifier) {
        for (int i = 0; i < 360; i++) {
            if (i % 20 == 0)
                level.addParticle(type, x, y, z, Math.cos(i) * 0.25d * modifier, 0.2d, Math.sin(i) * 0.25d * modifier);
        }
    }

    public static void addParticlesWithDelay(ParticleOptions type, Level level, double x, double y, double z, float modifier, int delay) {
        for (int i = 0; i < 360; i++) {
            if (i % 20 == 0) {
                int finalI = i;
                queueWork(level, finalI * 5 + delay, () -> level.addParticle(type, x + 0.25, y, z + 0.25, Math.cos(finalI) * 0.25d * modifier, 0.2d, Math.sin(finalI) * 0.25d * modifier));
            }
        }
    }

    public static void playPlayerAnimation(Level level, Player player, String path, boolean showParticleTrail) {
        if (level.isClientSide()) {
            WeaponTrailHooks.play(player, path);
            if (useBetterCombatHooks())
                BetterCombatCompat.cancelUpswing(player);
            if (isPlayerAnimatorIn() && Config.compatPlayerAnimatorAbilities.get() && !WACompatHooks.isCompatAnimating(player))
                PlayerAnimationCompat.playAnimation(player, path, showParticleTrail);
        } else if (player instanceof ServerPlayer serverPlayer) {
            WANetwork.sendToPlayersTracking(serverPlayer, new AbilityStartedPacket(serverPlayer.getId(), path));
        }
    }

    public static boolean isPlayerAnimatorIn() {
        return Services.PLATFORM.isModLoaded("playeranimator") || Services.PLATFORM.isModLoaded("player-animator");
    }
    public static boolean isEpicFightIn() {
        return Services.PLATFORM.isModLoaded("epicfight");
    }
    public static boolean isBetterCombatIn() {
        return Services.PLATFORM.isModLoaded("bettercombat");
    }

    public static boolean useBetterCombatHooks() {
        return isBetterCombatIn() && !isEpicFightIn();
    }

    public static boolean isOculusIn() {
        return Services.PLATFORM.isModLoaded("oculus") || Services.PLATFORM.isModLoaded("iris");
    }

    public static float getPowerOverTime(int i) {
        float f = (float) i / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        return f;
    }
}