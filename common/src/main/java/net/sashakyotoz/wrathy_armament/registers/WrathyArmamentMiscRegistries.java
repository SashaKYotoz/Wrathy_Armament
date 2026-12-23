package net.sashakyotoz.wrathy_armament.registers;

import com.mojang.serialization.Codec;
import net.lcc.sollib.api.common.registry.holder.EffectHolder;
import net.lcc.sollib.api.common.registry.holder.EnchantHolder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.client.particles.options.FireSphereParticleOption;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes.WorldshardWorkbenchRecipe;
import net.sashakyotoz.wrathy_armament.common.blocks.gui.WorldshardWorkbenchMenu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.*;
import net.sashakyotoz.wrathy_armament.common.miscs.BrightnessMobEffect;
import net.sashakyotoz.wrathy_armament.common.miscs.enchants.NightmareJumping;
import net.sashakyotoz.wrathy_armament.common.miscs.enchants.PhantomFury;
import net.sashakyotoz.wrathy_armament.common.miscs.enchants.Phantoquake;
import net.sashakyotoz.wrathy_armament.mixin.accessor.SimpleParticleTypeAccessor;
import net.sashakyotoz.wrathy_armament.platform.WAPlatform;
import net.sashakyotoz.wrathy_armament.registers.holder.WAHolders;

import java.util.function.Function;
import java.util.function.Supplier;

public class WrathyArmamentMiscRegistries {
    public static final WAHolders.ParticleTypeHolder<SimpleParticleType> PHANTOM_RAY = WARegistryHelper.particle("phantom_ray", () -> SimpleParticleTypeAccessor.wrathy_armament$create(true));
    public static final WAHolders.ParticleTypeHolder<SimpleParticleType> ZENITH_WAY = WARegistryHelper.particle("zenith_way", () -> SimpleParticleTypeAccessor.wrathy_armament$create(true));
    public static final WAHolders.ParticleTypeHolder<ParticleType<FireSphereParticleOption>> FIRE_SPHERE = registerParticle("fire_sphere", true, FireSphereParticleOption.DESERIALIZER, (fireSphereParticleType) -> FireSphereParticleOption.CODEC);
    public static final WAHolders.ParticleTypeHolder<SimpleParticleType> FROST_SOUL_RAY = WARegistryHelper.particle("frostsoul_ray", () -> SimpleParticleTypeAccessor.wrathy_armament$create(true));
    public static final WAHolders.ParticleTypeHolder<SimpleParticleType> BEAM_SPARKLES = WARegistryHelper.particle("beam_sparkles", () -> SimpleParticleTypeAccessor.wrathy_armament$create(true));
    public static final WAHolders.ParticleTypeHolder<ParticleType<CapturedSoulParticleOption>> CAPTURED_SOUL = registerParticle("captured_soul", true, CapturedSoulParticleOption.DESERIALIZER, (soul) -> CapturedSoulParticleOption.CODEC);

    public static <T extends ParticleOptions> WAHolders.ParticleTypeHolder<ParticleType<T>> registerParticle(String pKey, boolean pOverrideLimiter, ParticleOptions.Deserializer<T> pDeserializer, final Function<ParticleType<T>, Codec<T>> pCodecFactory) {
        return WARegistryHelper.particle(pKey, () -> new ParticleType<T>(pOverrideLimiter, pDeserializer) {
            @Override
            public Codec<T> codec() {
                return pCodecFactory.apply(this);
            }
        });
    }

    public static final EnchantHolder PHANTOM_FURY = WARegistryHelper.enchantment("phantom_fury", () -> new PhantomFury(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.values()));
    public static final EnchantHolder NIGHTMARE_JUMPING = WARegistryHelper.enchantment("nightmare_jumping", () -> new NightmareJumping(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.values()));
    public static final EnchantHolder PHANTOQUAKE = WARegistryHelper.enchantment("phantoquake", () -> new Phantoquake(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.values()));

    public static final WAHolders.MenuTypeHolder<WorldshardWorkbenchMenu> WORLDSHARD_WORKBENCH = WARegistryHelper.menu("worldshard_workbench",
            () -> WAPlatform.INSTANCE.createBlockMenu(WorldshardWorkbenchMenu::new));

