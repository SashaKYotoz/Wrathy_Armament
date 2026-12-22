package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Blackrazor extends SwordLikeItem {
    public Blackrazor(Properties properties) {
        super(properties, 12, -2.4);
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        if (SwordsData.getCharge(player.getMainHandItem()) > 1) {
            SwordsData.setCharge(player.getMainHandItem(), SwordsData.getCharge(player.getMainHandItem()) - 1);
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
        return SwingParticleHolder.ribbon(0x4B2A6B, false, 2.26F, ParticleTypes.SOUL, 4);
    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
        if (pEntity instanceof LivingEntity entity && entity.tickCount % 20 == 0) {
            if (SwordsData.getHungryTimer(pStack) > 0)
                SwordsData.setHungryTimer(pStack, SwordsData.getHungryTimer(pStack) - 1);
            else {
                if (SwordsData.getCharge(pStack) > 2) {
                    SwordsData.setCharge(pStack, SwordsData.getCharge(pStack) - 2);
                    SwordsData.setHungryTimer(pStack, 180);
                } else {
                    entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 2));
                    entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 2));
                    entity.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));
                    SwordsData.setHungryTimer(pStack, 180);
                }
            }
        }
    }

    @Override
    public void appendSwordsDesc(ItemStack stack, Level pLevel, List<Component> list) {
        addAbilityHeader(list, "blackrazor", "left_hand");
        addAbility(list, "blackrazor_hint", WrathyArmamentItems.PURPLE_TITLE_FORMAT, "blackrazor_attack");
        list.add(counter("frostmourne_charge", SwordsData.getCharge(stack)));
        list.add(CommonComponents.EMPTY);
        list.add(counter("blackrazor_hungry_timer", stack.getOrCreateTag().getInt("hungryTimer")));
    }
}