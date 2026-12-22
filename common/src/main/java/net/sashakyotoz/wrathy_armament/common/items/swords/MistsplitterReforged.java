package net.sashakyotoz.wrathy_armament.common.items.swords;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.lcc.sollib.platform.Services;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.anitexlib.api.common.particle.ParticleShapes;
import net.sashakyotoz.wrathy_armament.client.fx.PlayerAbilityFx;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MistsplitterReforged extends SwordLikeItem {

    public MistsplitterReforged(Properties properties) {
        super(properties, 11.5, -2.2f);
    }

    @Override
    public void rightClick(Player player, ItemStack stack) {
        SwordsData.setStateIndex(stack, SwordsData.getStateIndex(stack) + 1 > States.values().length - 1 ? 0 : SwordsData.getStateIndex(stack) + 1);
        player.displayClientMessage(Component.translatable("item.wrathy_armament.abilities." + States.values()[SwordsData.getStateIndex(stack)].stateName), true);
        SwordsData.setDefenceType(stack, States.values()[SwordsData.getStateIndex(stack)].stateName);
        playAnimAndEffects(player.level(), player, "mistsplitter_mode_switch", SoundEvents.BEACON_POWER_SELECT, null, false);
    }

    @Override
    public void rightClickOnShiftClick(Player player, ItemStack stack) {
        ParticleOptions option;
        if (!Services.PLATFORM.isModLoaded("physicsmod")) {
            switch (SwordsData.getDefenceType(stack)) {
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
        SwordsData.setDefenseMode(stack, !SwordsData.isDefenseModeOn(stack));
        OnActionsTrigger.playPlayerAnimation(player.level(), player, "mistsplitter_defense", false);
        player.getCooldowns().addCooldown(stack.getItem(), 200);
    }

    @Override
    public @Nullable SwingParticleHolder getSwingHolder(LivingEntity holder, ItemStack stack) {
        return SwingParticleHolder.ribbon(elementColor(SwordsData.getDefenceType(stack)), true, 2.0F);
    }

    public static int elementColor(String element) {
        return switch (element) {
            case "fire" -> 0xFF7A2A;
            case "water" -> 0x3A8CFF;
            case "earth" -> 0x8B5A2B;
            case "elemental" -> 0xA855F7;
            default -> 0xE8F4FF;
        };
    }

    @Override
    protected float getBonusDamage(ItemStack stack) {
        return (SwordsData.getRestPower(stack) + getCurrentSparkles(stack)) / 2f;
    }

    @Override
    public void appendSwordsDesc(ItemStack itemstack, Level level, List<Component> list) {
        addAbilityHeader(list, "mistsplitter", "right_hand");
        addAbility(list, "mistsplitter_hint", WrathyArmamentItems.PURPLE_TITLE_FORMAT, "mistsplitter_attack");
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i1, boolean isSelected) {
        if (entity instanceof Player player && player.getMainHandItem().is(stack.getItem())) {
            if (SwordsData.getRestPower(stack) < 5 && player.tickCount % 100 == 0) {
                if (level.isClientSide()) {
                    ParticleShapes.converge(level, player.getRandom(), new ColorableParticleOption("sparkle", 0.5f, 0.25f, 1f), player.position().add(0, 1, 0), 2.0, 14);
                    PlayerAbilityFx.mistsplitterRecharge(player);
                }
                SwordsData.setRestPower(stack, SwordsData.getRestPower(stack) + 1);
            }
        }
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (SwordsData.getRestPower(stack) > 1)
            SwordsData.setRestPower(stack, SwordsData.getRestPower(stack) - 2);
        return false;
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