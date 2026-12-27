package net.sashakyotoz.wrathy_armament.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.compat.epicfight.WAEpicFightCompat;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

@Mod(WrathyArmament.MOD_ID)
public class WrathyArmamentNeoForge {
    public WrathyArmamentNeoForge(IEventBus modEventBus) {
        WrathyArmament.init();

        NeoForgeWAPlatform.register(modEventBus);
        WANeoForgeLootModifiers.register(modEventBus);

        if (OnActionsTrigger.isEpicFightIn())
            WAEpicFightCompat.init(modEventBus);
    }
}
