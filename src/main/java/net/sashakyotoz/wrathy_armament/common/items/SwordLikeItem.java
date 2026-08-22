package net.sashakyotoz.wrathy_armament.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.anitexlib.api.common.item.IEntityTickItem;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.items.data.WrathySwordData;
import net.sashakyotoz.wrathy_armament.common.items.data.WrathySwordExtraData;
import net.sashakyotoz.wrathy_armament.common.items.data.XPTiers;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class SwordLikeItem extends Item implements IEntityTickItem {
    public static final ResourceLocation SWIFTNESS_MODIFIER = WrathyArmament.MOD.makeID("swiftness_modifier");
    public static final ResourceLocation MAX_HEALTH_MODIFIER = WrathyArmament.MOD.makeID("max_health_modifier");
    public static final ResourceLocation GRAVITY_MODIFIER = WrathyArmament.MOD.makeID("gravity_modifier");

    public SwordLikeItem(Properties properties) {
        super(properties.component(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get(), new WrathySwordData(0, 0)));
    }

    public void rightClickBlock(Player player, ItemStack stack) {
    }

    public abstract void leftClickAttack(Player player, ItemStack stack);

    public abstract void rightClick(Player player, ItemStack stack);

    public abstract void rightClickOnShiftClick(Player player, ItemStack stack);

    public boolean canAttackBlock(BlockState state, Level level, BlockPos blockPos, Player player) {
        return !player.isCreative();
    }

    public void playAnimAndEffects(Level level, Player player, String animName, SoundEvent event, @Nullable ParticleOptions options, boolean flag) {
        OnActionsTrigger.playPlayerAnimation(level, player, animName, flag);
        player.playSound(event);
        if (options != null)
            OnActionsTrigger.addParticles(options, level, player.getX(), player.getY() + 0.25, player.getZ(), player.getRandom().nextInt(12) / 10f + 0.5f);
    }

    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB)) {
            return 15.0F;
        } else {
            return state.is(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1.0F;
        }
    }

    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (state.getDestroySpeed(level, pos) != 0.0F)
            stack.hurtAndBreak(2, entity, EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(Blocks.COBWEB);
    }

    public boolean hurtEnemy(ItemStack stack, LivingEntity livingEntity, LivingEntity entity) {
        stack.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
        if (getSparkles(stack) < 6 && getStoredXP(stack) < XPTiers.XP_FOR_FIFTH_TIER.getNeededXP() * 1.5f)
            setStoredXP(stack, getStoredXP(stack) + entity.getRandom().nextInt(1, 11));
        return true;
    }

    public int getSparkles(ItemStack stack) {
        if (stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get()) == null)
            stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get(), new WrathySwordData(0, 0));
        return getSwordData(stack).sparkles();
    }

    public int getStoredXP(ItemStack stack) {
        return stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get()) == null ? 0 : getSwordData(stack).swordExperience();
    }

    public int getStateIndex(ItemStack stack) {
        return stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get()) == null ? 0 : getSwordExtraData(stack).stateIndex();
    }

    public int getCharge(ItemStack stack) {
        if (stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get()) == null)
            stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get(), new WrathySwordExtraData(0, 0));
        return getSwordExtraData(stack).charge();
    }

    public void setCharge(ItemStack stack, int value) {
        stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA, new WrathySwordExtraData(getCharge(stack) + value, getStateIndex(stack)));
    }

    public abstract @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack);

    public void setStoredXP(ItemStack stack, int value) {
        stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA, new WrathySwordData(this.getSwordData(stack).sparkles(), this.getSwordData(stack).swordExperience() + value));
    }

    public void setSparkles(ItemStack stack, int value) {
        stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA, new WrathySwordData(this.getSwordData(stack).sparkles() + value, this.getSwordData(stack).swordExperience()));
    }

    public WrathySwordData getSwordData(ItemStack stack) {
        if (stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get()) == null)
            stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get(), new WrathySwordData(0, 0));
        return stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_DATA.get());
    }

    public WrathySwordExtraData getSwordExtraData(ItemStack stack) {
        if (stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get()) == null)
            stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get(), new WrathySwordExtraData(0, 0));
        return stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get());
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext context, List<Component> pTooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(pStack, context, pTooltipComponents, tooltipFlag);
        if (getSparkles(pStack) == 0)
            setSparkles(pStack, 0);
        int sparkles = Math.min(getSparkles(pStack), 5);
        MutableComponent sparkleOnItem = Component.literal("*".repeat(Math.max(0, sparkles))).withStyle(ChatFormatting.GOLD).append(Component.literal("*".repeat(Math.max(0, 5 - sparkles))).withStyle(ChatFormatting.DARK_GRAY));
        pTooltipComponents.add(sparkleOnItem);
        pTooltipComponents.add(CommonComponents.EMPTY);
    }

    @Override
    public void onTick(Level level, ItemEntity itemEntity) {
        if (getStoredXP(itemEntity.getItem()) > XPTiers.values()[getSparkles(itemEntity.getItem())].getNeededXP() && itemEntity.tickCount % 5 == 0)
            OnActionsTrigger.addParticles(new ColorableParticleOption("sparkle", 1f, 1f, 1f), level, itemEntity.getOnPos().getCenter().x, itemEntity.getY() - 0.25f, itemEntity.getOnPos().getCenter().z, 2f);
    }
}