package net.sashakyotoz.wrathy_armament.registers;

import com.mojang.serialization.Codec;
import net.lcc.sollib.api.common.registry.SHolder;
import net.lcc.sollib.api.common.registry.holder.BlockHolder;
import net.lcc.sollib.api.common.registry.holder.EffectHolder;
import net.lcc.sollib.api.common.registry.holder.EntityHolder;
import net.lcc.sollib.api.common.registry.holder.ItemHolder;
import net.lcc.sollib.platform.Services;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.registers.holder.WAHolders;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class WARegistryHelper {
    private WARegistryHelper() {
    }

    public static BlockHolder block(String name, Supplier<? extends Block> supplier) {
        return WrathyArmament.MOD.register(BlockHolder.class, name, supplier::get);
    }

    public static BlockHolder blockWithItem(String name, Supplier<? extends Block> supplier) {
        return block(name, supplier).withItem();
    }

    public static ItemHolder item(String name, Supplier<? extends Item> supplier) {
        return WrathyArmament.MOD.register(ItemHolder.class, name, supplier::get);
    }

    public static <T extends Entity> WAHolders.TypedEntityHolder<T> entity(String name, EntityType.Builder<T> builder) {
        return new WAHolders.TypedEntityHolder<>(WrathyArmament.MOD.register(EntityHolder.class, name, () -> builder.build(Services.PLATFORM.getPlatformName().equals("Fabric") ? null : name)));
    }

    public static <T extends Entity> WAHolders.TypedEntityHolder<T> entity(String name, EntityType.Builder<T> builder, Supplier<AttributeSupplier.Builder> attributes) {
        WAHolders.TypedEntityHolder<T> holder = entity(name, builder);
        holder.holder().withAttributes(attributes);
        return holder;
    }

    public static EffectHolder effect(String name, Supplier<? extends MobEffect> supplier) {
        return WrathyArmament.MOD.register(EffectHolder.class, name, supplier::get);
    }

    public static <T extends BlockEntity> WAHolders.BlockEntityTypeHolder<T> blockEntity(String name, Supplier<BlockEntityType<T>> supplier) {
        return register(WAHolders.BlockEntityTypeHolder.class, name, supplier);
    }

    public static <T extends AbstractContainerMenu> WAHolders.MenuTypeHolder<T> menu(String name, Supplier<MenuType<T>> supplier) {
        return register(WAHolders.MenuTypeHolder.class, name, supplier);
    }

    public static WAHolders.SoundHolder sound(String name) {
        return register(WAHolders.SoundHolder.class, name,
                (Supplier<SoundEvent>) () -> SoundEvent.createVariableRangeEvent(WrathyArmament.makeId(name)));
    }

    public static <T extends ParticleType<?>> WAHolders.ParticleTypeHolder<T> particle(String name, Supplier<T> supplier) {
        return register(WAHolders.ParticleTypeHolder.class, name, supplier);
    }

    public static <T extends RecipeSerializer<?>> WAHolders.RecipeSerializerHolder<T> recipeSerializer(String name, Supplier<T> supplier) {
        return register(WAHolders.RecipeSerializerHolder.class, name, supplier);
    }

    public static <T extends RecipeType<?>> WAHolders.RecipeTypeHolder<T> recipeType(String name, Supplier<T> supplier) {
        return register(WAHolders.RecipeTypeHolder.class, name, supplier);
    }

    public static <T> WAHolders.DataComponentHolder<T> component(String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        return register(WAHolders.DataComponentHolder.class, name,
                (Supplier<DataComponentType<T>>) () -> DataComponentType.<T>builder().persistent(codec).networkSynchronized(streamCodec).build());
    }

    public static WAHolders.CreativeTabHolder creativeTab(String name, Supplier<CreativeModeTab> supplier) {
        return register(WAHolders.CreativeTabHolder.class, name, supplier);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <H extends SHolder<?>> H register(Class<?> holderClass, String name, Supplier<?> supplier) {
        return (H) WrathyArmament.MOD.getRegistrar((Class) holderClass).register(name, (Supplier) supplier);
    }

    public static <T, H extends SHolder<T>> void forEach(Class<H> holderClass, Consumer<H> consumer) {
        if (WrathyArmament.MOD.hasRegistrar(holderClass))
            WrathyArmament.MOD.getRegistrar(holderClass).iterate(consumer);
    }
}
