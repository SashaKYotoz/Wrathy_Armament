package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.client.KeyMapping;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.client.input.EpicFightKeyMappings;
import yesman.epicfight.network.server.SPSkillFeedback;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.modules.ChargeableSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

import java.util.function.Supplier;

public class WAChargeableInnateSkill extends WAInnateSkill implements ChargeableSkill {
    public static final int NO_OUTCOME = 0;

    public interface ChargeHandler {
        default boolean canStart(Player player, ItemStack stack, boolean sneaking) {
            return true;
        }

        void holdTick(Player player, ItemStack stack, int chargeTicks);

        int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking);

        void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome);

        @Nullable
        AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome);

        @Nullable
        default AnimationManager.AnimationAccessor<? extends StaticAnimation> chargingClip(boolean sneaking) {
            return null;
        }
    }

    public static class ChargeBuilder extends WAInnateSkill.Builder {
        protected Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> chargingAnimation = () -> null;
        protected int maxChargeTicks = 100;
        protected ChargeHandler handler;

        public ChargeBuilder() {
            super(builder -> new WAChargeableInnateSkill((ChargeBuilder) builder));
        }

        public ChargeBuilder setChargingAnimation(Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animation) {
            this.chargingAnimation = animation;
            return this;
        }

        public ChargeBuilder setMaxChargeTicks(int ticks) {
            this.maxChargeTicks = ticks;
            return this;
        }

        public ChargeBuilder setHandler(ChargeHandler handler) {
            this.handler = handler;
            return this;
        }
    }

    public static ChargeBuilder createWAChargeableBuilder() {
        ChargeBuilder builder = new ChargeBuilder();
        builder.setCategory(SkillCategories.WEAPON_INNATE).setResource(Skill.Resource.NONE).setActivateType(Skill.ActivateType.HELD);
        return builder;
    }

    protected final Supplier<AnimationManager.AnimationAccessor<? extends StaticAnimation>> chargingAnimation;
    protected final int maxChargeTicks;
    protected final ChargeHandler handler;

    public WAChargeableInnateSkill(ChargeBuilder builder) {
        super(builder);
        this.chargingAnimation = builder.chargingAnimation;
        this.maxChargeTicks = builder.maxChargeTicks;
        this.handler = builder.handler;
    }

    @Override
    public boolean canExecute(SkillContainer container) {
        PlayerPatch<?> executor = container.getExecutor();
        Player player = executor.getOriginal();
        return super.canExecute(container) && (executor.isHoldingAny() || this.handler.canStart(player, player.getMainHandItem(), player.isShiftKeyDown()));
    }

    @Override
    public void castOnServer(ServerPlayerPatch executor, boolean sneaking) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void castOnClient(Player player, CompoundTag args) {
        if (args.contains("outcome"))
            this.handler.releaseClient(player, player.getMainHandItem(), args.getInt("chargingTicks"), args.getInt("outcome"));
    }

    @Override
    public int getAllowedMaxChargingTicks() {
        return this.maxChargeTicks;
    }

    @Override
    public int getMaxChargingTicks() {
        return this.maxChargeTicks;
    }

    @Override
    public int getMinChargingTicks() {
        return 0;
    }

    @Override
    public void startHolding(SkillContainer container) {
        if (container.getExecutor().isLogicalClient())
            return;
        AnimationManager.AnimationAccessor<? extends StaticAnimation> clip = this.handler.chargingClip(container.getExecutor().getOriginal().isCrouching());
        if (clip == null)
            clip = this.chargingAnimation.get();
        if (clip != null)
            container.getServerExecutor().playAnimationSynchronized(clip, 0.0F);
    }

    public void stopChargingClips(PlayerPatch<?> executor) {
        AnimationManager.AnimationAccessor<? extends StaticAnimation> clip = this.chargingAnimation.get();
        if (clip != null)
            executor.stopPlaying(clip);
        AnimationManager.AnimationAccessor<? extends StaticAnimation> standing = this.handler.chargingClip(false);
        if (standing != null)
            executor.stopPlaying(standing);
        AnimationManager.AnimationAccessor<? extends StaticAnimation> sneaking = this.handler.chargingClip(true);
        if (sneaking != null)
            executor.stopPlaying(sneaking);
    }

    @Override
    public void holdTick(SkillContainer container) {
        ChargeableSkill.super.holdTick(container);
        PlayerPatch<?> executor = container.getExecutor();
        Player player = executor.getOriginal();
        this.handler.holdTick(player, player.getMainHandItem(), executor.getChargingTicks());
    }

    @Override
    public void resetHolding(SkillContainer container) {
        ChargeableSkill.super.resetHolding(container);
        this.stopChargingClips(container.getExecutor());
    }

    @Override
    public void onStopHolding(SkillContainer container, SPSkillFeedback feedback) {
        ServerPlayerPatch executor = container.getServerExecutor();
        Player player = executor.getOriginal();
        int chargeTicks = executor.getAccumulatedChargeTicks();
        int outcome = this.handler.release(player, player.getMainHandItem(), chargeTicks, player.isCrouching());
        feedback.arguments().putInt("outcome", outcome);
        AnimationManager.AnimationAccessor<? extends StaticAnimation> clip = this.handler.clip(outcome);
        if (clip != null)
            executor.playAnimationSynchronized(clip, 0.0F);
        else
            this.stopChargingClips(executor);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public KeyMapping getKeyMapping() {
        return EpicFightKeyMappings.WEAPON_INNATE_SKILL;
    }
}
