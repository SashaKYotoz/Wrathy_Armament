package net.sashakyotoz.wrathy_armament.fabric.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.platform.IWAClientPlatform;
import org.jetbrains.annotations.Nullable;

public class FabricWAClientPlatform implements IWAClientPlatform {
    @Override
    public @Nullable HumanoidModel.ArmPose getCustomArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return null;
    }
}
