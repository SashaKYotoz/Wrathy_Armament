package net.sashakyotoz.wrathy_armament;

import net.lcc.sollib.api.common.logger.SolLogger;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.sashakyotoz.wrathy_armament.common.network.WANetworkingManager;
import net.sashakyotoz.wrathy_armament.registers.*;

@Mod(WrathyArmament.MOD_ID)
public class WrathyArmament {
    public static final SolModContainer MOD = new SolModContainer("Wrathy Armament", "wrathy_armament");
    public static final String MOD_ID = "wrathy_armament";

    public WrathyArmament() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        MOD.createConfig(MOD_ID, 1, Config::build);

        WrathyArmamentItems.ITEMS.register(modEventBus);
        WrathyArmamentBlocks.BLOCKS.register(modEventBus);
        WrathyArmamentMiscRegistries.register(modEventBus);
        WrathyArmamentBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        WrathyArmamentEntities.REGISTRY.register(modEventBus);
        WrathyArmamentSounds.init();
        modEventBus.addListener(WANetworkingManager::registerPackets);
    }

    public static ResourceLocation makeId(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static SolLogger log() {
        return MOD.getLogger();
    }
}