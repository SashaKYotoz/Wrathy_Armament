package net.sashakyotoz.wrathy_armament.common.items.swords;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ZenithEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.WrathySwordExtraData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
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
        if (stack.get(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get()) == null)
            stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get(), new WrathySwordExtraData(0, 0));
        if (player.level() instanceof ServerLevel serverLevel && !player.getCooldowns().isOnCooldown(stack.getItem())) {
            if (getStateIndex(stack) > 2) {
                stack.set(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.DEFAULT);
                stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get(), new WrathySwordExtraData(
                        0, 0
                ));
                player.getCooldowns().addCooldown(stack.getItem(), 60);
            } else {
                zenithAbility(player, stack, serverLevel);
                stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
                stack.set(WrathyArmamentMiscRegs.WRATHY_SWORD_EXTRA_DATA.get(), new WrathySwordExtraData(0, getStateIndex(stack) + 1));
                timer = 30;
                player.getCooldowns().addCooldown(stack.getItem(), 10);
            }
        }
        playAnimAndEffects(player.level(), player, "zenith_in_hand_rolling", SoundEvents.BEACON_POWER_SELECT, null, true);
    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        if (pEntity instanceof Player player) {
            if (timer > 0)
                timer--;
            if (player.getInventory().contains(new ItemStack(WrathyArmamentItems.ZENITH.get()))) {
                ItemStack stack = player.getInventory().getItem(player.getInventory().findSlotMatchingItem(pStack));
                if (stack.get(DataComponents.CUSTOM_MODEL_DATA) != null && stack.get(DataComponents.CUSTOM_MODEL_DATA).value() == 1 && timer <= 0)
                    stack.set(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.DEFAULT);
            }
        }
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {

    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return new SwingParticleHolder(WrathyArmamentMiscRegs.ZENITH_WAY.get(), 1.6f);
    }

    private void zenithAbility(Player player, ItemStack stack, ServerLevel level) {
        ZenithEntity zenith = new ZenithEntity(level, player, getStateIndex(stack), stack);
        zenith.setOwner(player);
        zenith.moveTo(player.getOnPos().above(2).getCenter());
        zenith.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 1.0F);
        level.addFreshEntity(zenith);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return super.getDefaultAttributeModifiers(stack)
                .withModifierAdded(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 14 + getSparkles(stack) / 2f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, context, list, flag);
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