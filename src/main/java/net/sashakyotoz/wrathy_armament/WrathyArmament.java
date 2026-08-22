package net.sashakyotoz.wrathy_armament;

import net.lcc.sollib.api.common.logger.SolLogger;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.WorldshardWorkbenchBlockEntity;
import net.sashakyotoz.wrathy_armament.common.network.UpdateGroupedParticlePacket;
import net.sashakyotoz.wrathy_armament.common.network.UpdateParticlePacket;
import net.sashakyotoz.wrathy_armament.registers.*;

@Mod(WrathyArmament.MOD_ID)
public class WrathyArmament {
    public static final SolModContainer MOD = new SolModContainer("Wrathy Armament", "wrathy_armament");
    public static final String MOD_ID = "wrathy_armament";

    public WrathyArmament(IEventBus bus, ModContainer container) {
        MOD.createConfig(MOD_ID, 1, Config::build);

        WrathyArmamentItems.ITEMS.register(bus);
        WrathyArmamentBlocks.BLOCKS.register(bus);
        WrathyArmamentMiscRegs.register(bus);
        WrathyArmamentBlockEntities.BLOCK_ENTITIES.register(bus);
        WrathyArmamentEntities.REGISTRY.register(bus);
        WrathyArmamentSounds.register(bus);

        bus.addListener(this::registerProviders);
        bus.addListener(this::registerPayloads);
    }

    public static SolLogger log() {
        return MOD.getLogger();
    }

    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1.0");

        registrar.playToServer(UpdateParticlePacket.TYPE, UpdateParticlePacket.STREAM_CODEC, UpdateParticlePacket::handle);
        registrar.playToClient(UpdateGroupedParticlePacket.TYPE, UpdateGroupedParticlePacket.STREAM_CODEC, UpdateGroupedParticlePacket::handle);
    }

    private void registerProviders(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(WorldshardWorkbenchBlockEntity.WORKBENCH_ITEM_HANDLER, WrathyArmamentBlockEntities.WORLDSHARD_WORKBENCH.get(),
                (workbench, side) -> new InvWrapper(workbench)
        );
    }
}