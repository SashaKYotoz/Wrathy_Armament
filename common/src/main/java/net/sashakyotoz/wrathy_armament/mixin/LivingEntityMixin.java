package net.sashakyotoz.wrathy_armament.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.sashakyotoz.wrathy_armament.common.items.swords.MirrorSword;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    protected float lastHurt;

    @Inject(method = "hurt", at = @At("RETURN"))
    public void manageHurt(DamageSource pSource, float pAmount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && pSource.getEntity() instanceof LivingEntity) {
            LivingEntity victim = (LivingEntity) (Object) this;
            if (victim.getMainHandItem().getItem() instanceof MirrorSword sword)
                sword.addDamageToKeep(this.lastHurt / 2f, victim.getMainHandItem());
            if (victim.getOffhandItem().getItem() instanceof MirrorSword sword)
                sword.addDamageToKeep(this.lastHurt / 2f, victim.getOffhandItem());
        }
    }
}