    public static final Supplier<EntityDataSerializer<JohannesKnight.KnightPose>> KNIGHT_POSE = serializer("knight_pose", EntityDataSerializer.simpleEnum(JohannesKnight.KnightPose.class));
    public static final Supplier<EntityDataSerializer<MoonLord.LordPose>> LORD_POSE = serializer("lord_pose", EntityDataSerializer.simpleEnum(MoonLord.LordPose.class));
    public static final Supplier<EntityDataSerializer<SashaKYotoz.SashaKYotozPhase>> SASHAKYOTOZ_PHASE = serializer("sashakyotoz_phase", EntityDataSerializer.simpleEnum(SashaKYotoz.SashaKYotozPhase.class));
    public static final Supplier<EntityDataSerializer<Habciak.HabciakPose>> HABCIAK_POSE = serializer("habciak_pose", EntityDataSerializer.simpleEnum(Habciak.HabciakPose.class));
    public static final Supplier<EntityDataSerializer<LichKing.KingPose>> LICH_KING_POSE = serializer("lich_king_pose", EntityDataSerializer.simpleEnum(LichKing.KingPose.class));

    private static <T> Supplier<EntityDataSerializer<T>> serializer(String name, EntityDataSerializer<T> serializer) {
        WAPlatform.INSTANCE.registerEntityDataSerializer(name, serializer);
        return () -> serializer;
    }

    public static final EffectHolder BRIGHTNESS = WARegistryHelper.effect("brightness", () -> new BrightnessMobEffect(MobEffectCategory.HARMFUL, 0xffffff).setFactorDataFactory(() -> new MobEffectInstance.FactorData(22)));

    public static final WAHolders.RecipeSerializerHolder<WorldshardWorkbenchRecipe.Serializer> WORLDSHARD_WORKBENCH_CRAFTING =
            WARegistryHelper.recipeSerializer("worldshard_workbench_crafting", () -> WorldshardWorkbenchRecipe.Serializer.INSTANCE);

    public static final WAHolders.RecipeTypeHolder<WorldshardWorkbenchRecipe.Type> WORLDSHARD_WORKBENCH_CRAFTING_TYPE =
            WARegistryHelper.recipeType("worldshard_workbench_crafting", () -> WorldshardWorkbenchRecipe.Type.INSTANCE);

    public static final WAHolders.CreativeTabHolder WRATHY_ARMAMENT_TAB = WARegistryHelper.creativeTab("wrathy_armament_tab", () -> WAPlatform.INSTANCE.creativeTabBuilder()
            .title(Component.translatable("creativetab.wrathy_armament_tab"))
            .icon(() -> WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get().asItem().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get());
                output.accept(WrathyArmamentItems.PHANTOM_LANCER.get());
                output.accept(WrathyArmamentItems.MIRROR_SWORD.get());
                output.accept(WrathyArmamentItems.ZENITH.get());
                output.accept(WrathyArmamentItems.JOHANNES_SWORD.get());
                output.accept(WrathyArmamentItems.MASTER_SWORD.get());
                output.accept(WrathyArmamentItems.BLADE_OF_CHAOS.get());
                output.accept(WrathyArmamentItems.FROSTMOURNE.get());
                output.accept(WrathyArmamentItems.MURASAMA.get());
                output.accept(WrathyArmamentItems.MISTSPLITTER_REFORGED.get());
                output.accept(WrathyArmamentItems.HALF_ZATOICHI.get());
                output.accept(WrathyArmamentItems.BLACKRAZOR.get());
                output.accept(WrathyArmamentItems.PURE_NAIL.get());
                output.accept(WrathyArmamentItems.CRACKED_NAIL.get());
                output.accept(WrathyArmamentItems.MEOWMERE.get());
                output.accept(WrathyArmamentItems.COPPER_SWORD.get());
                output.accept(WrathyArmamentItems.MYTHRIL_INGOT.get());
                output.accept(WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL.get());
                output.accept(WrathyArmamentItems.SHARD_OF_ORICHALCUM.get());
                output.accept(WrathyArmamentItems.SHARD_OF_MECHANVIL.get());
                output.accept(WrathyArmamentItems.SHARD_OF_NETHERNESS.get());
                output.accept(WrathyArmamentItems.LUNAR_VOODOO_DOLL.get());
                output.accept(WrathyArmamentItems.MERIDIA_BEACON.get());
            }).build());

    public static void init() {
    }
}
