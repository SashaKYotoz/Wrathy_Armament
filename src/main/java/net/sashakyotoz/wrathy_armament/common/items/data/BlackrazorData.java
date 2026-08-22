package net.sashakyotoz.wrathy_armament.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record BlackrazorData(int hungryTimer) {
    public static final Codec<BlackrazorData> CODEC;

    static {
        CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("restPower").forGetter(BlackrazorData::hungryTimer)
                ).apply(instance, BlackrazorData::new)
        );
    }
}