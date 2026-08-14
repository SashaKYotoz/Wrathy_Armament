package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.common.capabilities.ModCapabilities;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentTags;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod.EventBusSubscriber
public class OnActionsTrigger {

    private static final UUID HEALTH_MODIFIER = UUID.fromString("2656de64-a009-47c8-8d53-cc0919b59bc9");
    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
            workQueue.forEach(work -> {
                work.setValue(work.getValue() - 1);
                if (work.getValue() == 0)
                    actions.add(work);
            });
            actions.forEach(e -> e.getKey().run());
            workQueue.removeAll(actions);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase == TickEvent.Phase.END) {
            if (!player.level().isClientSide()) {
                player.getCapability(ModCapabilities.HALF_ZATOICHI_ABILITIES).ifPresent(context -> {
                    var maxHealthAttribute = player.getAttribute(Attributes.MAX_HEALTH);
                    if (maxHealthAttribute != null) {
                        boolean hasModifier = maxHealthAttribute.getModifier(HEALTH_MODIFIER) != null;

                        if (context.isInAdrenalinMode() && !hasModifier) {
                            maxHealthAttribute.addPermanentModifier(
                                    new AttributeModifier(HEALTH_MODIFIER, "Weapon debuff", -6.0 +
                                            player.getMainHandItem().getOrCreateTag().getInt("Sparkles"), AttributeModifier.Operation.ADDITION));

                            if (player.getHealth() > player.getMaxHealth())
                                player.setHealth(player.getMaxHealth());
                        } else if (!context.isInAdrenalinMode() && hasModifier)
                            maxHealthAttribute.removeModifier(HEALTH_MODIFIER);
                    }
                });

                player.getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).ifPresent(context -> {
                    if (context.isDefenseModeOn()
                            && !player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                            && player.getInventory().contains(WrathyArmamentItems.MISTSPLITTER_REFORGED.get().getDefaultInstance()))
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 1));
                });
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem)
            swordLikeItem.leftClickAttack(player, stack);
        if (stack.is(WrathyArmamentItems.MISTSPLITTER_REFORGED.get())) {
            if (event.getEntity().isAlive() && event.getTarget() instanceof LivingEntity target) {
                player.getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).ifPresent(context -> {
                    if (context.isDefenseModeOn()) {
                        if (target.getMobType() == MobType.UNDEAD && context.getDefenceType().equals("earth"))
                            target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                        if (target.getMobType() == MobType.WATER && context.getDefenceType().equals("water"))
                            target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                        if (target instanceof FlyingMob && context.getDefenceType().equals("air"))
                            target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                        if (target.fireImmune() && context.getDefenceType().equals("fire"))
                            target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                        if (target.getMobType() == MobType.UNDEFINED && context.getDefenceType().equals("elemental"))
                            target.hurt(player.damageSources().playerAttack(player), 1 + stack.getOrCreateTag().getInt("Sparkles"));
                        stack.hurtAndBreak(2, player, player1 -> player1.broadcastBreakEvent(InteractionHand.MAIN_HAND));
                        if (player.getRandom().nextFloat() > 0.875)
                            context.setDefenseModeFlag(false);
                    }
                });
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
            if (player.getMainHandItem().is(WrathyArmamentItems.HALF_ZATOICHI.get())) {
                if (player.getMainHandItem().getOrCreateTag().getInt("charge") < 3)
                    player.getMainHandItem().getOrCreateTag().putInt("charge", player.getMainHandItem().getOrCreateTag().getInt("charge") + 1);
                player.addEffect(new MobEffectInstance(MobEffects.HEAL, 10, 1 + player.getMainHandItem().getOrCreateTag().getInt("charge")));
            }
            if (player.getMainHandItem().is(WrathyArmamentItems.FROSTMOURNE.get())) {
                if (player.getMainHandItem().getOrCreateTag().getInt("charge") < 5)
                    player.getMainHandItem().getOrCreateTag().putInt("charge", player.getMainHandItem().getOrCreateTag().getInt("charge") + 1);
                CapturedSoulParticleOption option = new CapturedSoulParticleOption(new EntityPositionSource(event.getEntity(), 0), 30, 0.25f, 0.25f, 0.75f);
                if (player.level() instanceof ServerLevel level)
                    level.sendParticles(option, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
            }
            if (player.getMainHandItem().is(WrathyArmamentItems.BLACKRAZOR.get())) {
                if (player.getMainHandItem().getOrCreateTag().getInt("charge") < 20)
                    player.getMainHandItem().getOrCreateTag().putInt("charge", player.getMainHandItem().getOrCreateTag().getInt("charge") + 1);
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
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem) {
            if (!event.getEntity().isCrouching())
                swordLikeItem.rightClick(player, stack);
            else
                swordLikeItem.rightClickOnShiftClick(player, stack);
        }
        if (stack.is(WrathyArmamentItems.BLADE_OF_CHAOS.get())) {
            if (player.isCrouching()) {
                playPlayerAnimation(player.level(), player, "blade_ability_switch", true);
                player.setPose(Pose.FALL_FLYING);
            } else {
                String behavior = BladeOfChaosEntity.PossibleBehavior.values()[stack.getOrCreateTag().getInt("StateIndex")].behaviorName;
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
        Level level = event.getLevel();
        if (stack.getItem() instanceof SwordLikeItem swordLikeItem)
            swordLikeItem.rightClickBlock(player, stack);
        if (stack.getEnchantmentLevel(WrathyArmamentMiscRegistries.PHANTOQUAKE.get()) > 0 && event.getHand() == InteractionHand.MAIN_HAND && event.getLevel().getBlockState(event.getPos().above(3)).isAir() && !event.getEntity().getCooldowns().isOnCooldown(event.getItemStack().getItem())) {
            player.setDeltaMovement(0, 0.5, 0);
            player.playSound(SoundEvents.PHANTOM_BITE);
            player.getCooldowns().addCooldown(event.getItemStack().getItem(), Mth.randomBetweenInclusive(RandomSource.create(), 20, 80));
            addParticles(ParticleTypes.EXPLOSION, level, player.getX(), player.getY(), player.getZ(), 3);
            final Vec3 center = new Vec3(event.getPos().getX(), event.getPos().getY() + 1, event.getPos().getZ());
            List<Entity> entities = event.getLevel().getEntitiesOfClass(Entity.class, new AABB(center, center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(center))).toList();
            for (Entity entityIterator : entities) {
                if (!(entityIterator == event.getEntity())) {
                    if (entityIterator instanceof LivingEntity entity) {
                        entity.setSecondsOnFire(20);
                        entity.setDeltaMovement(RandomSource.create().nextInt(0, 2) - 1, 0.75f, RandomSource.create().nextInt(0, 2) - 1);
                        event.getEntity().getCooldowns().addCooldown(event.getItemStack().getItem(), Mth.randomBetweenInclusive(RandomSource.create(), 60, 120));
                    }
                }
            }
        }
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

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player player) {
            if (!player.getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).isPresent())
                event.addCapability(WrathyArmament.makeId("properties"), new ModCapabilities());
        }
    }

    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            event.getOriginal().getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).ifPresent(oldStore -> event.getOriginal().getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).ifPresent(newStore -> newStore.copyFrom(oldStore)));
            event.getOriginal().getCapability(ModCapabilities.HALF_ZATOICHI_ABILITIES).ifPresent(oldStore -> event.getOriginal().getCapability(ModCapabilities.HALF_ZATOICHI_ABILITIES).ifPresent(newStore -> newStore.copyFrom(oldStore)));
        }
    }

    @SubscribeEvent
    public static void onPlayerAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntity();
        int damage = 0;
        if (event.getSource().getEntity() instanceof Player player && player.getItemInHand(InteractionHand.MAIN_HAND).getEnchantmentLevel(WrathyArmamentMiscRegistries.NIGHTMARE_JUMPING.get()) > 0) {
            if (Math.random() > 0.75)
                damage = RandomSource.create().nextInt(3, 6);
            player.teleportTo(event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ());
            player.playSound(WrathyArmamentSounds.ITEM_LANCER_SHOT);
            entity.hurt(new DamageSource(event.getEntity().level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)) {
                @Override
                public Component getLocalizedDeathMessage(LivingEntity entity1) {
                    return Component.translatable("death.attack.wrathy_armament.nightmare_jumping");
                }
            }, event.getAmount() + damage);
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
                queueServerWork(finalI * 5 + delay, () -> level.addParticle(type, x + 0.25, y, z + 0.25, Math.cos(finalI) * 0.25d * modifier, 0.2d, Math.sin(finalI) * 0.25d * modifier));
            }
        }
    }

    public static void playPlayerAnimation(Level level, Player player, String path, boolean showParticleTrail) {
        if (level.isClientSide() && isPlayerAnimatorIn()) {
            DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> () -> PlayerAnimationCompat.playAnimation(player, path, showParticleTrail)
            );
        }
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