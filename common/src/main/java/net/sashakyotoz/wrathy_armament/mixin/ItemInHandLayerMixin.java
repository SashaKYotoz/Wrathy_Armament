package net.sashakyotoz.wrathy_armament.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.client.compat.BetterCombatCompat;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.client.fx.SwingParticleAnchor;
import net.sashakyotoz.wrathy_armament.client.fx.SwingRibbons;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {

    @Unique
    private static final float BLADE_POINT = 0.6F;

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", shift = At.Shift.AFTER))
    public void renderArmWithItem(LivingEntity pLivingEntity, ItemStack pItemStack, ItemDisplayContext pDisplayContext, HumanoidArm pArm, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CallbackInfo ci) {
        if (!Minecraft.getInstance().isPaused() && pLivingEntity instanceof Player player && player.getUUID().equals(Minecraft.getInstance().player.getUUID()) && pItemStack.getItem() instanceof SwordLikeItem item) {
            boolean isBcSwinging = OnActionsTrigger.useBetterCombatHooks() && BetterCombatCompat.isWeaponSwingInProgress();
            boolean isPaAnimating = OnActionsTrigger.isPlayerAnimatorIn() && PlayerAnimationCompat.isAnimationActive(player.getUUID());

            if (item.getSwingHolder(pLivingEntity, pItemStack) != null && (isBcSwinging || isPaAnimating)) {
                SwingParticleHolder swingContainer = item.getSwingHolder(pLivingEntity, pItemStack);
                if (swingContainer.hasRibbon()) {
                    SwingRibbons.sample(player, pArm, pPoseStack, swingContainer, Minecraft.getInstance().getFrameTime());
                    return;
                }
                Vec3 world = SwingParticleAnchor.toWorld(pLivingEntity, pPoseStack, 0.0F, BLADE_POINT * swingContainer.sizeMult(), 0.0F);
                if (world == null)
                    return;
                if (swingContainer.particleType() instanceof ParticleOptions options)
                    player.level().addAlwaysVisibleParticle(options, true, world.x(), world.y(), world.z(), 0.0D, 0.0D, 0.0D);
            }
        }
    }
}