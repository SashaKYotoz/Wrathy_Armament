package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.ZatoichiData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HalfZatoichi extends SwordLikeItem {
    private int timer;

    public HalfZatoichi(Properties properties) {
        super(properties);
    }

    @Override
    public void leftClickAttack(Player player, ItemStack stack) {
    }

    @Override
    public void rightClick(Player player, ItemStack stack) {
        if (getData(stack).charge() > 0) {
            for (int i = -3; i < 3; i++) {
                player.level().addParticle(new ColorableParticleOption("sparkle", 0.1f, 0.1f, 0.1f), player.getX() + i / 2f, player.getY() + 1 + i / 2f, player.getZ() + i / 2f,
                        OnActionsTrigger.getXVector(3, player.getYRot()), 0.125f, OnActionsTrigger.getZVector(3, player.getYRot()));
            }
            player.setDeltaMovement(OnActionsTrigger.getXVector(3, player.getYRot()), 0.125f, OnActionsTrigger.getZVector(3, player.getYRot()));
            stack.set(WrathyArmamentMiscRegs.ZATOICHI_DATA.get(), new ZatoichiData(
                    this.getData(stack).charge() - 1,
                    this.getData(stack).isInAttackMode()
            ));
            player.getCooldowns().addCooldown(stack.getItem(), 100);
        }
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return new SwingParticleHolder(ParticleTypes.ELECTRIC_SPARK, 1.6f);
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        if (this.getData(stack).charge() > 2 && !player.level().isClientSide()) {
            OnActionsTrigger.addParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, player.level(),
                    player.getX(), player.getY() + 1, player.getZ(), 2);
            stack.set(WrathyArmamentMiscRegs.ZATOICHI_DATA, new ZatoichiData(getData(stack).charge() - 2, !getData(stack).isInAttackMode()));
            if (!getData(stack).isInAttackMode())
                player.heal(2);
            player.getCooldowns().addCooldown(stack.getItem(), 200);
        }
    }

    public ZatoichiData getData(ItemStack stack) {
        return stack.get(WrathyArmamentMiscRegs.ZATOICHI_DATA.get()) != null ?
                stack.get(WrathyArmamentMiscRegs.ZATOICHI_DATA.get()) :
                new ZatoichiData(0, false);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean variable) {
        int charge = getData(stack).charge();
        if (entity instanceof Player player) {
            if (player.getMainHandItem().is(WrathyArmamentItems.HALF_ZATOICHI.get()))
                timer++;
            if (timer > 5 && charge > 0 && !player.getMainHandItem().is(WrathyArmamentItems.HALF_ZATOICHI.get())) {
                player.hurt(player.damageSources().generic(), 2 + charge);
                timer = 0;
                stack.set(WrathyArmamentMiscRegs.ZATOICHI_DATA.get(), new ZatoichiData(
                        0,
                        this.getData(stack).isInAttackMode()
                ));
            }
        }
        stack.set(DataComponents.CUSTOM_MODEL_DATA, (charge > 1 ? new CustomModelData(1) : CustomModelData.DEFAULT));
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (getData(stack).charge() < 7 + this.getSparkles(stack))
            stack.set(WrathyArmamentMiscRegs.ZATOICHI_DATA.get(), new ZatoichiData(
                    this.getData(stack).charge() + 2,
                    this.getData(stack).isInAttackMode()
            ));
        return super.onLeftClickEntity(stack, player, entity);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return super.getDefaultAttributeModifiers(stack)
                .withModifierAdded(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 9.5 + getSparkles(stack) / 2f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.MAX_HEALTH, new AttributeModifier(MAX_HEALTH_MODIFIER,
                        getData(stack).isInAttackMode() ?
                                -5 + getSparkles(stack) : 0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(SWIFTNESS_MODIFIER,
                        getData(stack).isInAttackMode() ?
                                0.03 : 0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).withTooltip(false)
                .withModifierAdded(Attributes.GRAVITY, new AttributeModifier(GRAVITY_MODIFIER,
                        getData(stack).isInAttackMode() ?
                                -0.02 : 0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).withTooltip(false);
    }

    @Override
    public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, context, list, flag);
        MutableComponent charge = Component.translatable("item.wrathy_armament.half_zatoichi_charge");
        charge.withStyle(WrathyArmamentItems.TITLE_FORMAT);
        charge.append(CommonComponents.SPACE).append(Component.translatable("" + getData(itemstack).charge()));
        list.add(Component.translatable("item.wrathy_armament.game.half_zatoichi").withStyle(WrathyArmamentItems.TITLE_FORMAT).withStyle(ChatFormatting.ITALIC));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.abilities").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.right_hand").withStyle(WrathyArmamentItems.DARK_GREY_TITLE_FORMAT));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.half_zatoichi_hint").withStyle(WrathyArmamentItems.GOLD_TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.half_zatoichi_attack").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(charge);
    }
}