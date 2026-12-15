package net.sashakyotoz.wrathy_armament.fabric;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CreativeModeTab;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import net.sashakyotoz.wrathy_armament.fabric.client.FabricClientNetworking;
import net.sashakyotoz.wrathy_armament.platform.IWAPlatform;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class FabricWAPlatform implements IWAPlatform {
    public static void registerServerReceivers() {
        for (WANetwork.PacketType<?> type : WANetwork.TYPES) {
            if (type.toServer())
                registerServerReceiver(type);
        }
    }

    private static <T extends WAPacket> void registerServerReceiver(WANetwork.PacketType<T> type) {
        ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, handler, buffer, sender) -> {
            T packet = type.decoder().apply(buffer);
            server.execute(() -> type.handler().accept(packet, player));
        });
    }

    public static FriendlyByteBuf encode(WAPacket packet) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        packet.write(buffer);
        return buffer;
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createBlockMenu(BlockMenuFactory<T> factory) {
        return new ExtendedScreenHandlerType<>((containerId, inventory, buffer) -> factory.create(containerId, inventory, buffer.readBlockPos()));
    }

    @Override
    public void openBlockMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayer serverPlayer, FriendlyByteBuf buffer) {
                buffer.writeBlockPos(pos);
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player menuPlayer) {
                return provider.createMenu(containerId, inventory, menuPlayer);
            }
        });
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    @Override
    public <T> void registerEntityDataSerializer(String name, EntityDataSerializer<T> serializer) {
        EntityDataSerializers.registerSerializer(serializer);
    }

    @Override
    public void fireLivingJump(LivingEntity entity) {
    }

    @Override
    public Optional<Attribute> gravityAttribute() {
        return Optional.empty();
    }

    @Override
    public AbstractArrow customArrow(BowItem bow, AbstractArrow arrow) {
        return arrow;
    }

    @Override
    public void sendToServer(WAPacket packet) {
        FabricClientNetworking.sendToServer(WANetwork.typeOf(packet).id(), encode(packet));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, WAPacket packet) {
        ServerPlayNetworking.send(player, WANetwork.typeOf(packet).id(), encode(packet));
    }

    @Override
    public void sendToPlayersTracking(ServerPlayer player, WAPacket packet) {
        for (ServerPlayer tracking : PlayerLookup.tracking(player)) {
            if (tracking != player)
                this.sendToPlayer(tracking, packet);
        }
    }

    @Override
    public void sendToPlayersTrackingAndSelf(ServerPlayer player, WAPacket packet) {
        for (ServerPlayer tracking : PlayerLookup.tracking(player)) {
            if (tracking != player)
                this.sendToPlayer(tracking, packet);
        }
        this.sendToPlayer(player, packet);
    }

    @Override
    public void sendToAll(MinecraftServer server, WAPacket packet) {
        for (ServerPlayer player : PlayerLookup.all(server))
            this.sendToPlayer(player, packet);
    }
}
