package net.sashakyotoz.wrathy_armament.common.blocks.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.recipes.WorldshardWorkbenchRecipe;
import net.sashakyotoz.wrathy_armament.common.blocks.gui.WorldshardWorkbenchMenu;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.common.items.data.XPTiers;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentBlockEntities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WorldshardWorkbenchBlockEntity extends BlockEntity implements MenuProvider, Container {
    public final WorldshardWorkbenchInventory itemHandler = new WorldshardWorkbenchInventory(10, this::setChanged);
    protected final ContainerData data;
    public int progress = 0;
    private int maxProgress = 300;


    public WorldshardWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(WrathyArmamentBlockEntities.WORLDSHARD_WORKBENCH.get(), pos, state);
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
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.put("menus", itemHandler.serializeNBT(registries));
        nbt.putInt("workbench.progress", this.progress);
        super.saveAdditional(nbt, registries);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        itemHandler.deserializeNBT(registries, nbt.getCompound("menus"));
        progress = nbt.getInt("workbench.progress");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.getLevel() instanceof ServerLevel serverLevel)
            serverLevel.getChunkSource().blockChanged(this.getBlockPos());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new WorldshardWorkbenchMenu(i, inventory, this, this.data);
    }

    @Override
    public int getContainerSize() {
        return this.itemHandler.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.itemHandler.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.itemHandler.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.itemHandler.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.itemHandler.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.itemHandler.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.itemHandler.clearContent();
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.getLevel(), this.worldPosition, inventory);
    }

    public void tick(Level level, BlockPos pos, BlockState state, WorldshardWorkbenchBlockEntity blockEntity) {
        int previousProgress = blockEntity.progress;
        ItemStack mainStack = blockEntity.itemHandler.getStackInSlot(0);
        Optional<RecipeHolder<WorldshardWorkbenchRecipe>> recipe = getCurrentRecipe();
        boolean canCraft = canCraft(recipe);
        if (level.isClientSide()) {
            if (mainStack.getItem() instanceof SwordLikeItem) {
                if (hasRoomForUpgrade() && SwordsData.getSparkles(mainStack) < 5) {
                    if (SwordsData.getExperience(mainStack) > XPTiers.values()[SwordsData.getSparkles(mainStack)].getNeededXP()) {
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
            if (canCraft) {
                if (blockEntity.progress % 15 == 0)
                    level.playLocalSound(pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5f, 0.75f, true);
            }
        }
        boolean isCraftingAction = mainStack.getItem() instanceof SmithingTemplateItem;
        float[] colors = new float[3];
        switch (getModelVariant(recipe)) {
            case 0 -> {
                colors[0] = 0.1f;
                colors[1] = 1f;
                colors[2] = 0f;
            }
            case 1 -> {
                colors[0] = 0.1f;
                colors[1] = 0.1f;
                colors[2] = 0.1f;
            }
            case 2 -> {
                colors[0] = 1f;
                colors[1] = 0f;
                colors[2] = 0.75f;
            }
            case 3 -> {
                colors[0] = 0.25f;
                colors[1] = 0.1f;
                colors[2] = 0.1f;
            }
        }
        if (canCraft || (!isCraftingAction && mainStack.getItem() instanceof SwordLikeItem)) {
            if (isCraftingAction) {
                if (RandomSource.create().nextBoolean())
                    blockEntity.progress++;
            } else {
                if (hasRoomForUpgrade() && SwordsData.getSparkles(mainStack) < 5) {
                    if (SwordsData.getExperience(mainStack) > XPTiers.values()[SwordsData.getSparkles(mainStack)].getNeededXP())
                        blockEntity.progress++;
                }
            }
            if (blockEntity.progress % 2 == 0 && level instanceof ServerLevel serverLevel)
                serverLevel.sendParticles(new ColorableParticleOption("sparkle", colors[0], colors[1], colors[2]), pos.getX() + 0.5f, pos.getY() + 1, pos.getZ() + 0.5f, 2, 0, 0, 0, 0.5f);
            if (blockEntity.progress >= blockEntity.maxProgress && !level.isClientSide()) {
                if (isCraftingAction)
                    craftItem(blockEntity);
                else if (hasRoomForUpgrade()) {
                    ItemStack modifiedStack = mainStack.copy();
                    SwordsData.setExperience(modifiedStack, SwordsData.getExperience(modifiedStack) - XPTiers.values()[SwordsData.getSparkles(modifiedStack)].getNeededXP());
                    SwordsData.setSparkles(modifiedStack, SwordsData.getSparkles(modifiedStack) + 1);
                    blockEntity.itemHandler.extractItem(0, 1, false);
                    blockEntity.itemHandler.insertItem(9, modifiedStack, false);
                    blockEntity.resetProgress();
                }
            }
        } else
            blockEntity.resetProgress();
        if (blockEntity.progress != previousProgress)
            setChanged(level, pos, state);
    }

    private boolean hasRoomForUpgrade() {
        return this.itemHandler.getStackInSlot(9).isEmpty();
    }

    private void resetProgress() {
        this.progress = 0;
    }

    public ItemStack stackToRender() {
        return this.itemHandler.getStackInSlot(9);
    }

    public ItemStack upgradePreview() {
        ItemStack stack = this.itemHandler.getStackInSlot(0);
        if (this.progress <= 0 || !(stack.getItem() instanceof SwordLikeItem))
            return ItemStack.EMPTY;
        ItemStack result = stack.copy();
        SwordsData.setSparkles(result, Math.min(5, SwordsData.getSparkles(result) + 1));
        return result;
    }

    public int getModelVariantForRecipe() {
        return getModelVariant(getCurrentRecipe());
    }

    private int getModelVariant(Optional<RecipeHolder<WorldshardWorkbenchRecipe>> matchedRecipe) {
        if (matchedRecipe.isEmpty())
            return -1;
        else {
            ItemStack stackToIdentifyModel = this.itemHandler.getStackInSlot(0);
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
            for (int i = 0; i < 9; i++) {
                pEntity.itemHandler.extractItem(i, 1, false);
            }
            this.itemHandler.setStackInSlot(9, new ItemStack(result.getItem(),
                    this.itemHandler.getStackInSlot(9).getCount() + result.getCount()));
            pEntity.resetProgress();
        }
    }

    public boolean hasRecipe() {
        return canCraft(getCurrentRecipe());
    }

    private boolean canCraft(Optional<RecipeHolder<WorldshardWorkbenchRecipe>> recipe) {
        if (recipe.isEmpty()) {
            return false;
        }
        ItemStack result = recipe.get().value().getResultItem(getLevel().registryAccess());

        return canInsertAmountIntoOutputSlot(result.getCount()) && canInsertItemIntoOutputSlot(result.getItem());
    }

    private Optional<RecipeHolder<WorldshardWorkbenchRecipe>> getCurrentRecipe() {
        List<ItemStack> grid = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            grid.add(this.itemHandler.getStackInSlot(i));
        }
        return this.getLevel().getRecipeManager().getRecipeFor(WorldshardWorkbenchRecipe.Type.INSTANCE, CraftingInput.of(3, 3, grid), this.getLevel());
    }

    private boolean canInsertItemIntoOutputSlot(Item item) {
        return this.itemHandler.getStackInSlot(9).isEmpty() || this.itemHandler.getStackInSlot(9).is(item);
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        return this.itemHandler.getStackInSlot(9).getCount() + count <= this.itemHandler.getStackInSlot(9).getMaxStackSize();
    }
}