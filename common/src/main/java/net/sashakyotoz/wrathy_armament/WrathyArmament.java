package net.sashakyotoz.wrathy_armament;

import net.lcc.sollib.api.common.logger.SolLogger;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlockEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlocks;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;

public class WrathyArmament {
    public static final String MOD_ID = "wrathy_armament";
    public static final SolModContainer MOD = new SolModContainer("Wrathy Armament", MOD_ID);

    public static void init() {
        MOD.createConfig(MOD_ID, 1, Config::build);

        WrathyArmamentSounds.init();
        WrathyArmamentBlocks.init();
        WrathyArmamentItems.init();
        WrathyArmamentEntities.init();
        WrathyArmamentBlockEntities.init();
        WrathyArmamentMiscRegistries.init();
    }

    public static ResourceLocation makeId(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static SolLogger log() {
        return MOD.getLogger();
    }
}
