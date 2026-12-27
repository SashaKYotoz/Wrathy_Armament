package net.sashakyotoz.wrathy_armament.fabric;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

public record FabricVersionCheck(String serverVersion) implements CustomPacketPayload {
    public static final Type<FabricVersionCheck> TYPE = new Type<>(WrathyArmament.makeId("version_check"));
    private static final StreamCodec<ByteBuf, FabricVersionCheck> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(FabricVersionCheck::new, FabricVersionCheck::serverVersion);

    public static void register() {
        PayloadTypeRegistry.configurationS2C().register(TYPE, STREAM_CODEC);
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            if (ServerConfigurationNetworking.canSend(handler, TYPE))
                ServerConfigurationNetworking.send(handler, new FabricVersionCheck(modVersion()));
            else
                handler.disconnect(Component.literal("This server requires Wrathy Armament " + modVersion()));
        });
    }

    public Component mismatchMessage() {
        return Component.translatable("multiplayer.wrathy_armament.version_mismatch", serverVersion, modVersion());
    }

    public static String modVersion() {
        return FabricLoader.getInstance().getModContainer(WrathyArmament.MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
    }

    @Override
    public Type<FabricVersionCheck> type() {
        return TYPE;
    }
}
