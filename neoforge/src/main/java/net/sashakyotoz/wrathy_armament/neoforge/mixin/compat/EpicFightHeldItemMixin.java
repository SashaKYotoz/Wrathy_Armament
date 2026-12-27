package net.sashakyotoz.wrathy_armament.neoforge.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

@Pseudo
@Mixin(value = ServerPlayerPatch.class, remap = false)
public class EpicFightHeldItemMixin {
    @ModifyExpressionValue(method = "updateHeldItem", at = @At(value = "INVOKE", target = "Lyesman/epicfight/world/capabilities/entitypatch/player/ServerPlayerPatch;isHoldingAny()Z"), require = 0)
    private boolean wrathy_armament$keepHolding(boolean holding, @Local(argsOnly = true, ordinal = 0) ItemStack from, @Local(argsOnly = true, ordinal = 1) ItemStack to) {
        return holding && !(to.getItem() instanceof SwordLikeItem && from.is(to.getItem()));
    }
}
