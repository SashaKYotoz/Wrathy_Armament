package net.sashakyotoz.wrathy_armament.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ZatoichiData(int charge, boolean isInAttackMode) {
    public static final Codec<ZatoichiData> CODEC;

    static {
        CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("charge").forGetter(ZatoichiData::charge),
                        Codec.BOOL.fieldOf("isInAttackMode").forGetter(ZatoichiData::isInAttackMode)
                ).apply(instance, ZatoichiData::new)
        );
    }
}