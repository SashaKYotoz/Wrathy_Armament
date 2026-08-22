package net.sashakyotoz.wrathy_armament.client.renderer.bosses;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.mobs.LichKingModel;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.BossHandItemLayer;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.GlowingPartsLayer;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class LichKingRenderer extends FixedDeathAnimationMobRenderer<LichKing, LichKingModel<LichKing>> {
    private final ResourceLocation TEXTURE = WrathyArmament.MOD.makeID("textures/entity/bosses/lich_king/lich_king.png");

    public LichKingRenderer(EntityRendererProvider.Context context) {
        super(context, new LichKingModel<>(context.bakeLayer(LichKingModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new GlowingPartsLayer<>(this, WrathyArmament.MOD.makeID("textures/entity/bosses/lich_king/lich_king_glowing.png"), null));
        this.addLayer(new BossHandItemLayer<>(this,
                context.getItemInHandRenderer(),
                WrathyArmamentItems.FROSTMOURNE.get().getDefaultInstance()) {
            @Override
            public boolean shouldRender(LichKing pLivingEntity) {
                return !pLivingEntity.winterBreeze.isStarted();
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(LichKing king) {
        return TEXTURE;
    }
}
