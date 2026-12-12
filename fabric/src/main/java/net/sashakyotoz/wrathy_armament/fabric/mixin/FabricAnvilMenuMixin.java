package net.sashakyotoz.wrathy_armament.fabric.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class FabricAnvilMenuMixin extends ItemCombinerMenu {
    public FabricAnvilMenuMixin(@Nullable MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(type, containerId, inventory, access);
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void wrathy_armament$checkBookEnchantable(CallbackInfo ci) {
        ItemStack target = this.inputSlots.getItem(0);
        ItemStack book = this.inputSlots.getItem(1);
        if (book.is(Items.ENCHANTED_BOOK) && !EnchantedBookItem.getEnchantments(book).isEmpty()
                && target.getItem() instanceof SwordLikeItem sword && !sword.isBookEnchantable(target, book))
            this.resultSlots.setItem(0, ItemStack.EMPTY);
    }
}
