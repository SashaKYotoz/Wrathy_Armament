package net.sashakyotoz.wrathy_armament.registers.holder;

import net.lcc.sollib.api.common.registry.SHolder;
import net.lcc.sollib.api.common.registry.SolModContainer;
import net.lcc.sollib.api.common.registry.holder.EntityHolder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public final class WAHolders {
    private WAHolders() {
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> cast(Registry<?> registry) {
        return (Registry<T>) registry;
    }

    public static class BlockEntityTypeHolder<T extends BlockEntity> extends SHolder<BlockEntityType<T>> {
        public BlockEntityTypeHolder(SolModContainer mod, String name, Supplier<BlockEntityType<T>> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<BlockEntityType<T>> getRegistry() {
            return cast(BuiltInRegistries.BLOCK_ENTITY_TYPE);
        }
    }

    public static class MenuTypeHolder<T extends AbstractContainerMenu> extends SHolder<MenuType<T>> {
        public MenuTypeHolder(SolModContainer mod, String name, Supplier<MenuType<T>> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<MenuType<T>> getRegistry() {
            return cast(BuiltInRegistries.MENU);
        }
    }

    public static class SoundHolder extends SHolder<SoundEvent> {
        public SoundHolder(SolModContainer mod, String name, Supplier<SoundEvent> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<SoundEvent> getRegistry() {
            return BuiltInRegistries.SOUND_EVENT;
        }
    }

    public static class ParticleTypeHolder<T extends ParticleType<?>> extends SHolder<T> {
        public ParticleTypeHolder(SolModContainer mod, String name, Supplier<T> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<T> getRegistry() {
            return cast(BuiltInRegistries.PARTICLE_TYPE);
        }
    }

    public static class RecipeSerializerHolder<T extends RecipeSerializer<?>> extends SHolder<T> {
        public RecipeSerializerHolder(SolModContainer mod, String name, Supplier<T> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<T> getRegistry() {
            return cast(BuiltInRegistries.RECIPE_SERIALIZER);
        }
    }

    public static class RecipeTypeHolder<T extends RecipeType<?>> extends SHolder<T> {
        public RecipeTypeHolder(SolModContainer mod, String name, Supplier<T> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<T> getRegistry() {
            return cast(BuiltInRegistries.RECIPE_TYPE);
        }
    }

    public static class DataComponentHolder<T> extends SHolder<DataComponentType<T>> {
        public DataComponentHolder(SolModContainer mod, String name, Supplier<DataComponentType<T>> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<DataComponentType<T>> getRegistry() {
            return cast(BuiltInRegistries.DATA_COMPONENT_TYPE);
        }
    }

    public static class CreativeTabHolder extends SHolder<CreativeModeTab> {
        public CreativeTabHolder(SolModContainer mod, String name, Supplier<CreativeModeTab> supplier) {
            super(mod, name, supplier);
        }

        @Override
        public Registry<CreativeModeTab> getRegistry() {
            return BuiltInRegistries.CREATIVE_MODE_TAB;
        }
    }

    public static final class TypedEntityHolder<T extends Entity> implements Supplier<EntityType<T>> {
        private final EntityHolder holder;

        public TypedEntityHolder(EntityHolder holder) {
            this.holder = holder;
        }

        @Override
        @SuppressWarnings("unchecked")
        public EntityType<T> get() {
            return (EntityType<T>) this.holder.get();
        }

        public EntityHolder holder() {
            return this.holder;
        }

        public ResourceLocation getID() {
            return this.holder.getID();
        }
    }
}
