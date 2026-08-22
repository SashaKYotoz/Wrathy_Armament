package net.sashakyotoz.wrathy_armament.registers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.client.particles.options.FireSphereParticleOption;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes.WorldshardWorkbenchRecipe;
import net.sashakyotoz.wrathy_armament.common.blocks.gui.WorldshardWorkbenchMenu;
import net.sashakyotoz.wrathy_armament.common.datagen.loot.AddItemModifier;
import net.sashakyotoz.wrathy_armament.common.datagen.loot.AddSusSandItemModifier;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.*;
import net.sashakyotoz.wrathy_armament.common.items.data.*;
import net.sashakyotoz.wrathy_armament.common.miscs.BrightnessMobEffect;
import net.sashakyotoz.wrathy_armament.common.structures.BigJigsawStructure;

import java.util.function.Function;
import java.util.function.UnaryOperator;

public class WrathyArmamentMiscRegs {
    //particles
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, WrathyArmament.MOD_ID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PHANTOM_RAY = PARTICLE_TYPES.register("phantom_ray", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ZENITH_WAY = PARTICLE_TYPES.register("zenith_way", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FROST_SOUL_RAY = PARTICLE_TYPES.register("frostsoul_ray", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BEAM_SPARKLES = PARTICLE_TYPES.register("beam_sparkles", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, ParticleType<CapturedSoulParticleOption>> CAPTURED_SOUL = registerParticle("captured_soul", true, (type) -> CapturedSoulParticleOption.CODEC, (type) -> CapturedSoulParticleOption.STREAM_CODEC);
    public static final DeferredHolder<ParticleType<?>, ParticleType<FireSphereParticleOption>> FIRE_SPHERE = registerParticle("fire_sphere", true, (type) -> FireSphereParticleOption.CODEC, (type) -> FireSphereParticleOption.STREAM_CODEC);

    public static <T extends ParticleOptions> DeferredHolder<ParticleType<?>, ParticleType<T>> registerParticle(String pKey, boolean pOverrideLimiter, Function<ParticleType<T>, MapCodec<T>> pDeserializer, Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> pCodecFactory) {
        return PARTICLE_TYPES.register(pKey, () -> new ParticleType<T>(pOverrideLimiter) {
            public MapCodec<T> codec() {
                return pDeserializer.apply(this);
            }

            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return pCodecFactory.apply(this);
            }
        });
    }

    //menus
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, WrathyArmament.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<WorldshardWorkbenchMenu>> WORLDSHARD_WORKBENCH = MENUS.register("worldshard_workbench", () -> IMenuTypeExtension.create(WorldshardWorkbenchMenu::new));
    //entity data serializers
    public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZER = DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WrathyArmament.MOD_ID);
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<JohannesKnight.KnightPose>> KNIGHT_POSE = SERIALIZER.register("knight_pose", () -> EntityDataSerializer.forValueType(JohannesKnight.KnightPose.STREAM_CODEC));
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<MoonLord.LordPose>> LORD_POSE = SERIALIZER.register("lord_pose", () -> EntityDataSerializer.forValueType(MoonLord.LordPose.STREAM_CODEC));
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<SashaKYotoz.SashaKYotozPhase>> SASHAKYOTOZ_PHASE = SERIALIZER.register("sashakyotoz_phase", () -> EntityDataSerializer.forValueType(SashaKYotoz.SashaKYotozPhase.STREAM_CODEC));
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<Habciak.HabciakPose>> HABCIAK_POSE = SERIALIZER.register("habciak_pose", () -> EntityDataSerializer.forValueType(Habciak.HabciakPose.STREAM_CODEC));
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<LichKing.KingPose>> LICH_KING_POSE = SERIALIZER.register("lich_king_pose", () -> EntityDataSerializer.forValueType(LichKing.KingPose.STREAM_CODEC));
    //mob effects
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, WrathyArmament.MOD_ID);
    public static final DeferredHolder<MobEffect, BrightnessMobEffect> BRIGHTNESS = EFFECTS.register("brightness", () -> new BrightnessMobEffect(MobEffectCategory.HARMFUL, 0xffffff));
    //loot table modifiers
    public static DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS, WrathyArmament.MOD_ID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemModifier>> ADD_ITEM = LOOT_MODIFIER_SERIALIZERS.register("add_item", AddItemModifier.CODEC_SUPPLIER);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddSusSandItemModifier>> ADD_SUS_SAND_ITEM = LOOT_MODIFIER_SERIALIZERS.register("add_sus_sand_item", AddSusSandItemModifier.CODEC_SUPPLIER);
    //components
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WrathyArmament.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> INTEGER_ID = register("integer_id",
            builder -> builder.persistent(Codec.INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MistsplitterData>> MISTSPLITTER_DATA = register("mistsplitter_data",
            builder -> builder.persistent(MistsplitterData.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ZatoichiData>> ZATOICHI_DATA = register("zatoichi_data",
            builder -> builder.persistent(ZatoichiData.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MasterSwordData>> MASTER_SWORD_DATA = register("master_sword_data",
            builder -> builder.persistent(MasterSwordData.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> MIRROR_SWORD_DAMAGE_DATA = register("mirror_sword_damage_data",
            builder -> builder.persistent(Codec.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> MURASAMA_SPEED_DATA = register("murasama_speed_data",
            builder -> builder.persistent(Codec.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlackrazorData>> BLACKRAZOR_DATA = register("blackrazor_data",
            builder -> builder.persistent(BlackrazorData.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WrathySwordData>> WRATHY_SWORD_DATA = register("wrathy_sword_data",
            builder -> builder.persistent(WrathySwordData.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WrathySwordExtraData>> WRATHY_SWORD_EXTRA_DATA = register("wrathy_sword_extra_data",
            builder -> builder.persistent(WrathySwordExtraData.CODEC));

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name,
                                                                                           UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return DATA_COMPONENT_TYPES.register(name, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    //recipes
    public static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, WrathyArmament.MOD_ID);
    public static final DeferredHolder<RecipeSerializer<?>, WorldshardWorkbenchRecipe.Serializer> WORLDSHARD_WORKBENCH_CRAFTING =
            RECIPES.register("worldshard_workbench_crafting", () -> WorldshardWorkbenchRecipe.Serializer.INSTANCE);
    //tabs
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WrathyArmament.MOD_ID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WRATHY_ARMAMENT_TAB = CREATIVE_MODE_TABS.register("wrathy_armament_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("creativetab.wrathy_armament_tab"))
            .icon(() -> WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get().asItem().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(WrathyArmamentBlocks.WORLDSHARD_WORKBENCH.get());
                output.accept(WrathyArmamentItems.PHANTOM_LANCER.get());
                output.accept(WrathyArmamentItems.MIRROR_SWORD.get());
                output.accept(WrathyArmamentItems.ZENITH.get());
                output.accept(WrathyArmamentItems.JOHANNES_SWORD.get());
                output.accept(WrathyArmamentItems.BLACKRAZOR.get());
                output.accept(WrathyArmamentItems.MASTER_SWORD.get());
                output.accept(WrathyArmamentItems.BLADE_OF_CHAOS.get());
                output.accept(WrathyArmamentItems.FROSTMOURNE.get());
                output.accept(WrathyArmamentItems.MURASAMA.get());
                output.accept(WrathyArmamentItems.MISTSPLITTER_REFORGED.get());
                output.accept(WrathyArmamentItems.HALF_ZATOICHI.get());
                output.accept(WrathyArmamentItems.COPPER_SWORD.get());
                output.accept(WrathyArmamentItems.MEOWMERE.get());
                output.accept(WrathyArmamentItems.MYTHRIL_INGOT.get());
                output.accept(WrathyArmamentItems.LUNAR_VOODOO_DOLL.get());
                output.accept(WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL.get());
                output.accept(WrathyArmamentItems.SHARD_OF_ORICHALCUM.get());
                output.accept(WrathyArmamentItems.SHARD_OF_MECHANVIL.get());
                output.accept(WrathyArmamentItems.SHARD_OF_NETHERNESS.get());
            }).build());

    //structures
    public static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, WrathyArmament.MOD_ID);
    public static DeferredHolder<StructureType<?>, StructureType<BigJigsawStructure>> BIG_JIGSAW = STRUCTURES.register("big_jigsaw", () -> () -> BigJigsawStructure.CODEC);

    public static void register(IEventBus bus) {
        PARTICLE_TYPES.register(bus);
        EFFECTS.register(bus);
        MENUS.register(bus);
        RECIPES.register(bus);
        CREATIVE_MODE_TABS.register(bus);
        SERIALIZER.register(bus);
        LOOT_MODIFIER_SERIALIZERS.register(bus);
        DATA_COMPONENT_TYPES.register(bus);
        STRUCTURES.register(bus);
    }
}