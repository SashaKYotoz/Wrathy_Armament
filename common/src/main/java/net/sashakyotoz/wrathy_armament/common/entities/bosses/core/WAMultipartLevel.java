package net.sashakyotoz.wrathy_armament.common.entities.bosses.core;

import net.minecraft.world.entity.Entity;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;

import java.util.List;
import java.util.Set;

public interface WAMultipartLevel {
    Set<MoonLord> wrathy_armament$getMoonLords();

    default List<MoonLord> wrathy_armament$activeMoonLords() {
        Set<MoonLord> moonLords = this.wrathy_armament$getMoonLords();
        if (moonLords.isEmpty())
            return List.of();
        moonLords.removeIf(Entity::isRemoved);
        return List.copyOf(moonLords);
    }
}
