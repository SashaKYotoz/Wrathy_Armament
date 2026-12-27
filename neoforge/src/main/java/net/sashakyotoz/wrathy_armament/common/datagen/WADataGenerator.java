package net.sashakyotoz.wrathy_armament.common.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = WrathyArmament.MOD_ID)
public class WADataGenerator {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(true, new WALangProvider(packOutput, "en_us", false));
        generator.addProvider(true, new WARecipeProvider(packOutput, lookupProvider));
        generator.addProvider(event.includeServer(), new WAGlobalLootModifiersProvider(packOutput, lookupProvider));
        generator.addProvider(true, new WAItemModelProvider(packOutput, existingFileHelper));
    }
}
