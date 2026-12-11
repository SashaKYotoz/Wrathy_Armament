package net.sashakyotoz.wrathy_armament.forge;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = WrathyArmament.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeModEvents {
    @SubscribeEvent
    public static void registerPack(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            Path path = ModList.get().getModFileById("wrathy_armament").getFile().findResource("resourcepacks/pixel_wrathy_swords");
            Pack builtinDataPack = Pack.readMetaAndCreate(
                    "wrathy_armament:pixel_wrathy_swords",
                    Component.translatable("pack.wrathy_armament"),
                    false,
                    (a) -> new PathPackResources(a, path, false),
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.create((arg) -> Component.translatable("pack.nameAndSource", arg,
                            Component.translatable("pack.source.builtin")).withStyle(ChatFormatting.GRAY), false)
            );

            event.addRepositorySource((packConsumer) -> packConsumer.accept(builtinDataPack));
        }
    }
}
