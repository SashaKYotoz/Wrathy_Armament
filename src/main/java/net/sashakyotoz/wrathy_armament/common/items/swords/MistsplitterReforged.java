package net.sashakyotoz.wrathy_armament.common.items.swords;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.MistsplitterData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MistsplitterReforged extends SwordLikeItem {
    public MistsplitterReforged(Properties properties) {
        super(properties);
    }

    @Override
    public void leftClickAttack(Player player, ItemStack stack) {
    }
    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return new SwingParticleHolder(ParticleTypes.END_ROD, 1.6f);
    }
    @Override
    public void rightClick(Player player, ItemStack stack) {
        stack.set(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get(), new MistsplitterData(
                getData(stack).stateIndex() + 1 > States.values().length - 1 ? 0 : getData(stack).stateIndex() + 1,
                getData(stack).isInAttackMode(),
                getRestPower(stack),
                getData(stack).modeName()));
        player.displayClientMessage(Component.translatable("item.wrathy_armament.abilities." + States.values()[getData(stack).stateIndex()].stateName), true);
        stack.set(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get(), new MistsplitterData(
                getData(stack).stateIndex(),
                !getData(stack).isInAttackMode(),
                getData(stack).restPower(),
                getData(stack).modeName()
        ));
        playAnimAndEffects(player.level(), player, "mistsplitter_mode_switch", SoundEvents.BEACON_POWER_SELECT, null, false);
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        ParticleOptions option;
        switch (getData(stack).modeName()) {
            default -> option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.QUARTZ_BLOCK.defaultBlockState());
            case "fire" ->
                    option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState());
            case "water" -> option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WATER.defaultBlockState());
            case "earth" -> option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
            case "elemental" ->
                    option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PURPUR_BLOCK.defaultBlockState());
        }
        OnActionsTrigger.addParticles(option, player.level(),
                player.getX(), player.getY() + 1, player.getZ(), 2);
        stack.set(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get(), new MistsplitterData(
                getData(stack).stateIndex(),
                !getData(stack).isInAttackMode(),
                getData(stack).restPower(),
                getData(stack).modeName()
        ));
        player.getCooldowns().addCooldown(stack.getItem(), 200);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return super.getDefaultAttributeModifiers(stack)
                .withModifierAdded(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 11.5 + (getRestPower(stack) + getSparkles(stack)) / 2f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    public void setData(MistsplitterData data, ItemStack stack) {
        stack.set(WrathyArmamentMiscRegs.MISTSPLITTER_DATA, data);
    }

    public MistsplitterData getData(ItemStack stack) {
        return stack.get(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get()) == null ?
                new MistsplitterData(0, false, 0, "air") :
                stack.get(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get());
    }

    @Override
    public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        super.appendHoverText(itemstack, context, list, flag);
        list.add(Component.translatable("item.wrathy_armament.game.mistsplitter").withStyle(WrathyArmamentItems.TITLE_FORMAT).withStyle(ChatFormatting.ITALIC));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.abilities").withStyle(WrathyArmamentItems.TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.right_hand").withStyle(WrathyArmamentItems.DARK_GREY_TITLE_FORMAT));
        list.add(CommonComponents.EMPTY);
        list.add(Component.translatable("item.wrathy_armament.mistsplitter_hint").withStyle(WrathyArmamentItems.PURPLE_TITLE_FORMAT));
        list.add(Component.translatable("item.wrathy_armament.mistsplitter_attack").withStyle(WrathyArmamentItems.TITLE_FORMAT));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i1, boolean isSelected) {
        if (entity instanceof Player player && player.getMainHandItem().is(stack.getItem())) {
            if (getRestPower(stack) < 5 && player.tickCount % 100 == 0) {
                if (entity.level() instanceof ServerLevel serverLevel) {
                    ParticleEntity particleEntity = new ParticleEntity(WrathyArmamentEntities.PARTICLE_ENTITY.get(), serverLevel, 0.8f, true, false, 3, WrathyArmamentMiscRegs.FROST_SOUL_RAY.get(), "cycle");
                    particleEntity.moveTo(new Vec3(entity.getX(), entity.getY() + 1, entity.getZ()));
                    entity.level().addFreshEntity(particleEntity);
                }
                OnActionsTrigger.addParticles(WrathyArmamentMiscRegs.FROST_SOUL_RAY.get(), level, player.getX(), player.getY() + 1, player.getZ(), 2);
                setData(new MistsplitterData(
                        getData(stack).stateIndex(),
                        getData(stack).isInAttackMode(),
                        getData(stack).restPower() + 1,
                        getData(stack).modeName()), stack);
            }
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (getRestPower(stack) > 1)
            stack.set(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get(), new MistsplitterData(
                    getData(stack).stateIndex(),
                    getData(stack).isInAttackMode(),
                    (int) Mth.absMax(0, getData(stack).restPower() - 2),
                    getData(stack).modeName()));
        return super.onLeftClickEntity(stack, player, entity);
    }

    private int getRestPower(ItemStack stack) {
        if (stack.get(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get()) == null)
            setData(new MistsplitterData(0, false, 0, "air"), stack);
        return stack.get(WrathyArmamentMiscRegs.MISTSPLITTER_DATA.get()).restPower();
    }

    enum States {
        FIRE("fire"),
        WATER("water"),
        EARTH("earth"),
        ELEMENTAL("elemental"),
        AIR("air");
        final String stateName;

        States(String stateName) {
            this.stateName = stateName;
        }
    }
}