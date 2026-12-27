package net.sashakyotoz.wrathy_armament.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.core.MoonLordPart;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.core.WAMultipartLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

@Mixin(Level.class)
public abstract class LevelMixin implements WAMultipartLevel {
    @Unique
    private final Set<MoonLord> wrathy_armament$moonLords = new HashSet<>();

    @Override
    public Set<MoonLord> wrathy_armament$getMoonLords() {
        return this.wrathy_armament$moonLords;
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;", at = @At("RETURN"))
    private void wrathy_armament$addMoonLordParts(@Nullable Entity except, AABB box, Predicate<? super Entity> predicate, CallbackInfoReturnable<List<Entity>> cir) {
        List<Entity> result = cir.getReturnValue();
        for (MoonLord lord : this.wrathy_armament$activeMoonLords()) {
            for (MoonLordPart part : lord.getMainParts()) {
                if (part != except && part.getBoundingBox().intersects(box) && predicate.test(part) && !result.contains(part))
                    result.add(part);
            }
        }
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V", at = @At("RETURN"))
    private <T extends Entity> void wrathy_armament$addTypedMoonLordParts(EntityTypeTest<Entity, T> test, AABB box, Predicate<? super T> predicate, List<? super T> output, int limit, CallbackInfo ci) {
        for (MoonLord lord : this.wrathy_armament$activeMoonLords()) {
            for (MoonLordPart part : lord.getMainParts()) {
                if (output.size() >= limit)
                    return;
                T cast = test.tryCast(part);
                if (cast != null && part.getBoundingBox().intersects(box) && predicate.test(cast) && !output.contains(cast))
                    output.add(cast);
            }
        }
    }
}
