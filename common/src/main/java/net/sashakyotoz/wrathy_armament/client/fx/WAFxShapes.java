package net.sashakyotoz.wrathy_armament.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import org.joml.Matrix4f;

public class WAFxShapes {
    public static final float SQRT_2 = Mth.SQRT_OF_TWO;
    public static final float SQUARE_ROTATION = Mth.PI / 4.0F;

    public static void squareBand(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float halfSide, float band, int innerArgb, int outerArgb) {
        float outer = halfSide * SQRT_2;
        float inner = Math.max(0.0F, halfSide - band) * SQRT_2;
        FxDraw.flatRing(consumer, matrix, center, inner, outer, 4, innerArgb, outerArgb, SQUARE_ROTATION);
    }

    public static void squareFill(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float halfSide, int innerArgb, int outerArgb) {
        FxDraw.flatRing(consumer, matrix, center, 0.0F, halfSide * SQRT_2, 4, innerArgb, outerArgb, SQUARE_ROTATION);
    }
}
