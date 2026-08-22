package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.MistsplitterData;
import net.sashakyotoz.wrathy_armament.common.items.data.WrathySwordExtraData;
import net.sashakyotoz.wrathy_armament.common.items.data.ZatoichiData;
import net.sashakyotoz.wrathy_armament.common.items.swords.*;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentTags;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@EventBusSubscriber
public class OnActionsTrigger {
    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
        workQueue.forEach(work -> {
            work.setValue(work.getValue() - 1);
            if (work.getValue() == 0)
                actions.add(work);
        });
        actions.forEach(e -> e.getKey().run());
        workQueue.removeAll(actions);
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem)
            swordLikeItem.leftClickAttack(player, stack);
        if (stack.getItem() instanceof MistsplitterReforged mistsplitter) {
            if (stack.get(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get()) == null)
                stack.set(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get(), new MistsplitterData(0, false, 0, "air"));
            if (event.getEntity().isAlive() && event.getTarget() instanceof LivingEntity target && mistsplitter.getData(stack).isInAttackMode()) {
                if (target.getType().is(EntityTypeTags.UNDEAD) && mistsplitter.getData(stack).modeName().equals("earth"))
                    target.hurt(player.damageSources().playerAttack(player), 1 + mistsplitter.getSparkles(stack));
                if (target.getType().is(EntityTypeTags.UNDEAD) && mistsplitter.getData(stack).modeName().equals("water"))
                    target.hurt(player.damageSources().playerAttack(player), 1 + mistsplitter.getSparkles(stack));
                if (target instanceof FlyingMob && mistsplitter.getData(stack).modeName().equals("air"))
                    target.hurt(player.damageSources().playerAttack(player), 1 + mistsplitter.getSparkles(stack));
                if (target.fireImmune() && mistsplitter.getData(stack).modeName().equals("fire"))
                    target.hurt(player.damageSources().playerAttack(player), 1 + mistsplitter.getSparkles(stack));
                if (target.getType().is(EntityTypeTags.UNDEAD) && mistsplitter.getData(stack).modeName().equals("elemental"))
                    target.hurt(player.damageSources().playerAttack(player), 1 + mistsplitter.getSparkles(stack));
                stack.hurtAndBreak(2, player, player.getEquipmentSlotForItem(stack));
                if (player.getRandom().nextFloat() > 0.875)
                    mistsplitter.setData(new MistsplitterData(
                            mistsplitter.getData(stack).stateIndex(),
                            false,
                            mistsplitter.getData(stack).restPower(),
                            mistsplitter.getData(stack).modeName()), stack);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLeftClick(PlayerInteractEvent.LeftClickEmpty event) {
        if (event.getItemStack().getItem() instanceof SwordLikeItem item)
            item.leftClickAttack(event.getEntity(), event.getItemStack());
    }

    @SubscribeEvent
    public static void onEntityDiesEvent(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            if (player.getMainHandItem().getItem() instanceof HalfZatoichi zatoichi) {
                if (zatoichi.getData(player.getMainHandItem()) == null)
                    player.getMainHandItem().set(WrathyArmamentMiscRegs.ZATOICHI_DATA.get(), new ZatoichiData(1, false));
                if (zatoichi.getData(player.getMainHandItem()).charge() < 3)
                    player.getMainHandItem().set(WrathyArmamentMiscRegs.ZATOICHI_DATA.get(), new ZatoichiData(
                            zatoichi.getData(player.getMainHandItem()).charge() + 1,
                            zatoichi.getData(player.getMainHandItem()).isInAttackMode()
                    ));
                player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1 + zatoichi.getData(player.getMainHandItem()).charge()));
            }
            if (player.getMainHandItem().getItem() instanceof Frostmourne frostmourne) {
                if (frostmourne.getCharge(player.getMainHandItem()) < 5)
                    player.getMainHandItem().set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get(),
                            new WrathySwordExtraData(frostmourne.getCharge(player.getMainHandItem()) + 1, 0));
                CapturedSoulParticleOption option = new CapturedSoulParticleOption(new EntityPositionSource(event.getEntity(), 0), 30, 0.25f, 0.25f, 0.75f);
                if (player.level() instanceof ServerLevel level)
                    level.sendParticles(option, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
            }
            if (player.getMainHandItem().getItem() instanceof Blackrazor blackrazor) {
                if (blackrazor.getCharge(player.getMainHandItem()) < 20)
                    blackrazor.setCharge(player.getMainHandItem(), 1);
                CapturedSoulParticleOption option = new CapturedSoulParticleOption(new EntityPositionSource(event.getEntity(), 0), 30, 0.25f, 0.25f, 0.25f);
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(option, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1, player.getZ(), 5, 0, 1, 0, 1);
                    player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem) {
            if (!event.getEntity().isCrouching())
                swordLikeItem.rightClick(player, stack);
            else
                swordLikeItem.rightClickOnShiftClick(player, stack);
        }
        if (stack.getItem() instanceof BladeOfChaos blade) {
            if (player.isCrouching()) {
                playPlayerAnimation(player.level(), player, "blade_ability_switch", true);
                player.setPose(Pose.FALL_FLYING);
            } else {
                String behavior = BladeOfChaosEntity.PossibleBehavior.values()[blade.getStateIndex(stack)].behaviorName;
                if (behavior.equals(BladeOfChaosEntity.PossibleBehavior.CRUSH.behaviorName))
                    playPlayerAnimation(player.level(), player, "nemean_crush", true);
                else if (behavior.equals(BladeOfChaosEntity.PossibleBehavior.CYCLONE.behaviorName))
                    playPlayerAnimation(player.level(), player, "crooked_throw_of_blades", true);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem)
            swordLikeItem.rightClickBlock(player, stack);
    }

    @SubscribeEvent
    public static void onBlockRightClick(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (!player.level().isClientSide() && !player.isCreative() && isCloseToProtectedStructure(player)) {
            player.displayClientMessage(Component.translatable("structure.wrathy_armament.protection"), true);
            event.setCanceled(true);
        }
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
                queueServerWork(finalI * 5 + delay, () -> level.addParticle(type, x + 0.25, y, z + 0.25, Math.cos(finalI) * 0.25d * modifier, 0.2d, Math.sin(finalI) * 0.25d * modifier));
            }
        }
    }

    public static void playPlayerAnimation(Level level, Player player, String path, boolean showParticleTrail) {
        if (level.isClientSide() && isPlayerAnimatorIn())
            PlayerAnimationCompat.playAnimation(player, path, showParticleTrail);
    }

    public static boolean isPlayerAnimatorIn() {
        return ModList.get().isLoaded("playeranimator");
    }

    public static boolean isEpicFightIn() {
        return ModList.get().isLoaded("epicfight");
    }

    public static boolean isBetterCombatIn() {
        return ModList.get().isLoaded("bettercombat");
    }

    public static boolean isOculusIn() {
        return ModList.get().isLoaded("oculus") || ModList.get().isLoaded("iris");
    }

    public static float getPowerOverTime(int i) {
        float f = (float) i / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        return f;
    }
}