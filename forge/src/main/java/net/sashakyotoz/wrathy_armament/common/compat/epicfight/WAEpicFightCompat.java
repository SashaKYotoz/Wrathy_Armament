package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.compat.WACompatHooks;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.data.conditions.Condition;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.nio.file.Path;
import java.util.function.Supplier;

public class WAEpicFightCompat {
    public static final String PACK_ID = "wrathy_armament:epic_fight";
    public static final String PACK_PATH = "datapacks/epic_fight";
    public static final DeferredRegister<Supplier<Condition<?>>> CONDITIONS = DeferredRegister.create(new ResourceLocation("epicfight", "conditions"), WrathyArmament.MOD_ID);

    static {
        CONDITIONS.register("offhand_item", () -> WAOffhandItemCondition::new);
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WAEpicFightCompat::registerPack);
        modEventBus.addListener(WAEpicFightCompat::commonSetup);
        modEventBus.addListener(WAEpicFightAnimations::register);
        modEventBus.addListener(WAEpicFightSkills::register);
        modEventBus.addListener(WAEpicFightPresets::register);
        CONDITIONS.register(modEventBus);
        WACompatHooks.abilityInputTakenOver = WAEpicFightCompat::isWAInnateActive;
        WACompatHooks.compatDrivenAttack = WAEpicFightCompat::isWAInnateActive;
        WACompatHooks.compatAnimating = WAEpicFightCompat::isWAInnateActive;
        WACompatHooks.compatAttackEnder = WAEpicFightCompat::endAttackAnimation;
    }

    public static boolean isWAInnateActive(Player player) {
        PlayerPatch<?> playerpatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (playerpatch == null || !playerpatch.isEpicFightMode())
            return false;
        ItemStack stack = player.getMainHandItem();
        return EpicFightCapabilities.getItemStackCapability(stack).getInnateSkill(playerpatch, stack) instanceof WAInnateSkill;
    }

    @SuppressWarnings("unchecked")
    public static void endAttackAnimation(Player player) {
        PlayerPatch<?> playerpatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (playerpatch == null)
            return;
        AssetAccessor<? extends DynamicAnimation> current = playerpatch.getAnimator().getPlayerFor(null).getAnimation();
        if (current != null && current.get() instanceof AttackAnimation)
            playerpatch.stopPlaying((AssetAccessor<? extends StaticAnimation>) current);
    }

    public static void registerPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA)
            return;
        Path path = ModList.get().getModFileById(WrathyArmament.MOD_ID).getFile().findResource(PACK_PATH);
        Pack pack = Pack.readMetaAndCreate(
                PACK_ID,
                Component.translatable("pack.wrathy_armament.epic_fight"),
                false,
                id -> new PathPackResources(id, path, false),
                PackType.SERVER_DATA,
                Pack.Position.TOP,
                PackSource.create(name -> Component.translatable("pack.nameAndSource", name,
                        Component.translatable("pack.source.builtin")).withStyle(ChatFormatting.GRAY), true)
        );
        if (pack != null)
            event.addRepositorySource(consumer -> consumer.accept(pack));
    }

    public static void commonSetup(FMLCommonSetupEvent event) {
        if (OnActionsTrigger.isBetterCombatIn())
            WrathyArmament.log().warn("Epic Fight and Better Combat are both installed. They are not compatible with each other. Wrathy Armament uses its Epic Fight integration and turns off its Better Combat hooks.");
    }
}
