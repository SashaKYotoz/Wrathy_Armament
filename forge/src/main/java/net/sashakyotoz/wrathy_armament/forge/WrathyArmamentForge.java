package net.sashakyotoz.wrathy_armament.forge;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.compat.epicfight.WAEpicFightCompat;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

@Mod(WrathyArmament.MOD_ID)
public class WrathyArmamentForge {
    public WrathyArmamentForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        WrathyArmament.init();

        ForgeWAPlatform.register(modEventBus);
        WAForgeLootModifiers.register(modEventBus);
        modEventBus.addListener((FMLCommonSetupEvent event) -> ForgeWAPlatform.registerPackets());

        if (OnActionsTrigger.isEpicFightIn())
            WAEpicFightCompat.init(modEventBus);
    }
}
