package net.sashakyotoz.wrathy_armament.common.items.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class SwordsData {
    private static final CompoundTag EMPTY = new CompoundTag();

    private static CompoundTag read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? EMPTY : tag;
    }

    public static int getCharge(ItemStack stack) {
        return read(stack).getInt("charge");
    }

    public static void setCharge(ItemStack stack, int charge) {
        stack.getOrCreateTag().putInt("charge", charge);
    }

    public static int getHungryTimer(ItemStack stack) {
        return read(stack).getInt("hungryTimer");
    }

    public static void setHungryTimer(ItemStack stack, int time) {
        stack.getOrCreateTag().putInt("hungryTimer", time);
    }

    public static float getDamageKeep(ItemStack stack) {
        return read(stack).getFloat("damageKeep");
    }

    public static void setDamageKeep(ItemStack stack, float damage) {
        stack.getOrCreateTag().putFloat("damageKeep", damage);
    }

    public static int getRestPower(ItemStack stack) {
        return read(stack).getInt("restPower");
    }

    public static void setRestPower(ItemStack stack, int power) {
        stack.getOrCreateTag().putInt("restPower", power);
    }

    public static float getRestSpeed(ItemStack stack) {
        return read(stack).getFloat("restSpeed");
    }

    public static void setRestSpeed(ItemStack stack, float speed) {
        stack.getOrCreateTag().putFloat("restSpeed", speed);
    }

    public static int getStateIndex(ItemStack stack) {
        return read(stack).getInt("stateIndex");
    }

    public static void setStateIndex(ItemStack stack, int index) {
        stack.getOrCreateTag().putInt("stateIndex", index);
    }

    public static int getID(ItemStack stack) {
        return read(stack).getInt("id");
    }

    public static void setID(ItemStack stack, int id) {
        stack.getOrCreateTag().putInt("id", id);
    }

    public static boolean isInAdrenalinMode(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("InAdrenalinMode");
    }

    public static void setInAdrenalinMode(ItemStack stack, boolean flag) {
        stack.getOrCreateTag().putBoolean("InAdrenalinMode", flag);
    }

    public static boolean isDefenseModeOn(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("mistsplitterDefenceFlag");
    }

    public static void setDefenseMode(ItemStack stack, boolean flag) {
        stack.getOrCreateTag().putBoolean("mistsplitterDefenceFlag", flag);
    }

    public static String getDefenceType(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getString("mistsplitterDefenceType") : "";
    }

    public static void setDefenceType(ItemStack stack, String type) {
        stack.getOrCreateTag().putString("mistsplitterDefenceType", type);
    }
}
