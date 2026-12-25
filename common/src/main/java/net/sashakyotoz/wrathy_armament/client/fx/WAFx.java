package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.anitexlib.api.client.fx.EntityFxRegistry;
import net.sashakyotoz.wrathy_armament.client.fx.boss.*;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.*;
import net.sashakyotoz.wrathy_armament.common.entities.technical.*;

public class WAFx {
    private static boolean initialized;

    public static void init() {
        if (initialized)
            return;
        initialized = true;
        EntityFxRegistry.register(MoonLord.class, MoonLordFx::render);
        EntityFxRegistry.register(HarmfulProjectileEntity.class, MoonLordFx::renderEyeBlade);
        EntityFxRegistry.register(TrueEyeOfCthulhu.class, TrueEyeFx::render);
        EntityFxRegistry.register(LichKing.class, LichKingFx::render);
        EntityFxRegistry.register(AreaEffectCloud.class, LichKingFx::renderDefileCloud);
        EntityFxRegistry.register(ParticleEntity.class, LichKingFx::renderSoulRain);
        EntityFxRegistry.register(SashaKYotoz.class, SashaKYotozFx::render);
        EntityFxRegistry.register(Habciak.class, HabciakFx::render);
        EntityFxRegistry.register(JohannesSpearEntity.class, JohannesFx::renderSpear);
        EntityFxRegistry.register(JohannesKnight.class, JohannesFx::renderKnight);
        EntityFxRegistry.register(BladeOfChaosEntity.class, ThrownWeaponFx::renderBladeOfChaos);
        EntityFxRegistry.register(ZenithEntity.class, ThrownWeaponFx::renderZenith);
        EntityFxRegistry.register(HarmfulProjectileEntity.class, JohannesFx::renderProjectile);
        EntityFxRegistry.register(Player.class, PlayerAbilityFx::render);
    }
}
