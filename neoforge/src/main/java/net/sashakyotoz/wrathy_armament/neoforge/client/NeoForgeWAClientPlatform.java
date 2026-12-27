package net.sashakyotoz.wrathy_armament.neoforge.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.sashakyotoz.wrathy_armament.platform.IWAClientPlatform;
import org.jetbrains.annotations.Nullable;

public class NeoForgeWAClientPlatform implements IWAClientPlatform {
    @Override
    public @Nullable HumanoidModel.ArmPose getCustomArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return IClientItemExtensions.of(stack).getArmPose(entity, hand, stack);
    }
}
