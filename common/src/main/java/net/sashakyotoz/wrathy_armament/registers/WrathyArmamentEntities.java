package net.sashakyotoz.wrathy_armament.registers;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.sashakyotoz.wrathy_armament.common.entities.alive.Guide;
import net.sashakyotoz.wrathy_armament.common.entities.alive.LichMyrmidon;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.*;
import net.sashakyotoz.wrathy_armament.common.entities.technical.*;
import net.sashakyotoz.wrathy_armament.registers.holder.WAHolders;

public class WrathyArmamentEntities {
    public static final WAHolders.TypedEntityHolder<ZenithEntity> ZENITH = WARegistryHelper.entity("zenith_entity", EntityType.Builder.<ZenithEntity>of(ZenithEntity::new, MobCategory.MISC).fireImmune().clientTrackingRange(8).updateInterval(20).sized(1f, 1f).eyeHeight(0.13F));
    public static final WAHolders.TypedEntityHolder<BladeOfChaosEntity> BLADE_OF_CHAOS = WARegistryHelper.entity("blade_of_chaos_entity", EntityType.Builder.<BladeOfChaosEntity>of(BladeOfChaosEntity::new, MobCategory.MISC).fireImmune().clientTrackingRange(8).updateInterval(20).sized(1f, 1f).eyeHeight(0.13F));
    public static final WAHolders.TypedEntityHolder<ParticleEntity> PARTICLE_ENTITY = WARegistryHelper.entity("particle_like_entity", EntityType.Builder.<ParticleEntity>of(ParticleEntity::new, MobCategory.MISC).fireImmune().clientTrackingRange(8).updateInterval(20).sized(2f, 0.2f));
    public static final WAHolders.TypedEntityHolder<HarmfulProjectileEntity> HARMFUL_PROJECTILE_ENTITY = WARegistryHelper.entity("harmful_projectile_entity", EntityType.Builder.<HarmfulProjectileEntity>of(HarmfulProjectileEntity::new, MobCategory.MISC).fireImmune().updateInterval(20).clientTrackingRange(12).sized(0.6f, 0.6f));
    public static final WAHolders.TypedEntityHolder<JohannesSpearEntity> JOHANNES_SPEAR = WARegistryHelper.entity("johannes_spear", EntityType.Builder.<JohannesSpearEntity>of(JohannesSpearEntity::new, MobCategory.MISC).fireImmune().clientTrackingRange(8).updateInterval(20).sized(0.7f, 1.9f));

    public static final WAHolders.TypedEntityHolder<SashaKYotoz> SASHAKYOTOZ = WARegistryHelper.entity("sashakyotoz", EntityType.Builder.of(SashaKYotoz::new, MobCategory.MONSTER).clientTrackingRange(8).sized(0.7f, 1.9f).fireImmune(), SashaKYotoz::createAttributes);
    public static final WAHolders.TypedEntityHolder<Habciak> HABCIAK = WARegistryHelper.entity("habciak", EntityType.Builder.of(Habciak::new, MobCategory.MONSTER).clientTrackingRange(8).sized(0.7f, 1.9f).fireImmune(), Habciak::createAttributes);
    public static final WAHolders.TypedEntityHolder<LichKing> LICH_KING = WARegistryHelper.entity("lich_king", EntityType.Builder.of(LichKing::new, MobCategory.MONSTER).clientTrackingRange(8).sized(1.4f, 3.2f), LichKing::createAttributes);
    public static final WAHolders.TypedEntityHolder<JohannesKnight> JOHANNES_KNIGHT = WARegistryHelper.entity("johannes_knight", EntityType.Builder.of(JohannesKnight::new, MobCategory.MONSTER).clientTrackingRange(8).sized(0.8f, 1.9f), JohannesKnight::createAttributes);
    public static final WAHolders.TypedEntityHolder<LichMyrmidon> LICH_MYRMIDON = WARegistryHelper.entity("lich_myrmidon", EntityType.Builder.of(LichMyrmidon::new, MobCategory.MONSTER).clientTrackingRange(8).updateInterval(20).sized(1f, 1.8f), LichMyrmidon::createAttributes);

    public static final WAHolders.TypedEntityHolder<MoonLord> MOON_LORD = WARegistryHelper.entity("moon_lord", EntityType.Builder.of(MoonLord::new, MobCategory.MONSTER).clientTrackingRange(16).sized(2f, 3.5f).eyeHeight(5.925f).fireImmune(), MoonLord::createAttributes);
    public static final WAHolders.TypedEntityHolder<Guide> THE_GUIDE = WARegistryHelper.entity("guide", EntityType.Builder.of(Guide::new, MobCategory.CREATURE).clientTrackingRange(8).sized(0.6F, 1.8F), Guide::createAttributes);
    public static final WAHolders.TypedEntityHolder<TrueEyeOfCthulhu> TRUE_EYE_OF_CTHULHU = WARegistryHelper.entity("true_eye_of_cthulhu", EntityType.Builder.of(TrueEyeOfCthulhu::new, MobCategory.MONSTER).clientTrackingRange(8).sized(1.25F, 1.25F), TrueEyeOfCthulhu::createAttributes);
    public static final WAHolders.TypedEntityHolder<EyeOfCthulhuProjectile> EYE_OF_CTHULHU_PROJECTILE = WARegistryHelper.entity("eye_of_cthulhu_projectile", EntityType.Builder.<EyeOfCthulhuProjectile>of(EyeOfCthulhuProjectile::new, MobCategory.MISC).clientTrackingRange(8).updateInterval(20).sized(0.65F, 0.65F).eyeHeight(0.13F));

    public static void init() {
    }
}
