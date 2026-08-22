package net.sashakyotoz.wrathy_armament.registers;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.entities.alive.Guide;
import net.sashakyotoz.wrathy_armament.common.entities.alive.LichMyrmidon;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.*;
import net.sashakyotoz.wrathy_armament.common.entities.technical.*;

public class WrathyArmamentEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, WrathyArmament.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<ZenithEntity>> ZENITH = register("zenith_entity", EntityType.Builder.<ZenithEntity>of(ZenithEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).setUpdateInterval(20).sized(1f, 1f));
    public static final DeferredHolder<EntityType<?>, EntityType<BladeOfChaosEntity>> BLADE_OF_CHAOS = register("blade_of_chaos_entity", EntityType.Builder.<BladeOfChaosEntity>of(BladeOfChaosEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).setUpdateInterval(20).sized(1f, 1f));
    public static final DeferredHolder<EntityType<?>, EntityType<ParticleEntity>> PARTICLE_ENTITY = register("particle_like_entity", EntityType.Builder.<ParticleEntity>of(ParticleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).setUpdateInterval(20).sized(2f, 0.2f));
    public static final DeferredHolder<EntityType<?>, EntityType<HarmfulProjectileEntity>> HARMFUL_PROJECTILE_ENTITY = register("harmful_projectile_entity", EntityType.Builder.<HarmfulProjectileEntity>of(HarmfulProjectileEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setUpdateInterval(20).setTrackingRange(12).sized(0.8f, 0.8f));
    public static final DeferredHolder<EntityType<?>, EntityType<JohannesSpearEntity>> JOHANNES_SPEAR = register("johannes_spear", EntityType.Builder.<JohannesSpearEntity>of(JohannesSpearEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).setUpdateInterval(20).sized(0.7f, 1.9f));
    public static final DeferredHolder<EntityType<?>, EntityType<SashaKYotoz>> SASHAKYOTOZ = register("sashakyotoz", EntityType.Builder.of(SashaKYotoz::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).sized(0.7f, 1.9f).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<Habciak>> HABCIAK = register("habciak", EntityType.Builder.of(Habciak::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).sized(0.7f, 1.9f).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<LichKing>> LICH_KING = register("lich_king", EntityType.Builder.of(LichKing::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).sized(1.4f, 3.2f));
    public static final DeferredHolder<EntityType<?>, EntityType<JohannesKnight>> JOHANNES_KNIGHT = register("johannes_knight", EntityType.Builder.of(JohannesKnight::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).sized(0.9f, 1.8f));
    public static final DeferredHolder<EntityType<?>, EntityType<LichMyrmidon>> LICH_MYRMIDON = register("lich_myrmidon", EntityType.Builder.of(LichMyrmidon::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).setUpdateInterval(20).sized(1f, 1.8f));

    public static final DeferredHolder<EntityType<?>, EntityType<MoonLord>> MOON_LORD = register("moon_lord", EntityType.Builder.of(MoonLord::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(16).sized(2.25f, 4f).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<Guide>> THE_GUIDE = register("guide", EntityType.Builder.of(Guide::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<TrueEyeOfCthulhu>> TRUE_EYE_OF_CTHULHU = register("true_eye_of_cthulhu", EntityType.Builder.of(TrueEyeOfCthulhu::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).sized(1.25F, 1.25F));
    public static final DeferredHolder<EntityType<?>, EntityType<EyeOfCthulhuProjectile>> EYE_OF_CTHULHU_PROJECTILE = register("eye_of_cthulhu_projectile", EntityType.Builder.<EyeOfCthulhuProjectile>of(EyeOfCthulhuProjectile::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(8).setUpdateInterval(20).sized(0.65F, 0.65F));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryName, EntityType.Builder<T> entityTypeBuilder) {
        return REGISTRY.register(registryName, () -> entityTypeBuilder.build(registryName));
    }
}