package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.common.compat.WACompatHooks;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class PureNail extends SwordLikeItem {
    public static final String CHARGE_ANIMATION = "pure_nail_charge";
    public static final String PALE_ARC_ANIMATION = "pure_nail_pale_arc";
    public static final String DASH_SLASH_ANIMATION = "pure_nail_dash_slash";
    public static final String CYCLONE_SLASH_ANIMATION = "pure_nail_cyclone_slash";
    public static final String MEND_ANIMATION = "pure_nail_mend";
    public static final String FALLING_STRIKE_ANIMATION = "pure_nail_falling_strike";

    public static final int MAX_CHARGE = 9;

    public static final int NAIL_ART_CHARGE_TICKS = 20;

    public static final double PALE_ARC_REACH = 4.0D;
    public static final double PALE_ARC_HEIGHT = 2.5D;
    public static final float PALE_ARC_DAMAGE = 10.0F;

    public static final double DASH_SLASH_LUNGE = 1.6D;
    public static final double DASH_SLASH_REACH = 5.0D;

    public static final int CYCLONE_SLASH_INTERVAL = 5;
    public static final double CYCLONE_SLASH_RADIUS = 3.0D;

    public enum NailArt {
        NONE,
        PALE_ARC,
        DASH_SLASH,
        CYCLONE_SLASH
    }

    private final Map<Player, Vec3> lastPositions = new WeakHashMap<>();
    private final Map<Player, Integer> mendTicks = new WeakHashMap<>();

    public PureNail(Properties properties) {
        super(properties, 11, -2.2);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return startCharging(player, hand);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (entity instanceof Player player) {
            int held = this.getUseDuration(stack) - remainingUseDuration;
            if (held == 0 && (!level.isClientSide() || player.isLocalPlayer()))
                OnActionsTrigger.playPlayerAnimation(level, player, player.isCrouching() ? MEND_ANIMATION : CHARGE_ANIMATION, false);
            this.chargeTick(player, stack, held);
        }
        super.onUseTick(level, entity, stack, remainingUseDuration);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player)
            this.releaseNailArt(player, stack, this.getUseDuration(stack) - timeLeft);
    }

    public void chargeTick(Player player, ItemStack stack, int held) {
        if (held == 0)
            this.resetMend(player);
        if (player.isCrouching()) {
            this.mendTick(player, stack);
            return;
        }
        this.resetMend(player);
        if (held == NAIL_ART_CHARGE_TICKS && !player.getCooldowns().isOnCooldown(this) && player.level() instanceof ServerLevel level) {
            playSound(level, player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F);
            level.sendParticles(soulSparkle(), player.getX() + OnActionsTrigger.getXVector(0.6, player.getYRot()), player.getY() + 1.1, player.getZ() + OnActionsTrigger.getZVector(0.6, player.getYRot()), 6, 0.15, 0.15, 0.15, 0.02);
        }
    }

    public NailArt releaseNailArt(Player player, ItemStack stack, int held) {
        if (player.isCrouching() || held < NAIL_ART_CHARGE_TICKS || player.getCooldowns().isOnCooldown(this))
            return NailArt.NONE;
        NailArt art = chooseNailArt(player);
        this.performNailArt(player, stack, art);
        return art;
    }

    public static NailArt chooseNailArt(Player player) {
        if (!player.onGround() && !player.isInWater() && !player.isPassenger())
            return NailArt.CYCLONE_SLASH;
        if (player.isSprinting())
            return NailArt.DASH_SLASH;
        return NailArt.PALE_ARC;
    }

    public void performNailArt(Player player, ItemStack stack, NailArt art) {
        if (art == NailArt.NONE)
            return;
        Level level = player.level();
        player.getCooldowns().addCooldown(this, 40);
        Vec3 look = Vec3.directionFromRotation(0.0F, player.getYRot());
        switch (art) {
            case PALE_ARC -> {
                OnActionsTrigger.playPlayerAnimation(level, player, PALE_ARC_ANIMATION, true);
                if (level instanceof ServerLevel serverLevel)
                    this.paleArc(serverLevel, player, stack, look);
            }
            case DASH_SLASH -> {
                OnActionsTrigger.playPlayerAnimation(level, player, DASH_SLASH_ANIMATION, true);
                player.setDeltaMovement(look.x * DASH_SLASH_LUNGE, 0.1D, look.z * DASH_SLASH_LUNGE);
                if (level instanceof ServerLevel serverLevel)
                    this.dashSlash(serverLevel, player, stack, look);
            }
            case CYCLONE_SLASH -> {
                OnActionsTrigger.playPlayerAnimation(level, player, CYCLONE_SLASH_ANIMATION, true);
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x, Math.max(motion.y, 0.35D), motion.z);
                player.fallDistance = 0.0F;
                if (level instanceof ServerLevel serverLevel)
                    this.cycloneSlash(serverLevel, player, stack);
            }
            default -> {
            }
        }
    }

    private void paleArc(ServerLevel level, Player player, ItemStack stack, Vec3 look) {
        playSound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
        boolean hit = false;
        for (LivingEntity target : OnActionsTrigger.findEntitiesAround(level, LivingEntity.class, player.position(), PALE_ARC_REACH)) {
            if (!isValidTarget(player, target) || !isInPaleArc(player, look, target))
                continue;
            Vec3 away = new Vec3(target.getX() - player.getX(), 0.0D, target.getZ() - player.getZ());
            Vec3 push = away.lengthSqr() < 1.0E-4D ? look : away.normalize();
            this.strike(player, stack, target, PALE_ARC_DAMAGE + this.getCurrentSparkles(stack), 1.2F, push);
            hit = true;
        }
        for (int angle = -100; angle <= 100; angle += 25) {
            Vec3 point = look.yRot((float) Math.toRadians(angle)).scale(2.5D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + point.x, player.getY() + 1.0D, player.getZ() + point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(soulSparkle(), player.getX() + point.x, player.getY() + 1.0D, player.getZ() + point.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
        }
        this.afterNailArt(stack, hit);
    }

    private void dashSlash(ServerLevel level, Player player, ItemStack stack, Vec3 look) {
        playSound(level, player, SoundEvents.PLAYER_ATTACK_STRONG, 1.3F);
        boolean hit = false;
        for (LivingEntity target : OnActionsTrigger.findEntitiesAround(level, LivingEntity.class, player.position().add(look.scale(DASH_SLASH_REACH / 2.0D)), DASH_SLASH_REACH)) {
            if (!isValidTarget(player, target) || !isInDashPath(player, look, target))
                continue;
            this.strike(player, stack, target, PALE_ARC_DAMAGE + this.getCurrentSparkles(stack), 0.6F, look);
            hit = true;
        }
        for (double step = 0.5D; step <= DASH_SLASH_REACH; step += 0.5D) {
            Vec3 point = look.scale(step);
            level.sendParticles(soulSparkle(), player.getX() + point.x, player.getY() + 1.1D, player.getZ() + point.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        this.afterNailArt(stack, hit);
    }

    private void cycloneSlash(ServerLevel level, Player player, ItemStack stack) {
        boolean[] hit = {false};
        for (int i = 0; i < 3; i++) {
            boolean last = i == 3 - 1;
            OnActionsTrigger.queueServerWork(i * CYCLONE_SLASH_INTERVAL, () -> {
                if (player.isAlive() && player.level() == level)
                    hit[0] |= this.cycloneHit(level, player, stack);
                if (last)
                    this.afterNailArt(stack, hit[0]);
            });
        }
    }

    private boolean cycloneHit(ServerLevel level, Player player, ItemStack stack) {
        playSound(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F);
        boolean hit = false;
        for (LivingEntity target : OnActionsTrigger.findEntitiesAround(level, LivingEntity.class, player.position(), CYCLONE_SLASH_RADIUS)) {
            if (!isValidTarget(player, target) || Math.abs(target.getY() - player.getY()) > PALE_ARC_HEIGHT || target.distanceToSqr(player) > CYCLONE_SLASH_RADIUS * CYCLONE_SLASH_RADIUS)
                continue;
            Vec3 away = new Vec3(target.getX() - player.getX(), 0.0D, target.getZ() - player.getZ());
            Vec3 push = away.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, player.getYRot()) : away.normalize();
            this.strike(player, stack, target, 5.0F + this.getCurrentSparkles(stack) / 2.0F, 0.4F, push);
            hit = true;
        }
        for (int angle = 0; angle < 360; angle += 45) {
            Vec3 point = Vec3.directionFromRotation(0.0F, player.getYRot() + angle).scale(2.0D);
            level.sendParticles(soulSparkle(), player.getX() + point.x, player.getY() + 1.0D, player.getZ() + point.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        return hit;
    }

    private void strike(Player player, ItemStack stack, LivingEntity target, float damage, float knockback, Vec3 push) {
        target.hurt(player.damageSources().playerAttack(player), damage);
        target.knockback(knockback, -push.x, -push.z);
    }

    private void afterNailArt(ItemStack stack, boolean hit) {
        if (!hit)
            return;
        addSoul(stack);
        damageBlade(stack);
    }

    public void fallingStrike(Player player, LivingEntity target) {
        if (!canFallingStrike(player, target))
            return;
        Level level = player.level();
        player.fallDistance = 0.0F;
        if (level.isClientSide()) {
            bounce(player);
            OnActionsTrigger.playPlayerAnimation(level, player, FALLING_STRIKE_ANIMATION, true);
            return;
        }
        OnActionsTrigger.playPlayerAnimation(level, player, FALLING_STRIKE_ANIMATION, true);
        if (level instanceof ServerLevel serverLevel) {
            playSound(serverLevel, player, SoundEvents.PLAYER_ATTACK_CRIT, 1.4F);
            serverLevel.sendParticles(soulSparkle(), target.getX(), target.getBoundingBox().maxY, target.getZ(), 8, 0.3D, 0.05D, 0.3D, 0.05D);
        }
        if (WACompatHooks.isCompatDrivenAttack(player))
            OnActionsTrigger.queueServerWork(0, () -> {
                if (!player.isAlive())
                    return;
                WACompatHooks.endCompatAttack(player);
                bounce(player);
                player.fallDistance = 0.0F;
                player.hurtMarked = true;
            });
    }

    public static boolean canFallingStrike(Player player, LivingEntity target) {
        if (player.onGround() || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying || player.isInWater())
            return false;
        if (player.fallDistance < 0.5F || player.getXRot() < 20.0F)
            return false;
        return target.getBoundingBox().maxY <= player.getY() + 0.5D;
    }

    private static void bounce(Player player) {
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x, 0.65F, motion.z);
    }

    public static void onClientAttack(Player player, Entity entity) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof PureNail nail && entity instanceof LivingEntity target && isValidTarget(player, target))
            nail.fallingStrike(player, target);
    }

    private void mendTick(Player player, ItemStack stack) {
        Level level = player.level();
        boolean ready = SwordsData.getCharge(stack) >= 3 && player.getHealth() < player.getMaxHealth();
        if (level.isClientSide()) {
            if (ready && player.tickCount % 2 == 0) {
                double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
                double x = Math.cos(angle) * 1.2D;
                double z = Math.sin(angle) * 1.2D;
                level.addParticle(soulSparkle(), player.getX() + x, player.getY() + 0.4D + player.getRandom().nextDouble(), player.getZ() + z, -x * 0.08D, 0.02D, -z * 0.08D);
            }
            return;
        }
        Vec3 position = player.position();
        Vec3 last = this.lastPositions.put(player, position);
        boolean still = last != null && last.distanceToSqr(position) < 0.0025D && player.onGround() && player.hurtTime == 0;
        if (!ready || !still) {
            this.mendTicks.remove(player);
            return;
        }
        int ticks = this.mendTicks.merge(player, 1, Integer::sum);
        if (ticks < 20)
            return;
        this.mendTicks.remove(player);
        SwordsData.setCharge(stack, SwordsData.getCharge(stack) - 3);
        player.heal(4.0F + this.getCurrentSparkles(stack) / 2.0F);
        if (level instanceof ServerLevel serverLevel) {
            playSound(serverLevel, player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4F);
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.06D);
        }
    }

    private void resetMend(Player player) {
        if (!player.level().isClientSide())
            this.mendTicks.remove(player);
    }

    public static boolean isValidTarget(Player player, LivingEntity target) {
        return target != player && target.isAlive() && !(target instanceof ArmorStand);
    }

    public static boolean isInPaleArc(Player player, Vec3 look, LivingEntity target) {
        Vec3 offset = new Vec3(target.getX() - player.getX(), 0.0D, target.getZ() - player.getZ());
        if (Math.abs(target.getY() - player.getY()) > PALE_ARC_HEIGHT || offset.lengthSqr() > PALE_ARC_REACH * PALE_ARC_REACH)
            return false;
        if (offset.lengthSqr() < 1.0E-4D)
            return true;
        double cos = Math.max(-1.0D, Math.min(1.0D, offset.normalize().dot(look)));
        return Math.toDegrees(Math.acos(cos)) <= 100.0D;
    }

    public static boolean isInDashPath(Player player, Vec3 look, LivingEntity target) {
        Vec3 offset = new Vec3(target.getX() - player.getX(), 0.0D, target.getZ() - player.getZ());
        if (Math.abs(target.getY() - player.getY()) > PALE_ARC_HEIGHT)
            return false;
        double along = offset.dot(look);
        if (along < 0.0D || along > DASH_SLASH_REACH)
            return false;
        return offset.subtract(look.scale(along)).length() <= 1.2D + target.getBbWidth() / 2.0D;
    }

    public static void addSoul(ItemStack stack) {
        if (SwordsData.getCharge(stack) < MAX_CHARGE)
            SwordsData.setCharge(stack, SwordsData.getCharge(stack) + 1);
    }

    public int getNailTier(ItemStack stack) {
        return Math.max(0, Math.min(this.getCurrentSparkles(stack), 4));
    }

    private static ColorableParticleOption soulSparkle() {
        return new ColorableParticleOption("sparkle", 0.96f, 0.96f, 1f);
    }

    private static void playSound(ServerLevel level, Player player, SoundEvent sound, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, pitch);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity target && isValidTarget(player, target)) {
            addSoul(stack);
            if (!player.level().isClientSide())
                this.fallingStrike(player, target);
        }
        return false;
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0xeeeeee, true, 2.26F, ParticleTypes.ASH, 4);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int sparkleRow = tooltip.size();
        super.appendHoverText(stack, level, tooltip, flag);
        if (tooltip.size() > sparkleRow)
            tooltip.add(sparkleRow + 1, Component.translatable("item.wrathy_armament.pure_nail_tier" + this.getNailTier(stack)).withStyle(WrathyArmamentItems.TITLE_FORMAT));
    }

    @Override
    public void appendSwordsDesc(ItemStack stack, Level pLevel, List<Component> list) {
        addAbilityHeader(list, "pure_nail", "right_hand");
        addAbility(list, "pure_nail_hint", WrathyArmamentItems.DARK_GREY_TITLE_FORMAT, "pure_nail_falling_strike");
        list.add(CommonComponents.EMPTY);
        addAbility(list, "pure_nail_hint1", WrathyArmamentItems.DARK_GREY_TITLE_FORMAT, "pure_nail_pale_arc");
        list.add(CommonComponents.EMPTY);
        addAbility(list, "pure_nail_hint2", WrathyArmamentItems.DARK_GREY_TITLE_FORMAT, "pure_nail_mend");
        list.add(CommonComponents.EMPTY);
        list.add(counter("pure_nail_charge", SwordsData.getCharge(stack)));
    }
}