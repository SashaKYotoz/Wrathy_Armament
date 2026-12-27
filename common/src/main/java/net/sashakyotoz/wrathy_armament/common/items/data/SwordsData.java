package net.sashakyotoz.wrathy_armament.common.items.data;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.items.swords.MistsplitterReforged;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentComponents;
import org.jetbrains.annotations.Nullable;

public class SwordsData {
    public static int getSparkles(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.SPARKLES.get(), 0);
    }

    public static void setSparkles(ItemStack stack, int sparkles) {
        stack.set(WrathyArmamentComponents.SPARKLES.get(), sparkles);
    }

    public static int getExperience(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.COMBAT_EXPERIENCE.get(), 0);
    }

    public static void setExperience(ItemStack stack, int experience) {
        stack.set(WrathyArmamentComponents.COMBAT_EXPERIENCE.get(), experience);
    }

    public static int getCharge(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.CHARGE.get(), 0);
    }

    public static void setCharge(ItemStack stack, int charge) {
        stack.set(WrathyArmamentComponents.CHARGE.get(), charge);
    }

    public static int getHungryTimer(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.HUNGRY_TIMER.get(), 0);
    }

    public static void setHungryTimer(ItemStack stack, int time) {
        stack.set(WrathyArmamentComponents.HUNGRY_TIMER.get(), time);
    }

    public static float getDamageKeep(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.KEPT_DAMAGE.get(), 0f);
    }

    public static void setDamageKeep(ItemStack stack, float damage) {
        stack.set(WrathyArmamentComponents.KEPT_DAMAGE.get(), damage);
    }

    public static int getRestPower(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.REST_POWER.get(), 0);
    }

    public static void setRestPower(ItemStack stack, int power) {
        stack.set(WrathyArmamentComponents.REST_POWER.get(), power);
    }

    public static float getRestSpeed(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.REST_SPEED.get(), 0f);
    }

    public static void setRestSpeed(ItemStack stack, float speed) {
        stack.set(WrathyArmamentComponents.REST_SPEED.get(), speed);
    }

    public static int getStateIndex(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.STATE_INDEX.get(), 0);
    }

    public static void setStateIndex(ItemStack stack, int index) {
        stack.set(WrathyArmamentComponents.STATE_INDEX.get(), index);
    }

    public static int getID(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.BLADE_ID.get(), 0);
    }

    public static void setID(ItemStack stack, int id) {
        stack.set(WrathyArmamentComponents.BLADE_ID.get(), id);
    }

    public static boolean isInAdrenalinMode(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.ADRENALIN_MODE.get(), false);
    }

    public static void setInAdrenalinMode(ItemStack stack, boolean flag) {
        stack.set(WrathyArmamentComponents.ADRENALIN_MODE.get(), flag);
    }

    public static boolean isDefenseModeOn(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.DEFENSE_MODE.get(), false);
    }

    public static void setDefenseMode(ItemStack stack, boolean flag) {
        stack.set(WrathyArmamentComponents.DEFENSE_MODE.get(), flag);
    }

    public static int getLights(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.LIGHTS.get(), 0);
    }

    public static void setLights(ItemStack stack, int lights) {
        stack.set(WrathyArmamentComponents.LIGHTS.get(), lights);
    }

    public static long getThrownModelUntil(ItemStack stack) {
        return stack.getOrDefault(WrathyArmamentComponents.THROWN_MODEL_UNTIL.get(), 0L);
    }

    public static void setThrownModelUntil(ItemStack stack, long time) {
        stack.set(WrathyArmamentComponents.THROWN_MODEL_UNTIL.get(), time);
    }

    public static String getDefenceType(ItemStack stack) {
        return MistsplitterReforged.elementName(stack.get(WrathyArmamentComponents.STATE_INDEX.get()));
    }

    public static @Nullable Vec3 getRecallPosition(ItemStack stack) {
        return stack.get(WrathyArmamentComponents.RECALL_POSITION.get());
    }

    public static void setRecallPosition(ItemStack stack, Vec3 position) {
        stack.set(WrathyArmamentComponents.RECALL_POSITION.get(), position);
    }

    public static int getModelData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.DEFAULT).value();
    }

    public static void setModelData(ItemStack stack, int value) {
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(value));
    }
}
