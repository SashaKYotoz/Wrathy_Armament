package net.sashakyotoz.wrathy_armament.common.datagen;

import net.lcc.sollib.api.common.registry.holder.ItemHolder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class WAItemModelProvider extends ItemModelProvider {
    public WAItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, WrathyArmament.MOD_ID, existingFileHelper);
    }
    @Override
    protected void registerModels() {
        simpleMaterialItem(WrathyArmamentItems.MYTHRIL_INGOT);
        simpleMaterialItem(WrathyArmamentItems.SHARD_OF_CLEAR_MYTHRIL);
        simpleMaterialItem(WrathyArmamentItems.SHARD_OF_MECHANVIL);
        simpleMaterialItem(WrathyArmamentItems.SHARD_OF_ORICHALCUM);
        simpleMaterialItem(WrathyArmamentItems.SHARD_OF_NETHERNESS);
        simpleMaterialItem(WrathyArmamentItems.MERIDIA_BEACON);
        simpleMaterialItem(WrathyArmamentItems.LUNAR_VOODOO_DOLL);
    }
    private ItemModelBuilder simpleMaterialItem(ItemHolder item) {
        return withExistingParent(item.getID().getPath(),
                ResourceLocation.withDefaultNamespace("item/generated")).texture("layer0",
                WrathyArmament.makeId("item/materials/" + item.getID().getPath()));
    }
}
