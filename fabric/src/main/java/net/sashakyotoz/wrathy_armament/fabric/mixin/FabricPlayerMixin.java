package net.sashakyotoz.wrathy_armament.fabric.mixin;

import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class FabricPlayerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void wrathy_armament$onClientPlayerTick(CallbackInfo ci) {
        if (((Player) (Object) this).level().isClientSide())
            OnClientActionsTrigger.onClientPlayerTick();
    }
}
