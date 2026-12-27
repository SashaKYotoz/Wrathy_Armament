package net.sashakyotoz.wrathy_armament.client.renderer.bosses;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.sashakyotoz.anitexlib.api.client.render.layer.GlowingPartsLayer;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.mobs.SashaKYotozModel;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.SashaKYotozArmorLayer;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.SashaKYotoz;

public class SashaKYotozRenderer extends FixedDeathAnimationMobRenderer<SashaKYotoz, SashaKYotozModel<SashaKYotoz>> {
    private final ResourceLocation SASHAKYOTOZ = WrathyArmament.makeId("textures/entity/bosses/sashakyotoz/sashakyotoz.png");

    public SashaKYotozRenderer(EntityRendererProvider.Context context) {
        super(context, new SashaKYotozModel<>(context.bakeLayer(SashaKYotozModel.LAYER_LOCATION)), 0.5f);
        this.addLayer(new SashaKYotozArmorLayer(this, context.getModelSet()));
        this.addLayer(new GlowingPartsLayer<>(this, WrathyArmament.makeId("textures/entity/bosses/sashakyotoz/sashakyotoz_glowing.png"), (entity, tickDelta, progress) ->
                entity.getSashaKYotozPhase() != SashaKYotoz.SashaKYotozPhase.IDLING ? Math.max(0.0F, Mth.cos(progress * 0.05F) * 0.25F) : 0));
    }

    @Override
    public ResourceLocation getTextureLocation(SashaKYotoz sashaKYotoz) {
        return SASHAKYOTOZ;
    }
}