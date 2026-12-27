package net.sashakyotoz.wrathy_armament.client;

import net.lcc.sollib.api.client.SolClientRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.sashakyotoz.anitexlib.api.client.render.layer.OutlineLayer;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.client.fx.PlayerAbilityOutline;
import net.sashakyotoz.wrathy_armament.client.fx.WAFx;
import net.sashakyotoz.wrathy_armament.client.models.mobs.*;
import net.sashakyotoz.wrathy_armament.client.models.technical.*;
import net.sashakyotoz.wrathy_armament.client.particles.*;
import net.sashakyotoz.wrathy_armament.client.renderer.*;
import net.sashakyotoz.wrathy_armament.client.renderer.bosses.*;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.WeaponsOnBackLayer;
import net.sashakyotoz.wrathy_armament.client.renderer.livings.GuideRenderer;
import net.sashakyotoz.wrathy_armament.client.renderer.livings.LichMyrmidonRenderer;
import net.sashakyotoz.wrathy_armament.client.renderer.livings.TrueEyeOfCthulhuRenderer;
import net.sashakyotoz.wrathy_armament.common.blocks.renderers.ParadiseBlockEntityRenderer;
import net.sashakyotoz.wrathy_armament.common.blocks.renderers.WorldshardWorkbenchEntityRenderer;
import net.sashakyotoz.wrathy_armament.common.items.ItemWithDescription;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.common.items.data.WeaponTooltip;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlockEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class WrathyArmamentClient {
    private static final ResourceLocation BOSSBAR_SASHAKYOTOZ = WrathyArmament.makeId("textures/gui/bossbars/sashakyotoz_bossbar.png");
    private static final ResourceLocation BOSSBAR_LICH_KING = WrathyArmament.makeId("textures/gui/bossbars/lich_king_bossbar.png");
    private static final ResourceLocation BOSSBAR_JOHANNES = WrathyArmament.makeId("textures/gui/bossbars/johannes_knight_bossbar.png");
    private static final ResourceLocation BOSSBAR_MOON_LORD = WrathyArmament.makeId("textures/gui/bossbars/moon_lord_bossbar.png");
    private static final ResourceLocation BOSSBAR_HABCIAK = WrathyArmament.makeId("textures/gui/bossbars/habciak_bossbar.png");

    public static void init() {
        registerBossBar(BOSSBAR_SASHAKYOTOZ, "boss.wrathy_armament.sashakyotoz");
        registerBossBar(BOSSBAR_HABCIAK, "boss.wrathy_armament.habciak");
        registerBossBar(BOSSBAR_MOON_LORD, "entity.wrathy_armament.moon_lord");
        registerBossBar(BOSSBAR_LICH_KING, "boss.wrathy_armament.lich_king");
        registerBossBar(BOSSBAR_JOHANNES, "boss.wrathy_armament.johannes_knight", "boss.wrathy_armament.johannes_fountain");
        if (OnActionsTrigger.isPlayerAnimatorIn())
            PlayerAnimationCompat.init();
        WAFx.init();
        WeaponTooltip.detailed = Screen::hasShiftDown;
        ItemWithDescription.clientLevel = () -> Minecraft.getInstance().level;
    }

    private static void registerBossBar(ResourceLocation frame, String... names) {
        List<Component> titles = Arrays.stream(names).<Component>map(Component::translatable).toList();
        SolClientRegistries.BOSS_BAR.register(bossEvent -> titles.stream().anyMatch(bossEvent.getName()::contains),
                (guiGraphics, x, y, bossEvent) -> {
                    guiGraphics.blitSprite(ResourceLocation.withDefaultNamespace("boss_bar/" + bossEvent.getColor().getName() + "_progress"), 182, 5, 0, 0, x, y, Math.min((int) (bossEvent.getProgress() * 183.0F), 182), 5);
                    guiGraphics.blit(frame, x, y - 2, 0.0F, 0.0F, 183, 9, 183, 9);
                });
    }

    public static void registerEntityRenderers(EntityRendererRegistrar entities) {
        entities.register(WrathyArmamentEntities.ZENITH.get(), ZenithRenderer::new);
        entities.register(WrathyArmamentEntities.BLADE_OF_CHAOS.get(), BladeOfChaosRenderer::new);
        entities.register(WrathyArmamentEntities.JOHANNES_SPEAR.get(), JohannesSpearRenderer::new);
        entities.register(WrathyArmamentEntities.SASHAKYOTOZ.get(), SashaKYotozRenderer::new);
        entities.register(WrathyArmamentEntities.HABCIAK.get(), HabciakRenderer::new);
        entities.register(WrathyArmamentEntities.LICH_KING.get(), LichKingRenderer::new);
        entities.register(WrathyArmamentEntities.LICH_MYRMIDON.get(), LichMyrmidonRenderer::new);
        entities.register(WrathyArmamentEntities.JOHANNES_KNIGHT.get(), JohannesKnightRenderer::new);
        entities.register(WrathyArmamentEntities.MOON_LORD.get(), MoonLordRenderer::new);
        entities.register(WrathyArmamentEntities.TRUE_EYE_OF_CTHULHU.get(), TrueEyeOfCthulhuRenderer::new);
        entities.register(WrathyArmamentEntities.THE_GUIDE.get(), (context) -> new GuideRenderer(context, false));
        entities.register(WrathyArmamentEntities.PARTICLE_ENTITY.get(), ParticleLikeEntityRenderer::new);
        entities.register(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), HarmfulProjectileRenderer::new);
        entities.register(WrathyArmamentEntities.EYE_OF_CTHULHU_PROJECTILE.get(), ThrownItemRenderer::new);
    }

    public static void registerBlockEntityRenderers(BlockEntityRendererRegistrar blockEntities) {
        blockEntities.register(WrathyArmamentBlockEntities.WORLDSHARD_WORKBENCH.get(), WorldshardWorkbenchEntityRenderer::new);
        blockEntities.register(WrathyArmamentBlockEntities.PARADISE_BLOCK.get(), ParadiseBlockEntityRenderer::new);
    }

    public static void registerLayerDefinitions(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> layers) {
        layers.accept(LancerBackModel.LAYER_LOCATION, LancerBackModel::createBodyLayer);
        layers.accept(CopperSwordModel.LAYER_LOCATION, CopperSwordModel::createBodyLayer);
        layers.accept(ZenithModel.LAYER_LOCATION, ZenithModel::createBodyLayer);
        layers.accept(TerrabladeModel.LAYER_LOCATION, TerrabladeModel::createBodyLayer);
        layers.accept(MeowmereModel.LAYER_LOCATION, MeowmereModel::createBodyLayer);
        layers.accept(BladeOfChaosModel.LAYER_LOCATION, BladeOfChaosModel::createBodyLayer);
        layers.accept(JohannesSpearsModel.LAYER_LOCATION, JohannesSpearsModel::createBodyLayer);
        layers.accept(JohannesFountainModel.LAYER_LOCATION, JohannesFountainModel::createBodyLayer);
        layers.accept(JohannesKnightModel.LAYER_LOCATION, JohannesKnightModel::createBodyLayer);
        layers.accept(SashaKYotozModel.LAYER_LOCATION, SashaKYotozModel::createBodyLayer);
        layers.accept(LichKingModel.LAYER_LOCATION, LichKingModel::createBodyLayer);
        layers.accept(LichMyrmidonModel.LAYER_LOCATION, LichMyrmidonModel::createBodyLayer);
        layers.accept(MoonLordModel.LAYER_LOCATION, MoonLordModel::createBodyLayer);
        layers.accept(TrueEyeOfCthulhuModel.LAYER_LOCATION, TrueEyeOfCthulhuModel::createBodyLayer);
        layers.accept(ParticleLikeEntityModel.LAYER_LOCATION, ParticleLikeEntityModel::createBodyLayer);
        layers.accept(AxeProjectileModel.LAYER_LOCATION, AxeProjectileModel::createBodyLayer);
        layers.accept(DaggerProjectileModel.LAYER_LOCATION, DaggerProjectileModel::createBodyLayer);
        layers.accept(HugeSwordModel.LAYER_LOCATION, HugeSwordModel::createBodyLayer);
        layers.accept(ShieldDashModel.LAYER_LOCATION, ShieldDashModel::createBodyLayer);
        layers.accept(ForgeModel.LAYER_LOCATION, ForgeModel::createBodyLayer);
        layers.accept(BlackrazorModel.LAYER_LOCATION, BlackrazorModel::createBodyLayer);
    }

    public static void registerParticleProviders(ParticleProviderRegistrar particles) {
        particles.register(WrathyArmamentMiscRegistries.PHANTOM_RAY.get(), PhantomRayParticle::provider);
        particles.register(WrathyArmamentMiscRegistries.ZENITH_WAY.get(), ZenithWayParticle::provider);
        particles.register(WrathyArmamentMiscRegistries.FIRE_SPHERE.get(), FireSphereParticle::fireSphereProvider);
        particles.register(WrathyArmamentMiscRegistries.FROST_SOUL_RAY.get(), FrostSoulParticle::provider);
        particles.register(WrathyArmamentMiscRegistries.BEAM_SPARKLES.get(), BeamSparklesParticle::provider);
        particles.register(WrathyArmamentMiscRegistries.CAPTURED_SOUL.get(), CapturedSoulParticle::provider);
    }

    public static void registerItemColors(ItemColorRegistrar colors) {
        colors.register((pStack, pTintIndex) -> {
            float delta = SwordsData.getLights(pStack);

            return lerpColor(0xFFFFFF, 14188339, delta / 10.0F);
        }, WrathyArmamentItems.MASTER_SWORD.get());

        colors.register((pStack, pTintIndex) -> {
            float delta = SwordsData.getDamageKeep(pStack);

            return lerpColor(0xFFFFFF, 10040115, delta / 10.0F);
        }, WrathyArmamentItems.MIRROR_SWORD.get());
    }

    public static void addPlayerLayers(PlayerRenderer playerRenderer, EntityModelSet modelSet, EntityRendererProvider.Context context) {
        playerRenderer.addLayer(new OutlineLayer<>(playerRenderer, PlayerAbilityOutline::shouldRender, PlayerAbilityOutline::color));
        playerRenderer.addLayer(new WeaponsOnBackLayer<>(playerRenderer, context));
    }

    private static int lerpColor(int from, int to, float delta) {
        delta = Math.min(Math.max(delta, 0.0F), 1.0F);

        int r1 = (from >> 16) & 0xFF;
        int g1 = (from >> 8) & 0xFF;
        int b1 = from & 0xFF;

        int r2 = (to >> 16) & 0xFF;
        int g2 = (to >> 8) & 0xFF;
        int b2 = to & 0xFF;

        int r = (int) (r1 + (r2 - r1) * delta);
        int g = (int) (g1 + (g2 - g1) * delta);
        int b = (int) (b1 + (b2 - b1) * delta);

        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }

    public interface EntityRendererRegistrar {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    public interface BlockEntityRendererRegistrar {
        <T extends BlockEntity> void register(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider);
    }

    public interface ParticleProviderRegistrar {
        <T extends ParticleOptions> void register(ParticleType<T> type, ParticleEngine.SpriteParticleRegistration<T> registration);
    }

    public interface ItemColorRegistrar {
        void register(ItemColor color, ItemLike... items);
    }
}
