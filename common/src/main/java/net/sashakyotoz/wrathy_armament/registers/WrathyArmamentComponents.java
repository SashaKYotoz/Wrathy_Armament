package net.sashakyotoz.wrathy_armament.registers;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.registers.holder.WAHolders;

public class WrathyArmamentComponents {
    public static final WAHolders.DataComponentHolder<Integer> SPARKLES = integer("sparkles");
    public static final WAHolders.DataComponentHolder<Integer> COMBAT_EXPERIENCE = integer("combat_experience");
    public static final WAHolders.DataComponentHolder<Integer> CHARGE = integer("charge");
    public static final WAHolders.DataComponentHolder<Integer> HUNGRY_TIMER = integer("hungry_timer");
    public static final WAHolders.DataComponentHolder<Integer> REST_POWER = integer("rest_power");
    public static final WAHolders.DataComponentHolder<Integer> STATE_INDEX = integer("state_index");
    public static final WAHolders.DataComponentHolder<Integer> BLADE_ID = integer("blade_id");
    public static final WAHolders.DataComponentHolder<Integer> LIGHTS = integer("lights");
    public static final WAHolders.DataComponentHolder<Float> KEPT_DAMAGE = WARegistryHelper.component("kept_damage", Codec.FLOAT, ByteBufCodecs.FLOAT);
    public static final WAHolders.DataComponentHolder<Float> REST_SPEED = WARegistryHelper.component("rest_speed", Codec.FLOAT, ByteBufCodecs.FLOAT);
    public static final WAHolders.DataComponentHolder<Boolean> ADRENALIN_MODE = WARegistryHelper.component("adrenalin_mode", Codec.BOOL, ByteBufCodecs.BOOL);
    public static final WAHolders.DataComponentHolder<Boolean> DEFENSE_MODE = WARegistryHelper.component("defense_mode", Codec.BOOL, ByteBufCodecs.BOOL);
    public static final WAHolders.DataComponentHolder<Long> THROWN_MODEL_UNTIL = WARegistryHelper.component("thrown_model_until", Codec.LONG, ByteBufCodecs.VAR_LONG);
    public static final WAHolders.DataComponentHolder<Vec3> RECALL_POSITION = WARegistryHelper.component("recall_position", Vec3.CODEC, StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y, ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new));

    private static WAHolders.DataComponentHolder<Integer> integer(String name) {
        return WARegistryHelper.component(name, Codec.INT, ByteBufCodecs.VAR_INT);
    }

    public static void init() {
    }
}
