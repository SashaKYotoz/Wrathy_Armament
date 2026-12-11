package net.sashakyotoz.wrathy_armament.common.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.lcc.sollib.api.common.registry.holder.BlockHolder;
import net.lcc.sollib.api.common.registry.holder.ItemHolder;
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
    private ItemModelBuilder simpleMaterialItem(ItemHolder item) {
        return withExistingParent(item.getID().getPath(),
                new ResourceLocation("item/generated")).texture("layer0",
                new ResourceLocation(WrathyArmament.MOD_ID,"item/materials/" + item.getID().getPath()));
    }
    private ItemModelBuilder simpleEggItem(ItemHolder item){
        return withExistingParent(item.getID().getPath(),
                new ResourceLocation("item/template_spawn_egg"));
    }
    public void blockModel(BlockHolder block) {
        withExistingParent(getName(block.get()), modLoc("block/" + getName(block.get())));
    }

    public String getName(Block block) {
        return block.builtInRegistryHolder().key().location().getPath();
    }
}