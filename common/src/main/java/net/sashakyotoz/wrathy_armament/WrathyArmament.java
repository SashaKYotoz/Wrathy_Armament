package net.sashakyotoz.wrathy_armament;

import net.lcc.sollib.api.common.logger.SolLogger;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.registers.*;

public class WrathyArmament {
    public static final String MOD_ID = "wrathy_armament";
    public static final SolModContainer MOD = new SolModContainer("Wrathy Armament", MOD_ID);

    public static void init() {
        MOD.createConfig(MOD_ID, 1, Config::build);

        WrathyArmamentSounds.init();
        WrathyArmamentComponents.init();
        WrathyArmamentBlocks.init();
        WrathyArmamentItems.init();
        WrathyArmamentEntities.init();
        WrathyArmamentBlockEntities.init();
        WrathyArmamentMiscRegistries.init();
    }

    public static ResourceLocation makeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SolLogger log() {
        return MOD.getLogger();
    }
}
