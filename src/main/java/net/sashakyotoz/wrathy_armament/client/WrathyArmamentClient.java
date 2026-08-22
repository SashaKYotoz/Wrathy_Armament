package net.sashakyotoz.wrathy_armament.client;

import net.lcc.sollib.api.client.SolClientRegistries;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.client.models.mobs.*;
import net.sashakyotoz.wrathy_armament.client.models.technical.*;
import net.sashakyotoz.wrathy_armament.client.particles.*;
import net.sashakyotoz.wrathy_armament.client.renderer.*;
import net.sashakyotoz.wrathy_armament.client.renderer.bosses.*;
import net.sashakyotoz.wrathy_armament.client.renderer.livings.GuideRenderer;
import net.sashakyotoz.wrathy_armament.client.renderer.livings.LichMyrmidonRenderer;
import net.sashakyotoz.wrathy_armament.client.renderer.livings.TrueEyeOfCthulhuRenderer;
import net.sashakyotoz.wrathy_armament.common.blocks.gui.WorldshardWorkbenchScreen;
import net.sashakyotoz.wrathy_armament.common.blocks.renderers.ParadiseBlockEntityRenderer;
import net.sashakyotoz.wrathy_armament.common.blocks.renderers.WorldshardWorkbenchEntityRenderer;
import net.sashakyotoz.wrathy_armament.common.items.data.MasterSwordData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlockEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

@EventBusSubscriber(value = Dist.CLIENT)
public class WrathyArmamentClient {
    private static final ResourceLocation[] BAR_BACKGROUND_SPRITES = new ResourceLocation[]{
            ResourceLocation.withDefaultNamespace("boss_bar/pink_background"),
            ResourceLocation.withDefaultNamespace("boss_bar/blue_background"),
            ResourceLocation.withDefaultNamespace("boss_bar/red_background"),
            ResourceLocation.withDefaultNamespace("boss_bar/green_background"),
            ResourceLocation.withDefaultNamespace("boss_bar/yellow_background"),
            ResourceLocation.withDefaultNamespace("boss_bar/purple_background"),
            ResourceLocation.withDefaultNamespace("boss_bar/white_background")
    };

