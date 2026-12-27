package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.MainFrameAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.server.SPSkillFeedback;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class WAInnateSkill extends WeaponInnateSkill {
    public static class Builder extends WeaponInnateSkill.Builder<Builder> {
        protected Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animation = () -> null;
        protected Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> crouchAttackAnimation = () -> null;
        protected Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> sneakAnimation = () -> null;
        protected boolean playsWithoutCooldown = false;

        public Builder(Function<Builder, ? extends Skill> constructor) {
            super(constructor);
        }

        public Builder setAnimation(Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animation) {
            this.animation = animation;
            return this;
        }

        public Builder setSneakAnimation(Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animation) {
            this.sneakAnimation = animation;
            return this;
        }

        public void setPlaysWithoutCooldown(boolean playsWithoutCooldown) {
            this.playsWithoutCooldown = playsWithoutCooldown;
        }

        public void setCrouchAttackAnimation(Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animation) {
            this.crouchAttackAnimation = animation;
        }
    }

    public static Builder createWAInnateBuilder() {
        return new Builder(WAInnateSkill::new).setCategory(SkillCategories.WEAPON_INNATE).setResource(Skill.Resource.NONE);
    }

    protected final Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animation;
    protected final Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> crouchAttackAnimation;
    protected final Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> sneakAnimation;
    protected final boolean playsWithoutCooldown;

    public WAInnateSkill(Builder builder) {
        super(builder);
        this.animation = builder.animation;
        this.crouchAttackAnimation = builder.crouchAttackAnimation;
        this.sneakAnimation = builder.sneakAnimation;
        this.playsWithoutCooldown = builder.playsWithoutCooldown;
    }

    @Override
    public boolean canExecute(SkillContainer container) {
        Player player = container.getExecutor().getOriginal();
        return super.canExecute(container) && !player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem());
    }

    @Override
    public void executeOnServer(SkillContainer container, CompoundTag args) {
        ServerPlayerPatch executor = container.getServerExecutor();
        if (executor.isHoldingAny()) {
            super.executeOnServer(container, args);
            return;
        }
        boolean sneaking = executor.getOriginal().isCrouching();
        this.castOnServer(executor, sneaking);
        SPSkillFeedback feedback = SPSkillFeedback.executed(container.getSlot());
        feedback.arguments().putBoolean("sneaking", sneaking);
        container.activate();
        EpicFightNetworkManager.sendToPlayer(feedback, executor.getOriginal());
    }

    public void castOnServer(ServerPlayerPatch executor, boolean sneaking) {
        Player player = executor.getOriginal();
        ItemStack stack = player.getMainHandItem();
        boolean wasOnCooldown = player.getCooldowns().isOnCooldown(stack.getItem());
        OnActionsTrigger.performRightClickAbility(player, stack, sneaking);
        AnimationManager.AnimationAccessor<? extends StaticAnimation> sneakClip = this.sneakAnimation.get();
        AnimationManager.AnimationAccessor<? extends StaticAnimation> clip = sneaking && sneakClip != null ? sneakClip : this.animation.get();
        if (clip != null && !wasOnCooldown && (this.playsWithoutCooldown || player.getCooldowns().isOnCooldown(stack.getItem())))
            executor.playAnimationSynchronized(clip, 0.0F);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void executeOnClient(SkillContainer container, CompoundTag args) {
        super.executeOnClient(container, args);
        this.castOnClient(container.getExecutor().getOriginal(), args);
    }

    @OnlyIn(Dist.CLIENT)
    public void castOnClient(Player player, CompoundTag args) {
        ItemStack stack = player.getMainHandItem();
        boolean sneaking = args.contains("sneaking") ? args.getBoolean("sneaking") : player.isCrouching();
        player.getCooldowns().removeCooldown(stack.getItem());
        OnActionsTrigger.performRightClickAbility(player, stack, sneaking);
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener listener) {
        super.onInitiate(container, listener);
        listener.registerEvent(EpicFightEventHooks.Player.COMBO_ATTACK, event -> this.onBasicAttack(event.getPlayerPatch()), this);
        listener.registerEvent(EpicFightEventHooks.Animation.START_ACTION, event -> this.onClientAction(container.getExecutor().getOriginal(), event.getAnimation()), this);
        listener.registerEvent(EpicFightEventHooks.Entity.DELIVER_DAMAGE_INCOME, event -> this.onAttackTarget(container.getServerExecutor(), event.getTarget()), this);
        listener.registerEvent(EpicFightEventHooks.Entity.DELIVER_DAMAGE_PRE, event -> this.onStrike(container.getServerExecutor(), event.getTarget()), this);
    }

    public void onBasicAttack(ServerPlayerPatch executor) {
        Player player = executor.getOriginal();
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof SwordLikeItem sword) || !player.isCrouching())
            return;
        Vec3 before = player.position();
        sword.leftClickAttack(player, stack);
        AnimationManager.AnimationAccessor<? extends StaticAnimation> clip = this.crouchAttackAnimation.get();
        if (clip != null && player.position().distanceToSqr(before) > 0.25D)
            executor.playAnimationSynchronized(clip, 0.0F);
    }

    public void onClientAction(Player player, AnimationManager.AnimationAccessor<? extends MainFrameAnimation> animation) {
        if (animation == null || !player.isLocalPlayer() || !(animation.get() instanceof AttackAnimation) || !player.isCrouching())
            return;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SwordLikeItem sword)
            sword.leftClickAttack(player, stack);
    }

    public void onAttackTarget(ServerPlayerPatch executor, LivingEntity target) {
        OnActionsTrigger.onAttackEntity(executor.getOriginal(), target);
    }

    public void onStrike(ServerPlayerPatch executor, LivingEntity target) {
        Player player = executor.getOriginal();
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SwordLikeItem sword)
            sword.onLeftClickEntity(stack, player, target);
    }

    @Override
    public List<Component> getTooltipOnItem(ItemStack stack, CapabilityItem cap, PlayerPatch<?> playerpatch) {
        List<Component> list = Lists.newArrayList();
        list.add(Component.translatable(this.getTranslationKey()).withStyle(ChatFormatting.WHITE));
        list.add(Component.translatable(this.getTranslationKey() + ".tooltip").withStyle(ChatFormatting.DARK_GRAY));
        return list;
    }
}
