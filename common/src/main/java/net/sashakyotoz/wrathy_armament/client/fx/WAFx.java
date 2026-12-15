package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.anitexlib.api.client.fx.EntityFxRegistry;
import net.sashakyotoz.wrathy_armament.client.fx.boss.HabciakFx;
import net.sashakyotoz.wrathy_armament.client.fx.boss.JohannesFx;
import net.sashakyotoz.wrathy_armament.client.fx.boss.LichKingFx;
import net.sashakyotoz.wrathy_armament.client.fx.boss.MoonLordFx;
import net.sashakyotoz.wrathy_armament.client.fx.boss.SashaKYotozFx;
import net.sashakyotoz.wrathy_armament.client.fx.boss.TrueEyeFx;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.SashaKYotoz;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.HarmfulProjectileEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.JohannesSpearEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ZenithEntity;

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
