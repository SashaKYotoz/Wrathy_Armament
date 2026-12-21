package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCapability;
import yesman.epicfight.world.capabilities.item.WeaponCapabilityPresets;

public class WAEpicFightPresets {
    public static final ResourceLocation MISTSPLITTER_REFORGED = new ResourceLocation(WrathyArmament.MOD_ID, "mistsplitter_reforged");

    public static void register(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(MISTSPLITTER_REFORGED, item -> {
            WeaponCapability.Builder builder = (WeaponCapability.Builder) WeaponCapabilityPresets.UCHIGATANA.apply(item);
            builder.innateSkill(CapabilityItem.Styles.SHEATH, stack -> WAEpicFightSkills.MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS);
            builder.innateSkill(CapabilityItem.Styles.TWO_HAND, stack -> WAEpicFightSkills.MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS);
            return builder;
        });
    }
}
