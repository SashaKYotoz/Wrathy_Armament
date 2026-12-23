package net.sashakyotoz.wrathy_armament.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.core.MoonLordPart;
import net.sashakyotoz.wrathy_armament.common.items.data.LegacyPlayerDataMigration;
import net.sashakyotoz.wrathy_armament.common.items.swords.PureNail;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void wrathy_armament$migrateLegacyState(CompoundTag tag, CallbackInfo ci) {
        LegacyPlayerDataMigration.migrate((Player) (Object) this, tag);
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void wrathy_armament$clientAttack(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide())
            PureNail.onClientAttack(player, target);
    }

    @ModifyVariable(method = "attack", at = @At("STORE"), ordinal = 1)
    private Entity wrathy_armament$attackMoonLordThroughPart(Entity entity) {
        return entity instanceof MoonLordPart part ? part.parentMob : entity;
    }
}
