package net.sashakyotoz.wrathy_armament.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record WrathySwordExtraData(int charge, int stateIndex) {
    public static final Codec<WrathySwordExtraData> CODEC;

    static {
        CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("charge").forGetter(WrathySwordExtraData::charge),
                        Codec.INT.fieldOf("stateIndex").forGetter(WrathySwordExtraData::stateIndex)
                ).apply(instance, WrathySwordExtraData::new)
        );
    }
}