package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import yesman.epicfight.data.conditions.Condition;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.List;

public class WAOffhandItemCondition extends Condition.EntityPatchCondition {
    private Item item = Items.AIR;

    @Override
    public WAOffhandItemCondition read(CompoundTag tag) {
        String id = this.assertTag("item", "string", tag, StringTag.class, CompoundTag::getString);
        ResourceLocation key = ResourceLocation.tryParse(id);
        Item found = key == null ? Items.AIR : BuiltInRegistries.ITEM.get(key);
        if (found == Items.AIR)
            throw new IllegalArgumentException("WAOffhandItemCondition: unknown item " + id);
        this.item = found;
        return this;
    }

    @Override
    public CompoundTag serializePredicate() {
        CompoundTag tag = new CompoundTag();
        tag.putString("item", BuiltInRegistries.ITEM.getKey(this.item).toString());
        return tag;
    }

    @Override
    public boolean predicate(LivingEntityPatch<?> target) {
        return target.getOriginal().getOffhandItem().is(this.item);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public List<Condition.ParameterEditor> getAcceptingParameters(Screen screen) {
        return List.of();
    }
}