    private static final ResourceLocation[] BAR_PROGRESS_SPRITES = new ResourceLocation[]{
            ResourceLocation.withDefaultNamespace("boss_bar/pink_progress"),
            ResourceLocation.withDefaultNamespace("boss_bar/blue_progress"),
            ResourceLocation.withDefaultNamespace("boss_bar/red_progress"),
            ResourceLocation.withDefaultNamespace("boss_bar/green_progress"),
            ResourceLocation.withDefaultNamespace("boss_bar/yellow_progress"),
            ResourceLocation.withDefaultNamespace("boss_bar/purple_progress"),
            ResourceLocation.withDefaultNamespace("boss_bar/white_progress")
    };
    private static final ResourceLocation BOSSBAR_SASHAKYOTOZ = WrathyArmament.MOD.makeID("textures/gui/bossbars/sashakyotoz_bossbar.png");
    private static final ResourceLocation BOSSBAR_LICH_KING = WrathyArmament.MOD.makeID("textures/gui/bossbars/lich_king_bossbar.png");
    private static final ResourceLocation BOSSBAR_JOHANNES = WrathyArmament.MOD.makeID("textures/gui/bossbars/johannes_knight_bossbar.png");
    private static final ResourceLocation BOSSBAR_MOON_LORD = WrathyArmament.MOD.makeID("textures/gui/bossbars/moon_lord_bossbar.png");
    private static final ResourceLocation BOSSBAR_HABCIAK = WrathyArmament.MOD.makeID("textures/gui/bossbars/habciak_bossbar.png");

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(WrathyArmamentEntities.ZENITH.get(), ZenithRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.BLADE_OF_CHAOS.get(), BladeOfChaosRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.JOHANNES_SPEAR.get(), JohannesSpearRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.SASHAKYOTOZ.get(), SashaKYotozRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.HABCIAK.get(), HabciakRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.LICH_KING.get(), LichKingRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.LICH_MYRMIDON.get(), LichMyrmidonRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.JOHANNES_KNIGHT.get(), JohannesKnightRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.MOON_LORD.get(), MoonLordRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.TRUE_EYE_OF_CTHULHU.get(), TrueEyeOfCthulhuRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.THE_GUIDE.get(), (context) -> new GuideRenderer(context, false));
        event.registerEntityRenderer(WrathyArmamentEntities.PARTICLE_ENTITY.get(), ParticleLikeEntityRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), HarmfulProjectileRenderer::new);
        event.registerEntityRenderer(WrathyArmamentEntities.EYE_OF_CTHULHU_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerBlockEntityRenderer(WrathyArmamentBlockEntities.WORLDSHARD_WORKBENCH.get(), WorldshardWorkbenchEntityRenderer::new);
        event.registerBlockEntityRenderer(WrathyArmamentBlockEntities.PARADISE_BLOCK.get(), ParadiseBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LancerBackModel.LAYER_LOCATION, LancerBackModel::createBodyLayer);
        event.registerLayerDefinition(CopperSwordModel.LAYER_LOCATION, CopperSwordModel::createBodyLayer);
        event.registerLayerDefinition(ZenithModel.LAYER_LOCATION, ZenithModel::createBodyLayer);
        event.registerLayerDefinition(TerrabladeModel.LAYER_LOCATION, TerrabladeModel::createBodyLayer);
        event.registerLayerDefinition(MeowmereModel.LAYER_LOCATION, MeowmereModel::createBodyLayer);
        event.registerLayerDefinition(BladeOfChaosModel.LAYER_LOCATION, BladeOfChaosModel::createBodyLayer);
        event.registerLayerDefinition(JohannesSpearsModel.LAYER_LOCATION, JohannesSpearsModel::createBodyLayer);
        event.registerLayerDefinition(JohannesFountainModel.LAYER_LOCATION, JohannesFountainModel::createBodyLayer);
        event.registerLayerDefinition(JohannesKnightModel.LAYER_LOCATION, JohannesKnightModel::createBodyLayer);
        event.registerLayerDefinition(SashaKYotozModel.LAYER_LOCATION, SashaKYotozModel::createBodyLayer);
        event.registerLayerDefinition(LichKingModel.LAYER_LOCATION, LichKingModel::createBodyLayer);
        event.registerLayerDefinition(LichMyrmidonModel.LAYER_LOCATION, LichMyrmidonModel::createBodyLayer);
        event.registerLayerDefinition(MoonLordModel.LAYER_LOCATION, MoonLordModel::createBodyLayer);
        event.registerLayerDefinition(TrueEyeOfCthulhuModel.LAYER_LOCATION, TrueEyeOfCthulhuModel::createBodyLayer);
        event.registerLayerDefinition(ParticleLikeEntityModel.LAYER_LOCATION, ParticleLikeEntityModel::createBodyLayer);
        event.registerLayerDefinition(AxeProjectileModel.LAYER_LOCATION, AxeProjectileModel::createBodyLayer);
        event.registerLayerDefinition(DaggerProjectileModel.LAYER_LOCATION, DaggerProjectileModel::createBodyLayer);
        event.registerLayerDefinition(HugeSwordModel.LAYER_LOCATION, HugeSwordModel::createBodyLayer);
        event.registerLayerDefinition(ShieldDashModel.LAYER_LOCATION, ShieldDashModel::createBodyLayer);
        event.registerLayerDefinition(TransparentHumanoidLayerModel.LAYER_LOCATION, TransparentHumanoidLayerModel::createBodyLayer);
        event.registerLayerDefinition(ForgeModel.LAYER_LOCATION, ForgeModel::createBodyLayer);
        event.registerLayerDefinition(BlackrazorModel.LAYER_LOCATION, BlackrazorModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onParticleSetup(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(WrathyArmamentMiscRegs.PHANTOM_RAY.get(), PhantomRayParticle::provider);
        event.registerSpriteSet(WrathyArmamentMiscRegs.ZENITH_WAY.get(), ZenithWayParticle::provider);
        event.registerSpriteSet(WrathyArmamentMiscRegs.FIRE_SPHERE.get(), FireSphereParticle::fireSphereProvider);
        event.registerSpriteSet(WrathyArmamentMiscRegs.FROST_SOUL_RAY.get(), FrostSoulParticle::provider);
        event.registerSpriteSet(WrathyArmamentMiscRegs.BEAM_SPARKLES.get(), BeamSparklesParticle::provider);
        event.registerSpriteSet(WrathyArmamentMiscRegs.CAPTURED_SOUL.get(), CapturedSoulParticle::provider);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((pStack, pTintIndex) -> {
            float delta = pStack.getOrDefault(WrathyArmamentMiscRegs.MASTER_SWORD_DATA.get(),
                    new MasterSwordData(new BlockPos(0, 0, 0), 0)).lights();

            return lerpColor(0xFFFFFF, 14188339, delta / 10.0F);
        }, WrathyArmamentItems.MASTER_SWORD.get());

        event.register((pStack, pTintIndex) -> {
            float delta = pStack.getOrDefault(WrathyArmamentMiscRegs.MIRROR_SWORD_DAMAGE_DATA.get(), 0).floatValue();

            return lerpColor(0xFFFFFF, 10040115, delta / 10.0F);
        }, WrathyArmamentItems.MIRROR_SWORD.get());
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

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(WrathyArmamentMiscRegs.WORLDSHARD_WORKBENCH.get(), WorldshardWorkbenchScreen::new);
    }

    @SubscribeEvent
    public static void clientLoad(FMLClientSetupEvent event) {
        SolClientRegistries.BOSS_BAR.register(bossEvent -> bossEvent.getName().contains(Component.translatable("boss.wrathy_armament.sashakyotoz")),
                (guiGraphics, x, y, bossEvent) -> {
                    guiGraphics.blitSprite(BAR_PROGRESS_SPRITES[bossEvent.getColor().ordinal()], 182, 5, 0, 0, x, y, (int) (bossEvent.getProgress() * 183.0F), 5);
                    guiGraphics.blit(BOSSBAR_SASHAKYOTOZ, x, y - 2, 0.0F, 0.0F, 183, 9, 183, 9);
                });

        SolClientRegistries.BOSS_BAR.register(bossEvent -> bossEvent.getName().contains(Component.translatable("boss.wrathy_armament.habciak")),
                (guiGraphics, x, y, bossEvent) -> {
                    guiGraphics.blitSprite(BAR_PROGRESS_SPRITES[bossEvent.getColor().ordinal()], 182, 5, 0, 0, x, y, (int) (bossEvent.getProgress() * 183.0F), 5);
                    guiGraphics.blit(BOSSBAR_HABCIAK, x, y - 2, 0.0F, 0.0F, 183, 9, 183, 9);
                });

        SolClientRegistries.BOSS_BAR.register(bossEvent -> bossEvent.getName().contains(Component.translatable("entity.wrathy_armament.moon_lord")),
                (guiGraphics, x, y, bossEvent) -> {
                    guiGraphics.blitSprite(BAR_PROGRESS_SPRITES[bossEvent.getColor().ordinal()], 182, 5, 0, 0, x, y, (int) (bossEvent.getProgress() * 183.0F), 5);
                    guiGraphics.blit(BOSSBAR_MOON_LORD, x, y - 2, 0.0F, 0.0F, 183, 9, 183, 9);
                });

        SolClientRegistries.BOSS_BAR.register(bossEvent -> bossEvent.getName().contains(Component.translatable("boss.wrathy_armament.lich_king")),
                (guiGraphics, x, y, bossEvent) -> {
                    guiGraphics.blitSprite(BAR_PROGRESS_SPRITES[bossEvent.getColor().ordinal()], 182, 5, 0, 0, x, y, (int) (bossEvent.getProgress() * 183.0F), 5);
                    guiGraphics.blit(BOSSBAR_LICH_KING, x, y - 2, 0.0F, 0.0F, 183, 9, 183, 9);
                });

        SolClientRegistries.BOSS_BAR.register(bossEvent ->
                        bossEvent.getName().contains(Component.translatable("boss.wrathy_armament.johannes_knight"))
                                || bossEvent.getName().contains(Component.translatable("boss.wrathy_armament.johannes_fountain")),
                (guiGraphics, x, y, bossEvent) -> {
                    guiGraphics.blitSprite(BAR_PROGRESS_SPRITES[bossEvent.getColor().ordinal()], 182, 5, 0, 0, x, y, (int) (bossEvent.getProgress() * 183.0F), 5);
                    guiGraphics.blit(BOSSBAR_JOHANNES, x, y - 2, 0.0F, 0.0F, 183, 9, 183, 9);
                });

        if (OnActionsTrigger.isPlayerAnimatorIn())
            PlayerAnimationCompat.init();
    }
}