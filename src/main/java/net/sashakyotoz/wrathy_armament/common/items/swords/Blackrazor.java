package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.BlackrazorData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Blackrazor extends SwordLikeItem {
    public Blackrazor(Properties properties) {
        super(properties);
    }

    @Override
    public void leftClickAttack(Player player, ItemStack stack) {

    }

    @Override
    public void rightClick(Player player, ItemStack stack) {

    }
    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        if (getCharge(stack) > 1) {
            setCharge(stack,-1);
            player.playSound(SoundEvents.FOX_EAT, 2, player.getRandom().nextIntBetweenInclusive(15, 35) * 0.1f);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
            player.getCooldowns().addCooldown(stack.getItem(), 300);
            CapturedSoulParticleOption option = new CapturedSoulParticleOption(new EntityPositionSource(player, 10), 50, 0.25f, 0.25f, 0.25f);
            if (player.level() instanceof ServerLevel level)
                level.sendParticles(option, player.getX(), player.getY(), player.getZ(), 3, 0, 0, 0, 1);
        }
    }
    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return new SwingParticleHolder(ParticleTypes.SOUL, 1.8f);
    }
    public int getHungryTimer(ItemStack stack) {
        if (stack.get(WrathyArmamentMiscRegs.BLACKRAZOR_DATA.get()) == null)
            stack.set(WrathyArmamentMiscRegs.BLACKRAZOR_DATA.get(), new BlackrazorData( 0));
        return stack.get(WrathyArmamentMiscRegs.BLACKRAZOR_DATA.get()).hungryTimer();
    }

    public void setHungryTimer(ItemStack stack, int value) {
        stack.set(WrathyArmamentMiscRegs.BLACKRAZOR_DATA, new BlackrazorData(getHungryTimer(stack) + value));
    }
    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
        if (pEntity instanceof LivingEntity entity && entity.tickCount % 20 == 0) {
            if (getHungryTimer(pStack) > 0)
                setHungryTimer(pStack,-1);
            else {
                if (getCharge(pStack) > 2) {
                    setCharge(pStack,-2);
                    setHungryTimer(pStack,200);
                } else {
                    entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 2));
                    entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 2));
                    entity.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));
                    setHungryTimer(pStack,180);
                }
            }
        }
    }
    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return super.getDefaultAttributeModifiers(stack)
                .withModifierAdded(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID,12 + getSparkles(stack) / 2f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID,-2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, context, list, flag);
        MutableComponent charge = Component.translatable("item.wrathy_armament.frostmourne_charge");
        charge.withStyle(WrathyArmamentItems.TITLE_FORMAT);
        charge.append(CommonComponents.SPACE).append(Component.translatable("" + getCharge(itemstack)));
        MutableComponent hungryTimer = Component.translatable("item.wrathy_armament.blackrazor_hungry_timer");
        hungryTimer.withStyle(WrathyArmamentItems.TITLE_FORMAT);
        hungryTimer.append(CommonComponents.SPACE).append(Component.translatable("" + getHungryTimer(itemstack)));
        list.add(Component.translatable("item.wrathy_armament.game.blackrazor").withStyle(WrathyArmamentItems.TITLE_FORMAT).withStyle(ChatFormatting.ITALIC));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.abilities").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.left_hand").withStyle(WrathyArmamentItems.DARK_GREY_TITLE_FORMAT));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.blackrazor_hint").withStyle(WrathyArmamentItems.PURPLE_TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.blackrazor_attack").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(charge);
        list.add(CommonComponents.EMPTY);
        list.add(hungryTimer);
    }
}