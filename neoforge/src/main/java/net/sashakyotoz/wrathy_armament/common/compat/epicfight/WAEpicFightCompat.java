package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.compat.WACompatHooks;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.data.conditions.Condition;
import yesman.epicfight.registry.EpicFightRegistries;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;

public class WAEpicFightCompat {
    public static final DeferredRegister<Supplier<Condition<?>>> CONDITIONS = DeferredRegister.create(EpicFightRegistries.Keys.CONDITION, WrathyArmament.MOD_ID);

    static {
        CONDITIONS.register("offhand_item", () -> WAOffhandItemCondition::new);
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WAEpicFightCompat::registerPack);
        modEventBus.addListener(WAEpicFightCompat::commonSetup);
        modEventBus.addListener(WAEpicFightAnimations::register);
        WAEpicFightSkills.SKILLS.register(modEventBus);
        WAEpicFightPresets.MOVESETS.register(modEventBus);
        CONDITIONS.register(modEventBus);
        EpicFightEventHooks.Registry.WEAPON_CAPABILITY_PRESET.registerEvent(WAEpicFightPresets::register);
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
        Path path = ModList.get().getModFileById(WrathyArmament.MOD_ID).getFile().findResource("datapacks/epic_fight");
        Pack pack = Pack.readMetaAndCreate(
                new PackLocationInfo(
                        "wrathy_armament:epic_fight",
                        Component.translatable("pack.wrathy_armament.epic_fight"),
                        PackSource.create(name -> Component.translatable("pack.nameAndSource", name,
                                Component.translatable("pack.source.builtin")).withStyle(ChatFormatting.GRAY), true),
                        Optional.empty()
                ),
                new PathPackResources.PathResourcesSupplier(path),
                PackType.SERVER_DATA,
                new PackSelectionConfig(false, Pack.Position.TOP, false)
        );
        if (pack != null)
            event.addRepositorySource(consumer -> consumer.accept(pack));
    }

    public static void commonSetup(FMLCommonSetupEvent event) {
        if (OnActionsTrigger.isBetterCombatIn())
            WrathyArmament.log().warn("Epic Fight and Better Combat are both installed. They are not compatible with each other. Wrathy Armament uses its Epic Fight integration and turns off its Better Combat hooks.");
    }
}
