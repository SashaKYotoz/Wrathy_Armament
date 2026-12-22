package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
    private static final int THROWN_MODEL_TICKS = 30;

    public Zenith(Properties properties) {
        super(properties, 15, -2.8);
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
                stack.getOrCreateTag().putLong("ThrownModelUntil", serverLevel.getGameTime() + THROWN_MODEL_TICKS);
                player.getCooldowns().addCooldown(stack.getItem(), 10);
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        if (!pLevel.isClientSide() && pStack.hasTag() && pStack.getTag().getDouble("CustomModelData") == 1
                && pLevel.getGameTime() >= pStack.getTag().getLong("ThrownModelUntil"))
            pStack.getTag().putDouble("CustomModelData", 0);
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0x604CBD, true, 1.96F, WrathyArmamentMiscRegistries.ZENITH_WAY.get(), 2).streaked();
    }

    private void zenithAbility(Player player, ItemStack stack, ServerLevel level) {
        ZenithEntity zenith = new ZenithEntity(level, player, stack.getOrCreateTag().getInt("ZenithIndex"));
        zenith.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 1.0F);
        level.addFreshEntity(zenith);
    }

    @Override
    public void appendSwordsDesc(ItemStack itemstack, Level world, List<Component> list) {
        addAbilityHeader(list, "zenith", "right_hand");
        addAbility(list, "zenith_hint", WrathyArmamentItems.PURPLE_TITLE_FORMAT, "zenith_ability");
        list.add(CommonComponents.EMPTY);
    }
}