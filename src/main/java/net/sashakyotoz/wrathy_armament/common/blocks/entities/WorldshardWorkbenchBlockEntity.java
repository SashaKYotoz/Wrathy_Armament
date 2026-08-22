package net.sashakyotoz.wrathy_armament.common.blocks.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes.WorldshardWorkbenchRecipe;
import net.sashakyotoz.wrathy_armament.common.blocks.gui.WorldshardWorkbenchMenu;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.XPTiers;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlockEntities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Optional;

public class WorldshardWorkbenchBlockEntity extends BaseContainerBlockEntity {
    public static final BlockCapability<IItemHandler, Void> WORKBENCH_ITEM_HANDLER =
            BlockCapability.createVoid(
                    WrathyArmament.MOD.makeID("workbench_item_handler"),
                    IItemHandler.class);
    public final ItemStackHandler itemHandler = new ItemStackHandler(10) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    public NonNullList<ItemStack> items;
    protected final ContainerData data;
    public int progress = 0;
    private int maxProgress = 300;


    public WorldshardWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(WrathyArmamentBlockEntities.WORLDSHARD_WORKBENCH.get(), pos, state);
        this.items = NonNullList.withSize(10, ItemStack.EMPTY);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> WorldshardWorkbenchBlockEntity.this.progress;
                    case 1 -> WorldshardWorkbenchBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> WorldshardWorkbenchBlockEntity.this.progress = value;
                    case 1 -> WorldshardWorkbenchBlockEntity.this.maxProgress = value;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wrathy_armament.worldshard_workbench");
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.wrathy_armament.worldshard_workbench");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        if (items.isEmpty())
            for (int i = 0; i < itemHandler.getSlots(); i++) {
                items.set(i, itemHandler.getStackInSlot(i));
            }
        return items;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        itemHandler.setStackInSlot(slot, stack);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        itemHandler.extractItem(slot, amount, false);
        return super.removeItem(slot, amount);
    }

    @Override
    protected void setItems(NonNullList<ItemStack> nonNullList) {
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            itemHandler.setStackInSlot(i, nonNullList.get(i));
        }
        items = nonNullList;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.put("menus", itemHandler.serializeNBT(registries));
        nbt.putInt("workbench.progress", this.progress);
        ContainerHelper.saveAllItems(nbt, this.items, registries);
        super.saveAdditional(nbt, registries);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        itemHandler.deserializeNBT(registries, nbt.getCompound("menus"));
        ContainerHelper.loadAllItems(nbt, this.items, registries);
        for (int i = 0; i < items.size(); i++) {
            itemHandler.setStackInSlot(i, items.get(i));
        }
        progress = nbt.getInt("workbench.progress");
        super.loadAdditional(nbt, registries);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new WorldshardWorkbenchMenu(i, inventory, this, this.data);
    }

    @Override
    protected AbstractContainerMenu createMenu(int i, Inventory inventory) {
        return new WorldshardWorkbenchMenu(i, inventory, this, this.data);
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    //recipes system
    public void tick(Level level, BlockPos pos, BlockState state, WorldshardWorkbenchBlockEntity blockEntity) {
        ItemStack mainStack = blockEntity.itemHandler.getStackInSlot(0);
        if (level.isClientSide()) {
            if (blockEntity.progress < blockEntity.maxProgress) {
                if (mainStack.getItem() instanceof SwordLikeItem item) {
                    if (item.getSparkles(mainStack) < 5) {
                        if (item.getStoredXP(mainStack) > XPTiers.values()[item.getSparkles(mainStack)].getNeededXP()) {
                            int remainingUseTicks = blockEntity.maxProgress - blockEntity.progress;
                            float sin = (float) Math.sin(remainingUseTicks * Math.PI / 10);
                            float cos = (float) Math.cos(remainingUseTicks * Math.PI / 10);
                            if (blockEntity.progress % 15 == 0)
                                level.playLocalSound(pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.5f, 0.75f, true);
                            level.addParticle(ParticleTypes.END_ROD,
                                    pos.getX() + 0.5f + sin, pos.getY() + 1.1f, pos.getZ() + 0.5f + cos, 0, 0, 0);
                        }
                    }
                }
                if (hasRecipe()) {
                    if (blockEntity.progress % 15 == 0)
                        level.playLocalSound(pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5f, 0.75f, true);
                }
            } else
                return;
        }
        boolean isCraftingAction = mainStack.getItem() instanceof SmithingTemplateItem;
        if (hasRecipe() || (!isCraftingAction && mainStack.getItem() instanceof SwordLikeItem)) {
            if (isCraftingAction)
                blockEntity.progress++;
            else {
                if (mainStack.getItem() instanceof SwordLikeItem item && item.getSparkles(mainStack) < 5) {
                    if (item.getStoredXP(mainStack) > XPTiers.values()[item.getSparkles(mainStack)].getNeededXP())
                        blockEntity.progress++;
                }
            }
            setChanged(level, pos, state);
            if (blockEntity.progress >= blockEntity.maxProgress) {
                if (isCraftingAction)
                    craftItem(blockEntity);
                else {
                    ItemStack modifiedStack = mainStack.copy();
                    if (mainStack.getItem() instanceof SwordLikeItem item) {
                        item.setStoredXP(modifiedStack, item.getStoredXP(modifiedStack) - XPTiers.values()[item.getSparkles(modifiedStack)].getNeededXP());
                        item.setSparkles(modifiedStack, item.getSparkles(modifiedStack) + 1);
                    }
                    blockEntity.itemHandler.extractItem(0, 1, false);
                    blockEntity.itemHandler.insertItem(9, modifiedStack, false);
                    blockEntity.resetProgress();
                }
            }
        } else {
            blockEntity.resetProgress();
            setChanged(level, pos, state);
        }
    }

    private void resetProgress() {
        this.progress = 0;
    }

    public ItemStack stackToRender() {
        return this.itemHandler.getStackInSlot(9);
    }

    public int getModelVariantForRecipe() {
        if (getCurrentRecipe().isEmpty())
            return -1;
        else {
            Optional<RecipeHolder<WorldshardWorkbenchRecipe>> matchedRecipe = getCurrentRecipe();
            ItemStack stackToIdentifyModel = matchedRecipe.get().value().getResultItem(null);
            if (stackToIdentifyModel.is(Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE))
                return 0;
            else if (stackToIdentifyModel.is(Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE))
                return 1;
            else if (stackToIdentifyModel.is(Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE))
                return 2;
            else if (stackToIdentifyModel.is(Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE))
                return 3;
        }
        return -1;
    }

    private void craftItem(WorldshardWorkbenchBlockEntity pEntity) {
        Optional<RecipeHolder<WorldshardWorkbenchRecipe>> matchedRecipe = getCurrentRecipe();
        if (matchedRecipe.isPresent()) {
            ItemStack result = matchedRecipe.get().value().getResultItem(pEntity.getLevel().registryAccess());
            for (int i = 0; i < 9; i++)
                pEntity.removeItem(i, 1);
            pEntity.setItem(9,result);
            pEntity.resetProgress();
        }
    }

    public boolean hasRecipe() {
        Optional<RecipeHolder<WorldshardWorkbenchRecipe>> recipe = getCurrentRecipe();

        if (recipe.isEmpty()) {
            return false;
        }
        ItemStack result = recipe.get().value().getResultItem(getLevel().registryAccess());

        return canInsertAmountIntoOutputSlot(result.getCount()) && canInsertItemIntoOutputSlot(result.getItem());
    }

    private Optional<RecipeHolder<WorldshardWorkbenchRecipe>> getCurrentRecipe() {
        ArrayList<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            stacks.add(i, this.itemHandler.getStackInSlot(i));
        }
        CraftingInput inventory = CraftingInput.of(3, 3, stacks);
        return this.getLevel().getRecipeManager().getRecipeFor(WorldshardWorkbenchRecipe.Type.INSTANCE, inventory, this.getLevel());
    }

    private boolean canInsertItemIntoOutputSlot(Item item) {
        return this.itemHandler.getStackInSlot(9).isEmpty() || this.itemHandler.getStackInSlot(9).is(item);
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        return this.itemHandler.getStackInSlot(9).getCount() + count <= this.itemHandler.getStackInSlot(9).getMaxStackSize();
    }

    @Override
    public int getContainerSize() {
        return 10;
    }
}