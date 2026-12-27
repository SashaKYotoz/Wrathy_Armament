package net.sashakyotoz.wrathy_armament.mixin.compat;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.bettercombat.utils.AttributeModifierHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = AttributeModifierHelper.class, remap = false)
public class BetterCombatAttributesMixin {
    @Inject(method = "modifierMultimap", at = @At("RETURN"), cancellable = true, require = 0)
    private static void wrathy_armament$weaponModifiers(ItemStack stack, CallbackInfoReturnable<Multimap<Holder<Attribute>, AttributeModifier>> cir) {
        if (stack.getItem() instanceof SwordLikeItem) {
            Multimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
            stack.forEachModifier(EquipmentSlot.MAINHAND, modifiers::put);
            cir.setReturnValue(modifiers);
        }
    }
}
