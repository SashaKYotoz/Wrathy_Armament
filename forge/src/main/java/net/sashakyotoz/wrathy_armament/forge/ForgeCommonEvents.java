package net.sashakyotoz.wrathy_armament.forge;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

@Mod.EventBusSubscriber(modid = WrathyArmament.MOD_ID)
public class ForgeCommonEvents {
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END)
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
        OnActionsTrigger.onLeftClickBlock(event.getEntity(), event.getLevel(), event.getPos(), event.getHand(), event.getItemStack());
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!OnActionsTrigger.canBreakBlock(event.getPlayer()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        OnActionsTrigger.onLivingAttack(event.getEntity(), event.getSource(), event.getAmount());
    }
}
