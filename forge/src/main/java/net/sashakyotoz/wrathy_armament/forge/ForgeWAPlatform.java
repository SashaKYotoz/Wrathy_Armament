package net.sashakyotoz.wrathy_armament.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import net.sashakyotoz.wrathy_armament.platform.IWAPlatform;

import java.util.Optional;

public class ForgeWAPlatform implements IWAPlatform {
    private static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WrathyArmament.MOD_ID);

    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named(WANetwork.CHANNEL)
            .networkProtocolVersion(() -> WANetwork.PROTOCOL_VERSION)
            .clientAcceptedVersions(WANetwork.PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(WANetwork.PROTOCOL_VERSION::equals)
            .simpleChannel();

    public static void register(IEventBus modBus) {
        ENTITY_DATA_SERIALIZERS.register(modBus);
    }

    public static void registerPackets() {
        int index = 0;
        for (WANetwork.PacketType<?> type : WANetwork.TYPES)
            registerPacket(index++, type);
    }

    private static <T extends WAPacket> void registerPacket(int index, WANetwork.PacketType<T> type) {
        CHANNEL.messageBuilder(type.type(), index, type.toServer() ? NetworkDirection.PLAY_TO_SERVER : NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WAPacket::write)
                .decoder(type.decoder())
                .consumerMainThread((packet, context) -> type.handler().accept(packet, context.get().getSender()))
                .add();
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createBlockMenu(BlockMenuFactory<T> factory) {
        return IForgeMenuType.create((containerId, inventory, buffer) -> factory.create(containerId, inventory, buffer.readBlockPos()));
    }

    @Override
    public void openBlockMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        NetworkHooks.openScreen(player, provider, pos);
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public <T> void registerEntityDataSerializer(String name, EntityDataSerializer<T> serializer) {
        ENTITY_DATA_SERIALIZERS.register(name, () -> serializer);
    }

    @Override
    public void sendToServer(WAPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, WAPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public void sendToPlayersTracking(ServerPlayer player, WAPacket packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), packet);
    }

    @Override
    public void sendToPlayersTrackingAndSelf(ServerPlayer player, WAPacket packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    @Override
    public void sendToAll(MinecraftServer server, WAPacket packet) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
    }

    @Override
    public void fireLivingJump(LivingEntity entity) {
        ForgeHooks.onLivingJump(entity);
    }

    @Override
    public Optional<Attribute> gravityAttribute() {
        return ForgeMod.ENTITY_GRAVITY.isPresent() ? Optional.of(ForgeMod.ENTITY_GRAVITY.get()) : Optional.empty();
    }

    @Override
    public AbstractArrow customArrow(BowItem bow, AbstractArrow arrow) {
        return bow.customArrow(arrow);
    }
}
