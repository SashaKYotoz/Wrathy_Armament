package net.sashakyotoz.wrathy_armament.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record WrathySwordData(int sparkles, int swordExperience) {
    public static final Codec<WrathySwordData> CODEC;

    static {
        CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("sparkles").forGetter(WrathySwordData::sparkles),
                        Codec.INT.fieldOf("swordExperience").forGetter(WrathySwordData::swordExperience)
                ).apply(instance, WrathySwordData::new)
        );
    }
}