package net.sashakyotoz.wrathy_armament.utils;

import net.lcc.sollib.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.Config;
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
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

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
        List<Runnable> actions = new ArrayList<>();
        Iterator<AbstractMap.SimpleEntry<Runnable, Integer>> iterator = workQueue.iterator();
        while (iterator.hasNext()) {
            AbstractMap.SimpleEntry<Runnable, Integer> work = iterator.next();
            work.setValue(work.getValue() - 1);
            if (work.getValue() <= 0) {
                actions.add(work.getKey());
                iterator.remove();
            }
        }
        actions.forEach(Runnable::run);
    }

    public static void onServerStopped() {
        workQueue.clear();
        KeeperStructures.clear();
    }

    public static void onAttackEntity(Player player, Entity targetEntity) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem && !WACompatHooks.isCompatDrivenAttack(player))
            swordLikeItem.leftClickAttack(player, stack);
        if (stack.is(WrathyArmamentItems.MISTSPLITTER_REFORGED.get())) {
            if (player.isAlive() && targetEntity instanceof LivingEntity target) {
                if (SwordsData.isDefenseModeOn(stack)) {
                    boolean weakToElement = switch (SwordsData.getDefenceType(stack)) {
                        case "earth" -> target.getType().is(EntityTypeTags.UNDEAD);
                        case "water" -> target.getType().is(EntityTypeTags.AQUATIC);
                        case "air" -> target instanceof FlyingMob;
                        case "fire" -> target.fireImmune();
                        case "elemental" -> isUncategorized(target);
                        default -> false;
                    };
                    if (weakToElement)
                        target.hurt(player.damageSources().playerAttack(player), 1 + SwordsData.getSparkles(stack));
                    stack.hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
                    if (player.getRandom().nextFloat() > 0.875)
                        SwordsData.setDefenseMode(stack, false);
                }
            }
        }
    }

    private static boolean isUncategorized(LivingEntity target) {
        return !target.getType().is(EntityTypeTags.UNDEAD) && !target.getType().is(EntityTypeTags.AQUATIC)
                && !target.getType().is(EntityTypeTags.ARTHROPOD) && !target.getType().is(EntityTypeTags.ILLAGER);
    }

    public static void onLeftClickEmpty(Player player, ItemStack stack) {
        if (stack.getItem() instanceof SwordLikeItem item && !WACompatHooks.isCompatDrivenAttack(player))
            item.leftClickAttack(player, stack);
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (source.getEntity() instanceof Player player) {
            ItemStack stack = player.getMainHandItem();
            if (stack.is(WrathyArmamentItems.HALF_ZATOICHI.get())) {
                addCharge(stack, 3);
                player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1 + SwordsData.getCharge(stack)));
            }
            if (stack.is(WrathyArmamentItems.FROSTMOURNE.get())) {
                addCharge(stack, 5);
                sendCapturedSoul(player, entity, 0.75f);
            }
            if (stack.is(WrathyArmamentItems.BLACKRAZOR.get())) {
                addCharge(stack, 20);
                sendCapturedSoul(player, entity, 0.25f);
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1, player.getZ(), 5, 0, 1, 0, 1);
                    player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
                }
            }
        }
    }

    private static void addCharge(ItemStack stack, int maxCharge) {
        if (SwordsData.getCharge(stack) < maxCharge)
            SwordsData.setCharge(stack, SwordsData.getCharge(stack) + 1);
    }

    private static void sendCapturedSoul(Player player, LivingEntity victim, float blue) {
        if (player.level() instanceof ServerLevel level)
            level.sendParticles(new CapturedSoulParticleOption(new EntityPositionSource(victim, 0), 30, 0.25f, 0.25f, blue), player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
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

    public static void onLeftClickBlock(Player player, ItemStack stack) {
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem)
            swordLikeItem.rightClickBlock(player, stack);
    }

    public static boolean canBreakBlock(Player player, BlockState state) {
        if (!player.level().isClientSide()
                && !player.isCreative()
                && !(state.getBlock() instanceof BaseEntityBlock)
                && isCloseToProtectedStructure(player)) {
            player.displayClientMessage(Component.translatable("structure.wrathy_armament.protection"), true);
            return false;
        }
        return true;
    }

    private static boolean isCloseToProtectedStructure(Player player) {
        if (player.level() instanceof ServerLevel serverLevel && !player.isCreative()) {
            BlockPos pos = KeeperStructures.findNearest(serverLevel, player.getOnPos());
            if (pos != null) {
                double distanceSquared = player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ());
                double normalizedDistance = Math.min(distanceSquared / 4613, 10.0);
                double lightsValue = 10.0 - normalizedDistance;
                return lightsValue > 8;
            }
        }
        return false;
    }

    public static void walkBeam(Level level, LivingEntity caster, int steps, Consumer<BlockPos> action) {
        float distance = 0;
        for (int i = 0; i < steps; i++) {
            if (!level.getBlockState(findBeamBlock(level, caster, distance)).canOcclude())
                distance++;
            action.accept(findBeamBlock(level, caster, distance));
        }
    }

    public static BlockPos findBeamBlock(Level level, LivingEntity caster, float distance) {
        Vec3 eyes = caster.getEyePosition(1f);
        return level.clip(new ClipContext(eyes, eyes.add(caster.getViewVector(1f).scale(distance)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, caster)).getBlockPos();
    }

    public static <T extends Entity> List<T> findEntitiesAround(Level level, Class<T> type, Vec3 center, double radius) {
        return level.getEntitiesOfClass(type, new AABB(center, center).inflate(radius), entity -> true).stream().sorted(Comparator.comparingDouble(entity -> entity.distanceToSqr(center))).toList();
    }

    public static <T extends Entity> @Nullable T findNearest(Level level, Class<T> type, AABB area, Vec3 center) {
        T nearest = null;
        for (T entity : level.getEntitiesOfClass(type, area, candidate -> true)) {
            if (nearest == null || entity.distanceToSqr(center) < nearest.distanceToSqr(center))
                nearest = entity;
        }
        return nearest;
    }

    public static DamageSource genericDamage(Level level, Component deathMessage) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity victim) {
                return deathMessage;
            }
        };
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