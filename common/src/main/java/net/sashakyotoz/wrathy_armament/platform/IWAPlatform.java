package net.sashakyotoz.wrathy_armament.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;

import java.util.Optional;

public interface IWAPlatform {
    <T extends AbstractContainerMenu> MenuType<T> createBlockMenu(BlockMenuFactory<T> factory);

    void openBlockMenu(ServerPlayer player, MenuProvider provider, BlockPos pos);

    CreativeModeTab.Builder creativeTabBuilder();

    <T> void registerEntityDataSerializer(String name, EntityDataSerializer<T> serializer);

    void fireLivingJump(LivingEntity entity);

    Optional<Attribute> gravityAttribute();

    AbstractArrow customArrow(BowItem bow, AbstractArrow arrow);

    void sendToServer(WAPacket packet);

    void sendToPlayer(ServerPlayer player, WAPacket packet);

    void sendToPlayersTracking(ServerPlayer player, WAPacket packet);

    void sendToPlayersTrackingAndSelf(ServerPlayer player, WAPacket packet);

    void sendToAll(MinecraftServer server, WAPacket packet);

    @FunctionalInterface
    interface BlockMenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory inventory, BlockPos pos);
    }
}
