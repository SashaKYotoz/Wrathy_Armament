package net.sashakyotoz.wrathy_armament.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

public class WrathyArmamentFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        WrathyArmament.init();
        FabricLootInjections.register();
        FabricWAPlatform.registerPackets();
        FabricVersionCheck.register();

        ServerTickEvents.END_SERVER_TICK.register(server -> OnActionsTrigger.onServerTickEnd());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> OnActionsTrigger.onServerStopped());

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (player.isSpectator())
                return InteractionResult.PASS;
            OnActionsTrigger.onAttackEntity(player, entity);
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof SwordLikeItem sword && sword.onLeftClickEntity(stack, player, entity))
                return InteractionResult.SUCCESS;
            return InteractionResult.PASS;
        });

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (!player.isSpectator())
                OnActionsTrigger.onLeftClickBlock(player, player.getItemInHand(hand));
            return InteractionResult.PASS;
        });

        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> OnActionsTrigger.canBreakBlock(player, state));

        EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, target, context) ->
                target.getItem() instanceof SwordLikeItem sword ? TriState.of(sword.supportsEnchantment(target, enchantment)) : TriState.DEFAULT);

        ServerLivingEntityEvents.AFTER_DEATH.register(OnActionsTrigger::onLivingDeath);
    }
}