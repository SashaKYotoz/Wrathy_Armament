package net.sashakyotoz.wrathy_armament.fabric;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import net.sashakyotoz.wrathy_armament.platform.IWAPlatform;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class FabricWAPlatform implements IWAPlatform {
    public static void registerPackets() {
        for (WANetwork.PacketType<?> type : WANetwork.TYPES)
            registerPacket(type);
    }

    private static <T extends WAPacket> void registerPacket(WANetwork.PacketType<T> type) {
        (type.toServer() ? PayloadTypeRegistry.playC2S() : PayloadTypeRegistry.playS2C()).register(type.id(), type.codec());
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createBlockMenu(BlockMenuFactory<T> factory) {
        return new ExtendedScreenHandlerType<>(factory::create, BlockPos.STREAM_CODEC);
    }

    @Override
    public void openBlockMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        player.openMenu(new ExtendedScreenHandlerFactory<BlockPos>() {
            @Override
            public BlockPos getScreenOpeningData(ServerPlayer serverPlayer) {
                return pos;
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
    public Optional<Holder<Attribute>> gravityAttribute() {
        return Optional.empty();
    }

    @Override
    public AbstractArrow customArrow(ItemStack weapon, ItemStack projectile, AbstractArrow arrow) {
        return arrow;
    }

    @Override
    public void sendToPlayersTracking(ServerPlayer player, WAPacket packet) {
        for (ServerPlayer tracking : PlayerLookup.tracking(player)) {
            if (tracking != player)
                ServerPlayNetworking.send(tracking, packet);
        }
    }
}
