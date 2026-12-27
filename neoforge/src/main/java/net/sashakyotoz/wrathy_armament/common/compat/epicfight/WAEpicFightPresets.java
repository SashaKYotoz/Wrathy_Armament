package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import yesman.epicfight.api.event.types.registry.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.api.ex_cap.data.Moveset;
import yesman.epicfight.registry.deferred.MovesetRegister;
import yesman.epicfight.registry.deferred.holders.DeferredMoveset;
import yesman.epicfight.registry.entries.EpicFightItemCapabilityPresets;
import yesman.epicfight.registry.entries.EpicFightMovesets;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

public class WAEpicFightPresets {
    public static final ResourceLocation MISTSPLITTER_REFORGED = WrathyArmament.makeId("mistsplitter_reforged");
    public static final MovesetRegister MOVESETS = MovesetRegister.create(WrathyArmament.MOD_ID);
    public static final DeferredMoveset MISTSPLITTER_DRAWN = MOVESETS.registerMoveset("mistsplitter_drawn", () -> Moveset.builder()
            .parent(EpicFightMovesets.UCHIGATANA_BASE)
            .addInnateSkill((stack, playerpatch) -> WAEpicFightSkills.MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS.get()));
    public static final DeferredMoveset MISTSPLITTER_SHEATHED = MOVESETS.registerMoveset("mistsplitter_sheathed", () -> Moveset.builder()
            .parent(EpicFightMovesets.UCHIGATANA_SHEATHED)
            .addInnateSkill((stack, playerpatch) -> WAEpicFightSkills.MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS.get()));

    public static void register(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(MISTSPLITTER_REFORGED, item -> ((WeaponCapability.Builder) EpicFightItemCapabilityPresets.UCHIGATANA.get()).copy()
                .canBePlacedOffhand(false)
                .addMoveset(CapabilityItem.Styles.TWO_HAND, MISTSPLITTER_DRAWN)
                .addMoveset(CapabilityItem.Styles.SHEATH, MISTSPLITTER_SHEATHED));
    }
}
