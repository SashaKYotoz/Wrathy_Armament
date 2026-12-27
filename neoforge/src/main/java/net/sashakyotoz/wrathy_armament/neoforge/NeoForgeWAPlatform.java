package net.sashakyotoz.wrathy_armament.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import net.sashakyotoz.wrathy_armament.platform.IWAPlatform;

import java.util.Optional;

public class NeoForgeWAPlatform implements IWAPlatform {
    private static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, WrathyArmament.MOD_ID);

    public static void register(IEventBus modBus) {
        ENTITY_DATA_SERIALIZERS.register(modBus);
        modBus.addListener(NeoForgeWAPlatform::registerPackets);
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(ModList.get().getModFileById(WrathyArmament.MOD_ID).versionString());
        for (WANetwork.PacketType<?> type : WANetwork.TYPES)
            registerPacket(registrar, type);
    }

    private static <T extends WAPacket> void registerPacket(PayloadRegistrar registrar, WANetwork.PacketType<T> type) {
        if (type.toServer())
            registrar.playToServer(type.id(), type.codec(), (packet, context) -> type.handler().accept(packet, (ServerPlayer) context.player()));
        else
            registrar.playToClient(type.id(), type.codec(), (packet, context) -> type.handler().accept(packet, null));
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createBlockMenu(BlockMenuFactory<T> factory) {
        return IMenuTypeExtension.create((containerId, inventory, buffer) -> factory.create(containerId, inventory, buffer.readBlockPos()));
    }

    @Override
    public void openBlockMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        player.openMenu(provider, pos);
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
    public void sendToPlayersTracking(ServerPlayer player, WAPacket packet) {
        PacketDistributor.sendToPlayersTrackingEntity(player, packet);
    }

    @Override
    public Optional<Holder<Attribute>> gravityAttribute() {
        return Optional.of(Attributes.GRAVITY);
    }

    @Override
    public AbstractArrow customArrow(ItemStack weapon, ItemStack projectile, AbstractArrow arrow) {
        return weapon.getItem() instanceof ProjectileWeaponItem item ? item.customArrow(arrow, projectile, weapon) : arrow;
    }
}
