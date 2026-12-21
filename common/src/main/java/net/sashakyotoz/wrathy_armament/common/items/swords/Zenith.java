package net.sashakyotoz.wrathy_armament.common.items.swords;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ZenithEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Zenith extends SwordLikeItem {
    private int timer;

    public Zenith(Properties properties) {
        super(properties);
    }

    @Override
    public void leftClickAttack(Player player, ItemStack stack) {

    }

    @Override
    public void rightClick(Player player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(stack.getItem()))
            return;
        playAnimAndEffects(player.level(), player, "zenith_in_hand_rolling", SoundEvents.BEACON_POWER_SELECT, null, true);
        if (player.level() instanceof ServerLevel serverLevel) {
            if (stack.getOrCreateTag().getInt("ZenithIndex") > 2) {
                zenithAbility(player, stack, serverLevel);
                stack.getOrCreateTag().putDouble("CustomModelData", 0);
                stack.getOrCreateTag().putInt("ZenithIndex", 0);
                player.getCooldowns().addCooldown(stack.getItem(), 30);
            } else {
                zenithAbility(player, stack, serverLevel);
                stack.getOrCreateTag().putDouble("CustomModelData", 1);
                stack.getOrCreateTag().putInt("ZenithIndex", stack.getOrCreateTag().getInt("ZenithIndex") + 1);
                timer = 30;
                player.getCooldowns().addCooldown(stack.getItem(), 10);
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        if (pEntity instanceof Player player) {
            if (timer > 0)
                timer--;
            if (player.getInventory().contains(new ItemStack(WrathyArmamentItems.ZENITH.get()))) {
                ItemStack stack = player.getInventory().getItem(player.getInventory().findSlotMatchingItem(new ItemStack(WrathyArmamentItems.ZENITH.get())));
                if (stack.getOrCreateTag().getDouble("CustomModelData") == 1 && timer <= 0)
                    stack.getOrCreateTag().putDouble("CustomModelData", 0);
            }
        }
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {

    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0x604CBD, true, 1.96F, WrathyArmamentMiscRegistries.ZENITH_WAY.get(), 1.0F, 2).streaked();
    }

    private void zenithAbility(Player player, ItemStack stack, ServerLevel level) {
        ZenithEntity zenith = new ZenithEntity(level, player, stack.getOrCreateTag().getInt("ZenithIndex"));
        zenith.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 1.0F);
        level.addFreshEntity(zenith);
    }

    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.MAINHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.putAll(super.getDefaultAttributeModifiers(slot));
            builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 15 + getCurrentSparkles(stack) / 2f, AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.8, AttributeModifier.Operation.ADDITION));
            return builder.build();
        }
        return super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public void appendSwordsDesc(ItemStack itemstack, Level world, List<Component> list) {
        itemstack.getOrCreateTag().putDouble("CustomModelData", 0);
        list.add(Component.translatable("item.wrathy_armament.game.zenith").withStyle(WrathyArmamentItems.TITLE_FORMAT).withStyle(ChatFormatting.ITALIC));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.abilities").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.right_hand").withStyle(WrathyArmamentItems.DARK_GREY_TITLE_FORMAT));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.zenith_hint").withStyle(WrathyArmamentItems.PURPLE_TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.zenith_ability").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(CommonComponents.EMPTY);
    }
}