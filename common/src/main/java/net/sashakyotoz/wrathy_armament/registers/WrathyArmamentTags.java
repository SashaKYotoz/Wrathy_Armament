package net.sashakyotoz.wrathy_armament.registers;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

public class WrathyArmamentTags {
    public static class Items {
        public static TagKey<Item> HABCIAK_CAN_USE = TagKey.create(Registries.ITEM, WrathyArmament.makeId("habciak_can_use"));
    }

    public static class Structures {
        public static TagKey<Structure> VISIBLE_FOR_MASTER_SWORD = tag("visible_for_master_sword");

        private static TagKey<Structure> tag(String name) {
            return TagKey.create(Registries.STRUCTURE, WrathyArmament.makeId(name));
        }
    }
}