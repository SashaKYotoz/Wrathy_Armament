package net.sashakyotoz.wrathy_armament.common.items;

import com.google.common.collect.ImmutableMultimap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import com.google.common.collect.Multimap;
import net.sashakyotoz.wrathy_armament.common.items.data.ModRarity;
import net.lcc.sollib.api.client.render.item.IAddedBarItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Vanishable;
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
import net.sashakyotoz.wrathy_armament.common.items.data.XPTiers;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class SwordLikeItem extends Item implements Vanishable, IEntityTickItem, IAddedBarItem {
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
            stack.hurtAndBreak(2, entity, (entity1) -> entity1.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
        return true;
    }

    public boolean isCorrectToolForDrops(BlockState state) {
        return state.is(Blocks.COBWEB);
    }

    public abstract @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack);

    public boolean hurtEnemy(ItemStack stack, LivingEntity livingEntity, LivingEntity entity) {
        stack.hurtAndBreak(1, entity, (entity1) -> entity1.broadcastBreakEvent(EquipmentSlot.MAINHAND));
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

    protected static void damageBlade(ItemStack stack) {
        if (stack.hurt(1, RandomSource.create(), null)) {
            stack.shrink(1);
            stack.setDamageValue(0);
        }
    }

    protected static void setModelData(ItemStack stack, double value) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains("CustomModelData", Tag.TAG_DOUBLE) || tag.getDouble("CustomModelData") != value)
            tag.putDouble("CustomModelData", value);
    }

    public int getCurrentSparkles(ItemStack stack) {
        return stack.getOrCreateTag().getInt("Sparkles");
    }

    public int getStoredXP(ItemStack stack) {
        return stack.getOrCreateTag().getInt("CombatExperience");
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND)
            return this.getDefaultAttributeModifiers(slot);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(this.getDefaultAttributeModifiers(slot));
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", this.attackDamage + this.getBonusDamage(stack), AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", this.attackSpeed, AttributeModifier.Operation.ADDITION));
        this.addExtraModifiers(builder, stack);
        return builder.build();
    }

    protected float getBonusDamage(ItemStack stack) {
        return getCurrentSparkles(stack) / 2f;
    }

    protected void addExtraModifiers(ImmutableMultimap.Builder<Attribute, AttributeModifier> builder, ItemStack stack) {
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
        return this.getAttributeModifiers(slot, stack);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return false;
    }

    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
    }

    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment.category.canEnchant(stack.getItem()) && Config.canSharpnessBeApplied.get();
    }

    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return EnchantmentHelper.getEnchantments(book).containsKey(Enchantments.SHARPNESS) ? Config.canSharpnessBeApplied.get() : true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(ModRarity.LEGENDARY_STYLE);
    }

    public void setStoredXP(ItemStack stack, int value) {
        stack.getOrCreateTag().putInt("CombatExperience", value);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);

        if (!pStack.getOrCreateTag().contains("Sparkles"))
            pStack.getOrCreateTag().putInt("Sparkles", 0);
        int sparkles = Math.min(getCurrentSparkles(pStack), 5);
        MutableComponent sparkleOnItem = Component.literal("❇".repeat(Math.max(0, sparkles))).withStyle(ChatFormatting.GOLD).append(Component.literal("❇".repeat(Math.max(0, 5 - sparkles))).withStyle(ChatFormatting.DARK_GRAY));
        pTooltipComponents.add(sparkleOnItem);
        pTooltipComponents.add(CommonComponents.EMPTY);
        if (Screen.hasShiftDown())
            appendSwordsDesc(pStack, pLevel, pTooltipComponents);
        else
            pTooltipComponents.add(getShiftTooltip());
    }

    protected static void addAbilityHeader(List<Component> list, @Nullable String originGame, String hand) {
        if (originGame != null) {
            list.add(description("game." + originGame, WrathyArmamentItems.TITLE_FORMAT).withStyle(ChatFormatting.ITALIC));
            list.add(CommonComponents.EMPTY);
        }
        list.add(description("abilities", WrathyArmamentItems.TITLE_FORMAT));
        list.add(description(hand, WrathyArmamentItems.DARK_GREY_TITLE_FORMAT));
        list.add(CommonComponents.EMPTY);
    }

    protected static void addAbility(List<Component> list, String hint, ChatFormatting hintColor, String ability) {
        list.add(description(hint, hintColor));
        list.add(description(ability, WrathyArmamentItems.TITLE_FORMAT));
    }

    protected static Component counter(String name, Object value) {
        return description(name, WrathyArmamentItems.TITLE_FORMAT).append(CommonComponents.SPACE).append(Component.translatable("" + value));
    }

    private static MutableComponent description(String name, ChatFormatting color) {
        return Component.translatable("item.wrathy_armament." + name).withStyle(color);
    }

    public abstract void appendSwordsDesc(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents);

    @Override
    public void onTick(Level level, ItemEntity itemEntity) {
        if (getCurrentSparkles(itemEntity.getItem()) < 5
                && getStoredXP(itemEntity.getItem()) > XPTiers.values()[getCurrentSparkles(itemEntity.getItem())].getNeededXP()
                && itemEntity.tickCount % 10 == 0
                && itemEntity.level().isClientSide())
            OnActionsTrigger.addParticles(new ColorableParticleOption("sparkle", 1f, 0.75f, 0.5f), level, itemEntity.getX(), itemEntity.getY() + 0.125f, itemEntity.getZ(), 2f);
    }

    private Component getShiftTooltip() {
        return Component.translatable("tooltip.press_shift").withStyle(ChatFormatting.DARK_GRAY);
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