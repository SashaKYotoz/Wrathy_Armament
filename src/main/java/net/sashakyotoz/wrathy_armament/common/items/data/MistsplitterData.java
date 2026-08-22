package net.sashakyotoz.wrathy_armament.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record MistsplitterData(int stateIndex, boolean isInAttackMode,int restPower,String modeName) {
    public static final Codec<MistsplitterData> CODEC;

    static {
        CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("stateIndex").forGetter(MistsplitterData::stateIndex),
                        Codec.BOOL.fieldOf("isInAttackMode").forGetter(MistsplitterData::isInAttackMode),
                        Codec.INT.fieldOf("restPower").forGetter(MistsplitterData::restPower),
                        Codec.STRING.fieldOf("modeName").forGetter(MistsplitterData::modeName)
                ).apply(instance, MistsplitterData::new)
        );
    }
}