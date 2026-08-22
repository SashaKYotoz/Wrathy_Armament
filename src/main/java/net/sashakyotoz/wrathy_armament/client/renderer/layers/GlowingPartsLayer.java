package net.sashakyotoz.wrathy_armament.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class GlowingPartsLayer<T extends Entity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final ResourceLocation texture;
    private final Optional<AlphaFunction<T>> alphaFunction;

    public GlowingPartsLayer(RenderLayerParent<T, M> featureRendererContext, ResourceLocation texture, @Nullable AlphaFunction<T> alphaFunction) {
        super(featureRendererContext);
        this.texture = texture;
        this.alphaFunction = Optional.ofNullable(alphaFunction);
    }

    @Override
    public void render(
            PoseStack matrices,
            MultiBufferSource vertexConsumers,
            int light,
            T entity,
            float limbAngle,
            float limbDistance,
            float tickDelta,
            float animationProgress,
            float headYaw,
            float headPitch
    ) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderType.entityTranslucentEmissive(texture));
        float alpha = this.alphaFunction.map(tAlphaFunction -> tAlphaFunction.apply(entity, tickDelta, animationProgress)).orElse(1.0F);
        int i = FastColor.ARGB32.color(Mth.floor(alpha * 255.0F), 255, 255, 255);
        this.getParentModel().renderToBuffer(matrices, vertexConsumer, 15728640, OverlayTexture.NO_OVERLAY, i);
    }

    @FunctionalInterface
    public interface AlphaFunction<T extends Entity> {
        float apply(T entity, float tickDelta, float progress);
    }
}
