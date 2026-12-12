package net.sashakyotoz.wrathy_armament.fabric.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.swords.PhantomLancer;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class FabricLivingEntityMixin {
    @Shadow
    protected ItemStack useItem;

    @Shadow
    protected int useItemRemaining;

    @Shadow
    public abstract boolean isUsingItem();

    @Shadow
    public abstract ItemStack getMainHandItem();

    @Inject(method = "hurt", at = @At("HEAD"))
    private void wrathy_armament$onLivingAttack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        OnActionsTrigger.onLivingAttack((LivingEntity) (Object) this, source, amount);
    }

    @Inject(method = "stopUsingItem", at = @At("HEAD"))
    private void wrathy_armament$onStopUsing(CallbackInfo ci) {
        if (this.isUsingItem() && this.useItem.getItem() instanceof SwordLikeItem sword)
            sword.onStopUsing(this.useItem, (LivingEntity) (Object) this, this.useItemRemaining);
    }

    @Inject(method = "canDisableShield", at = @At("RETURN"), cancellable = true)
    private void wrathy_armament$canDisableShield(CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = this.getMainHandItem();
        LivingEntity self = (LivingEntity) (Object) this;
        if (!cir.getReturnValueZ() && stack.getItem() instanceof PhantomLancer lancer && lancer.canDisableShield(stack, ItemStack.EMPTY, self, self))
            cir.setReturnValue(true);
    }
}
