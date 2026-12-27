package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.platform.WAPlatform;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public class HalfZatoichi extends SwordLikeItem {
    private final Map<Player, Integer> drawnTicks = new WeakHashMap<>();

    public HalfZatoichi(Properties properties) {
        super(properties, 10.5, -2.2);
    }

    @Override
    public void rightClick(Player player, ItemStack stack) {
        if (SwordsData.getCharge(stack) > 0) {
            for (int i = -3; i < 3; i++) {
                player.level().addParticle(new ColorableParticleOption("sparkle", 0.1f, 0.1f, 0.1f), player.getX() + i / 2f, player.getY() + 1 + i / 2f, player.getZ() + i / 2f,
                        OnActionsTrigger.getXVector(3, player.getYRot()), 0.125f, OnActionsTrigger.getZVector(3, player.getYRot()));
            }
            player.setDeltaMovement(OnActionsTrigger.getXVector(3, player.getYRot()), 0.125f, OnActionsTrigger.getZVector(3, player.getYRot()));
            SwordsData.setCharge(stack, SwordsData.getCharge(stack) - 1);
            player.getCooldowns().addCooldown(stack.getItem(), 100);
        }
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        if (!player.level().isClientSide()) {
            int currentCharge = SwordsData.getCharge(stack);
            if (currentCharge > 2) {
                OnActionsTrigger.addParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, player.level(),
                        player.getX(), player.getY() + 1, player.getZ(), 2);

                boolean nextAdrenalinState = !SwordsData.isInAdrenalinMode(stack);
                SwordsData.setInAdrenalinMode(stack, nextAdrenalinState);

                if (!nextAdrenalinState)
                    player.heal(1.0F);
                else
                    SwordsData.setCharge(stack, currentCharge - 2);

                player.getCooldowns().addCooldown(stack.getItem(), 200);
            }
        }
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(0xF0E68C, true, 1.9F, ParticleTypes.ELECTRIC_SPARK, 1);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean variable) {
        int charge = SwordsData.getCharge(stack);
        if (!level.isClientSide() && entity instanceof Player player) {
            if (player.getMainHandItem().is(WrathyArmamentItems.HALF_ZATOICHI.get()))
                drawnTicks.merge(player, 1, Integer::sum);
            else if (charge > 0 && drawnTicks.getOrDefault(player, 0) > 5) {
                player.hurt(player.damageSources().generic(), 2 + charge);
                drawnTicks.remove(player);
                SwordsData.setCharge(stack, 0);
            }
        }
        if (!level.isClientSide() && entity instanceof Player player && player.getMainHandItem() == stack
                && SwordsData.isInAdrenalinMode(stack) && player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
        SwordsData.setModelData(stack, charge > 0 ? 1 : 0);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (SwordsData.getCharge(stack) < 7 + getCurrentSparkles(stack))
            SwordsData.setCharge(stack, SwordsData.getCharge(stack) + 1);
        return false;
    }

    @Override
    protected void addExtraModifiers(ItemAttributeModifiers.Builder builder, ItemStack stack) {
        if (SwordsData.isInAdrenalinMode(stack)) {
            builder.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(WrathyArmament.makeId("adrenalin_speed"), 0.2 + getCurrentSparkles(stack) / 20f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            builder.add(Attributes.MAX_HEALTH, new AttributeModifier(WrathyArmament.makeId("adrenalin_health"), -6.0 + getCurrentSparkles(stack), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            WAPlatform.INSTANCE.gravityAttribute().ifPresent(gravity ->
                    builder.add(gravity, new AttributeModifier(WrathyArmament.makeId("adrenalin_gravity"), -0.02f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND));
        }
    }
}