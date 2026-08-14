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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.common.capabilities.ModCapabilities;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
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
    public void rightClick(Player player, ItemStack stack) {
        player.getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).ifPresent(context -> {
            SwordsData.setStateIndex(stack, SwordsData.getStateIndex(stack) + 1 > States.values().length - 1 ? 0 : SwordsData.getStateIndex(stack) + 1);
            player.displayClientMessage(Component.translatable("item.wrathy_armament.abilities." + States.values()[SwordsData.getStateIndex(stack)].stateName), true);
            context.setDefenceType(States.values()[SwordsData.getStateIndex(stack)].stateName);
            playAnimAndEffects(player.level(), player, "mistsplitter_mode_switch", SoundEvents.BEACON_POWER_SELECT, null, false);
        });
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        player.getCapability(ModCapabilities.MISTSPLITTER_DEFENCE).ifPresent(context -> {
            ParticleOptions option;
            if (!ModList.get().isLoaded("physicsmod")) {
                switch (context.getDefenceType()) {
                    case "fire" ->
                            option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState());
                    case "water" ->
                            option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WATER.defaultBlockState());
                    case "earth" ->
                            option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
                    case "elemental" ->
                            option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PURPUR_BLOCK.defaultBlockState());
                    default ->
                            option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.QUARTZ_BLOCK.defaultBlockState());
                }
            } else
                option = new ColorableParticleOption("sparkle", 1, 1, 1);
            OnActionsTrigger.addParticles(option, player.level(),
                    player.getX(), player.getY() + 1, player.getZ(), 2);
            context.setDefenseModeFlag(!context.isDefenseModeOn());
            player.getCooldowns().addCooldown(stack.getItem(), 200);
        });
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return new SwingParticleHolder(ParticleTypes.END_ROD, 1.6f);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.MAINHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.putAll(super.getAttributeModifiers(slot, stack));
            builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 11.5f + (stack.getOrCreateTag().getInt("RestPower") + getCurrentSparkles(stack)) / 2f, AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.2f, AttributeModifier.Operation.ADDITION));
            return builder.build();
        }
        return super.getAttributeModifiers(slot, stack);
    }

    @Override
    public void appendSwordsDesc(ItemStack itemstack, Level level, List<Component> list) {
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
            if (SwordsData.getRestPower(stack) < 5 && player.tickCount % 100 == 0) {
                if (entity.level() instanceof ServerLevel serverLevel) {
                    ParticleEntity particleEntity = new ParticleEntity(WrathyArmamentEntities.PARTICLE_ENTITY.get(), serverLevel, 0.8f, true, false, 3, WrathyArmamentMiscRegistries.FROST_SOUL_RAY.get(), "cycle");
                    particleEntity.moveTo(new Vec3(entity.getX(), entity.getY() + 1, entity.getZ()));
                    entity.level().addFreshEntity(particleEntity);
                }
                OnActionsTrigger.addParticles(new ColorableParticleOption("sparkle", 0.5f, 0.25f, 1f), level, player.getX(), player.getY() + 1, player.getZ(), 2f);
                SwordsData.setRestPower(stack, SwordsData.getRestPower(stack) + 1);
            }
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (SwordsData.getRestPower(stack) > 1)
            SwordsData.setRestPower(stack, SwordsData.getRestPower(stack) - 2);
        return super.onLeftClickEntity(stack, player, entity);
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