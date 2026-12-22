package net.sashakyotoz.wrathy_armament.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

public class WrathyArmamentFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        WrathyArmament.init();
        FabricLootInjections.register();

        FabricLoader.getInstance().getModContainer(WrathyArmament.MOD_ID).ifPresent(container ->
                ResourceManagerHelper.registerBuiltinResourcePack(WrathyArmament.makeId("pixel_wrathy_swords"), container,
                        Component.translatable("pack.wrathy_armament"), ResourcePackActivationType.NORMAL));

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

        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!player.isSpectator() && !player.getCooldowns().isOnCooldown(stack.getItem()))
                OnActionsTrigger.onRightClickItem(player, hand, stack);
            return InteractionResultHolder.pass(stack);
        });

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (!player.isSpectator())
                OnActionsTrigger.onLeftClickBlock(player, level, pos, hand, player.getItemInHand(hand));
            return InteractionResult.PASS;
        });

        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> OnActionsTrigger.canBreakBlock(player));

        ServerLivingEntityEvents.AFTER_DEATH.register(OnActionsTrigger::onLivingDeath);
    }
}