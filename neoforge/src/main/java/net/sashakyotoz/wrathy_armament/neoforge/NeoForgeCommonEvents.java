package net.sashakyotoz.wrathy_armament.neoforge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

@EventBusSubscriber(modid = WrathyArmament.MOD_ID)
public class NeoForgeCommonEvents {
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        OnActionsTrigger.onServerTickEnd();
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        OnActionsTrigger.onServerStopped();
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        OnActionsTrigger.onAttackEntity(event.getEntity(), event.getTarget());
    }

    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        OnActionsTrigger.onLeftClickEmpty(event.getEntity(), event.getItemStack());
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        OnActionsTrigger.onLivingDeath(event.getEntity(), event.getSource());
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        OnActionsTrigger.onRightClickItem(event.getEntity(), event.getHand(), event.getItemStack());
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        OnActionsTrigger.onLeftClickBlock(event.getEntity(), event.getItemStack());
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!OnActionsTrigger.canBreakBlock(event.getPlayer(), event.getState()))
            event.setCanceled(true);
    }
}