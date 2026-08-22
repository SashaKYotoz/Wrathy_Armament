package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.HumanoidLayer;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.WeaponsOnBackLayer;
import net.sashakyotoz.wrathy_armament.common.entities.alive.Guide;
import net.sashakyotoz.wrathy_armament.common.entities.alive.LichMyrmidon;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.*;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;

@EventBusSubscriber
public class OnModActionsTrigger {
    @SubscribeEvent
    public static void registerPack(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            event.addPackFinders(WrathyArmament.MOD.makeID("resourcepacks/pixel_wrathy_swords"), PackType.CLIENT_RESOURCES,
                    Component.translatable("pack.wrathy_armament"), PackSource.BUILT_IN, false, Pack.Position.TOP);
        }
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(WrathyArmamentEntities.SASHAKYOTOZ.get(), SashaKYotoz.createAttributes().build());
        event.put(WrathyArmamentEntities.HABCIAK.get(), Habciak.createAttributes().build());
        event.put(WrathyArmamentEntities.LICH_KING.get(), LichKing.createAttributes().build());
        event.put(WrathyArmamentEntities.JOHANNES_KNIGHT.get(), JohannesKnight.createAttributes().build());
        event.put(WrathyArmamentEntities.MOON_LORD.get(), MoonLord.createAttributes().build());
        event.put(WrathyArmamentEntities.TRUE_EYE_OF_CTHULHU.get(), TrueEyeOfCthulhu.createAttributes().build());
        event.put(WrathyArmamentEntities.LICH_MYRMIDON.get(), LichMyrmidon.createAttributes().build());
        event.put(WrathyArmamentEntities.THE_GUIDE.get(), Guide.createAttributes().build());
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.AddLayers event) {
        event.getSkins().forEach((s) -> {
            LivingEntityRenderer<? extends Player, ? extends EntityModel<? extends Player>> livingEntityRenderer = event.getSkin(s);
            if (livingEntityRenderer instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new HumanoidLayer<>(playerRenderer, event.getEntityModels()));
                playerRenderer.addLayer(new WeaponsOnBackLayer<>(playerRenderer, event.getContext()));
            }
        });
    }
}