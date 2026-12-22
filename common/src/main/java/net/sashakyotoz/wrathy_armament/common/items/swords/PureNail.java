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

public class PureNail extends SwordLikeItem {
    public PureNail(Properties properties) {
        super(properties, 11, -2.2);
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {

    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0xeeeeee, true, 2.26F, ParticleTypes.ASH, 4);
    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);

    }

    @Override
    public void appendSwordsDesc(ItemStack stack, Level pLevel, List<Component> list) {
        addAbilityHeader(list, "pure_nail", "right_hand");
        addAbility(list, "pure_nail_hint", WrathyArmamentItems.AQUA_TITLE_FORMAT, "pure_nail_falling_strike");
        list.add(CommonComponents.EMPTY);
        addAbility(list, "pure_nail_hint1", WrathyArmamentItems.AQUA_TITLE_FORMAT, "pure_nail_pale_arc");
        list.add(CommonComponents.EMPTY);
        addAbility(list, "pure_nail_hint2", WrathyArmamentItems.AQUA_TITLE_FORMAT, "pure_nail_mend");
        list.add(CommonComponents.EMPTY);
        list.add(counter("pure_nail_charge", SwordsData.getCharge(stack)));
    }
}