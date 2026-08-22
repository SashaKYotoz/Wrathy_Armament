package net.sashakyotoz.wrathy_armament.common.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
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
        simpleMaterialItem(WrathyArmamentItems.LUNAR_VOODOO_DOLL);
    }
    private ItemModelBuilder simpleMaterialItem(DeferredItem<Item> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.withDefaultNamespace("item/generated")).texture("layer0",
                WrathyArmament.MOD.makeID("item/materials/" + item.getId().getPath()));
    }
    private ItemModelBuilder simpleEggItem(DeferredItem<Item> item){
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.withDefaultNamespace("item/template_spawn_egg"));
    }
    public void blockModel(DeferredBlock<Block> block) {
        withExistingParent(getName(block.get()), modLoc("block/" + getName(block.get())));
    }

    public String getName(Block block) {
        return block.builtInRegistryHolder().key().location().getPath();
    }
}