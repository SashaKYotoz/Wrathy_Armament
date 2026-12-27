package net.sashakyotoz.wrathy_armament.platform;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface IWAClientPlatform {
    @Nullable
    HumanoidModel.ArmPose getCustomArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack);
}
