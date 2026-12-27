package net.sashakyotoz.wrathy_armament.common.items;

import net.lcc.sollib.api.client.render.item.IAddedBarItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.anitexlib.api.common.item.IEntityTickItem;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.common.compat.WACompatHooks;
import net.sashakyotoz.wrathy_armament.common.items.data.ModRarity;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.common.items.data.WeaponTooltip;
import net.sashakyotoz.wrathy_armament.common.items.data.XPTiers;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class SwordLikeItem extends Item implements IEntityTickItem, IAddedBarItem {
    private final double attackDamage;
    private final double attackSpeed;

    public SwordLikeItem(Properties properties, double attackDamage, double attackSpeed) {
        super(properties);
        this.attackDamage = attackDamage;
        this.attackSpeed = attackSpeed;
    }

    public void rightClickBlock(Player player, ItemStack stack) {
    }

    public void leftClickAttack(Player player, ItemStack stack) {
    }

    public void rightClick(Player player, ItemStack stack) {
    }

    public void rightClickOnShiftClick(Player player, ItemStack stack) {
    }

    public boolean canAttackBlock(BlockState state, Level level, BlockPos blockPos, Player player) {
        return !player.isCreative();
    }

    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB)) {
            return 15.0F;
        } else {
            return state.is(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1.0F;
        }
    }

    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, entity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(Blocks.COBWEB);
    }

    public abstract @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack);

    public boolean hurtEnemy(ItemStack stack, LivingEntity livingEntity, LivingEntity entity) {
        stack.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
        if (getCurrentSparkles(stack) < 6 && getStoredXP(stack) < XPTiers.XP_FOR_FIFTH_TIER.getNeededXP() * 1.5f)
            setStoredXP(stack, getStoredXP(stack) + entity.getRandom().nextInt(1, 11));
        return true;
    }

    public void playAnimAndEffects(Level level, Player player, String animName, SoundEvent event, @Nullable ParticleOptions options, boolean flag) {
        OnActionsTrigger.playPlayerAnimation(level, player, animName, flag);
        player.playSound(event);
        if (options != null)
            OnActionsTrigger.addParticles(options, level, player.getX(), player.getY() + 0.25, player.getZ(), player.getRandom().nextInt(12) / 10f + 0.5f);
    }

    protected static InteractionResultHolder<ItemStack> startCharging(Player player, InteractionHand hand) {
        if (WACompatHooks.isAbilityInputTakenOver(player))
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        player.startUsingItem(hand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, player.getItemInHand(hand));
    }

    protected static void damageBlade(Level level, ItemStack stack) {
        if (level instanceof ServerLevel serverLevel)
            stack.hurtAndBreak(1, serverLevel, null, item -> {
            });
    }

    public int getCurrentSparkles(ItemStack stack) {
        return SwordsData.getSparkles(stack);
    }

    public int getStoredXP(ItemStack stack) {
        return SwordsData.getExperience(stack);
    }

    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        builder.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, this.attackDamage + this.getBonusDamage(stack), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        builder.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, this.attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        this.addExtraModifiers(builder, stack);
        return builder.build();
    }

    protected float getBonusDamage(ItemStack stack) {
        return getCurrentSparkles(stack) / 2f;
    }

    protected void addExtraModifiers(ItemAttributeModifiers.Builder builder, ItemStack stack) {
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return false;
    }

    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
    }

    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.SHARPNESS) ? Config.canSharpnessBeApplied.get() : enchantment.value().canEnchant(stack);
    }

    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return Config.canSharpnessBeApplied.get() || EnchantmentHelper.getEnchantmentsForCrafting(book).keySet().stream().noneMatch(enchantment -> enchantment.is(Enchantments.SHARPNESS));
    }

    @Override
    public Component getName(ItemStack stack) {
        WeaponTooltip tooltip = WeaponTooltip.of(this);
        return super.getName(stack).copy().withStyle(tooltip == null ? ModRarity.LEGENDARY_STYLE : ModRarity.LEGENDARY_STYLE.withColor(tooltip.color()));
    }

    public void setStoredXP(ItemStack stack, int value) {
        SwordsData.setExperience(stack, value);
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pContext, pTooltipComponents, pIsAdvanced);
        WeaponTooltip tooltip = WeaponTooltip.of(this);
        if (tooltip != null)
            tooltip.append(this, pStack, pTooltipComponents);
    }

    @Override
    public void onTick(Level level, ItemEntity itemEntity) {
        if (getCurrentSparkles(itemEntity.getItem()) < 5
                && getStoredXP(itemEntity.getItem()) > XPTiers.values()[getCurrentSparkles(itemEntity.getItem())].getNeededXP()
                && itemEntity.tickCount % 10 == 0
                && itemEntity.level().isClientSide())
            OnActionsTrigger.addParticles(new ColorableParticleOption("sparkle", 1f, 0.75f, 0.5f), level, itemEntity.getX(), itemEntity.getY() + 0.125f, itemEntity.getZ(), 2f);
    }

    @Override
    public boolean shouldAddBarRender(ItemStack stack) {
        return getCurrentSparkles(stack) < 5 && getStoredXP(stack) > XPTiers.values()[getCurrentSparkles(stack)].getNeededXP();
    }

    @Override
    public float getAddedBarFullness(ItemStack stack) {
        return Math.min((float) getStoredXP(stack) / XPTiers.values()[getCurrentSparkles(stack)].getNeededXP(), 1);
    }

    @Override
    public int getAddedBarColor(ItemStack stack) {
        return MapColor.COLOR_ORANGE.col;
    }
}