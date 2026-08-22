package net.sashakyotoz.wrathy_armament.common.items.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;

public record MasterSwordData(BlockPos pos, int lights) {
    public static final Codec<MasterSwordData> CODEC;

    static {
        CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        BlockPos.CODEC.fieldOf("statePos").forGetter(MasterSwordData::pos),
                        Codec.INT.fieldOf("lights").forGetter(MasterSwordData::lights)
                ).apply(instance, MasterSwordData::new)
        );
    }
}