package net.sashakyotoz.wrathy_armament.client.renderer.bosses;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.sashakyotoz.wrathy_armament.client.models.mobs.HierarchicalPlayerModel;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HabciakRenderer extends FixedDeathAnimationMobRenderer<Habciak, HierarchicalPlayerModel<Habciak>> {
    private static final Map<UUID, Skin> SEEN_SKINS = new HashMap<>();
    private final HierarchicalPlayerModel<Habciak> slimModel;
    private final HierarchicalPlayerModel<Habciak> normalModel;

    public HabciakRenderer(EntityRendererProvider.Context context) {
        super(context, new HierarchicalPlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0);
        slimModel = new HierarchicalPlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        normalModel = this.model;
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new ElytraLayer<>(this, context.getModelSet()));
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new ArrowLayer<>(context, this));
    }

    @Override
    public void render(Habciak habciak, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        this.model = mirroredSkin(habciak).slim() ? slimModel : normalModel;
        this.setOuterLayerVisibility(habciak);
        this.setArmPoses(habciak);
        super.render(habciak, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    private void setOuterLayerVisibility(Habciak habciak) {
        Player player = habciak.getMirroredPlayer().map(uuid -> habciak.level().getPlayerByUUID(uuid)).orElse(null);
        this.model.hat.visible = player == null || player.isModelPartShown(PlayerModelPart.HAT);
        this.model.jacket.visible = player == null || player.isModelPartShown(PlayerModelPart.JACKET);
        this.model.rightSleeve.visible = player == null || player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        this.model.leftSleeve.visible = player == null || player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        this.model.rightPants.visible = player == null || player.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        this.model.leftPants.visible = player == null || player.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
    }

    private void setArmPoses(Habciak habciak) {
        HumanoidModel.ArmPose mainHand = armPose(habciak, InteractionHand.MAIN_HAND);
        HumanoidModel.ArmPose offHand = armPose(habciak, InteractionHand.OFF_HAND);
        if (mainHand.isTwoHanded())
            offHand = habciak.getOffhandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        boolean rightHanded = habciak.getMainArm() == HumanoidArm.RIGHT;
        this.model.rightArmPose = rightHanded ? mainHand : offHand;
        this.model.leftArmPose = rightHanded ? offHand : mainHand;
    }

    private static HumanoidModel.ArmPose armPose(Habciak habciak, InteractionHand hand) {
        ItemStack stack = habciak.getItemInHand(hand);
        if (stack.isEmpty())
            return HumanoidModel.ArmPose.EMPTY;
        if (habciak.isUsingItem() && habciak.getUsedItemHand() == hand) {
            return switch (stack.getUseAnimation()) {
                case BLOCK -> HumanoidModel.ArmPose.BLOCK;
                case BOW -> HumanoidModel.ArmPose.BOW_AND_ARROW;
                case SPEAR -> HumanoidModel.ArmPose.THROW_SPEAR;
                case CROSSBOW -> HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                default -> HumanoidModel.ArmPose.ITEM;
            };
        }
        return stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack) ? HumanoidModel.ArmPose.CROSSBOW_HOLD : HumanoidModel.ArmPose.ITEM;
    }

    protected void scale(Habciak habciak, PoseStack pPoseStack, float pPartialTickTime) {
        float f = 0.9375F;
        pPoseStack.scale(f, f, f);
        this.model.turnWholeBody(habciak, pPoseStack, this.getBob(habciak, pPartialTickTime));
    }

    private static Skin mirroredSkin(Habciak habciak) {
        UUID uuid = habciak.getMirroredPlayer().orElse(habciak.getUUID());
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(uuid);
        if (info != null) {
            Skin skin = new Skin(info.getSkinLocation(), info.getModelName().equals("slim"));
            SEEN_SKINS.put(uuid, skin);
            return skin;
        }
        Skin seen = SEEN_SKINS.get(uuid);
        return seen != null ? seen : new Skin(DefaultPlayerSkin.getDefaultSkin(uuid), DefaultPlayerSkin.getSkinModelName(uuid).equals("slim"));
    }

    @Override
    public ResourceLocation getTextureLocation(Habciak habciak) {
        return mirroredSkin(habciak).texture();
    }

    private record Skin(ResourceLocation texture, boolean slim) {
    }
}
