package net.sashakyotoz.wrathy_armament.client.compat;

import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import dev.kosmx.playerAnim.minecraftApi.layers.LeftHandedHelperModifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class PlayerAnimationCompat {
    public static final ResourceLocation LAYER = WrathyArmament.makeId("animation");
    public static final ResourceLocation LAYER_OVER_BETTER_COMBAT = WrathyArmament.makeId("animation_over_better_combat");
    public static final int LAYER_PRIORITY = 40;
    public static final int LAYER_PRIORITY_OVER_BETTER_COMBAT = 2100;
    public static final int STOP_FADE_TICKS = 3;
    public static final int USE_STOP_FADE_TICKS = 4;

    public static final Map<UUID, ModifierLayer<IAnimation>> animationPlayersMap = new HashMap<>();
    private static final Map<UUID, ActiveAnimation> ACTIVE_ANIMATIONS = new HashMap<>();
    private static final Map<String, AnimationSettings> SETTINGS = new HashMap<>();

    static {
        SETTINGS.put("murasama_ripper_whirlwind", new AnimationSettings(2, FirstPersonMode.DISABLED, new FirstPersonConfiguration(false, false, false, false), true));
        SETTINGS.put("nemean_crush", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, true), false));
        SETTINGS.put("crooked_throw_of_blades", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, true), false));
        SETTINGS.put("blade_of_chaos_wrath_throw", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, true), false));
        SETTINGS.put("cyclone_ability", new AnimationSettings(2, FirstPersonMode.DISABLED, new FirstPersonConfiguration(false, false, false, false), false));
        SETTINGS.put("zenith_in_hand_rolling", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("right_arm_mirror_swing", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("mirror_sword_wind_swinging", new AnimationSettings(3, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, true), false, true));
        SETTINGS.put("right_handed_circular_swing", new AnimationSettings(1, FirstPersonMode.DISABLED, new FirstPersonConfiguration(false, false, false, false), true));
        SETTINGS.put("right_handed_wind_swing", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("johannes_sword_knockback", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, false), true));
        SETTINGS.put("johannes_sword_backstep", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, false), true));
        SETTINGS.put("phantom_lancer_swinging", new AnimationSettings(3, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), false, true));
        SETTINGS.put("phantom_lancer_thrust", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, false), true));
        SETTINGS.put("mistsplitter_mode_switch", new AnimationSettings(2, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, false), true));
        SETTINGS.put("mistsplitter_defense", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, false), true));
        SETTINGS.put("frostmourne_somersault", new AnimationSettings(1, FirstPersonMode.DISABLED, new FirstPersonConfiguration(false, false, false, false), true));
        SETTINGS.put("rain_casting", new AnimationSettings(3, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), false, true));
        SETTINGS.put("pure_nail_charge", new AnimationSettings(3, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), false, true));
        SETTINGS.put("pure_nail_pale_arc", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("pure_nail_dash_slash", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("pure_nail_cyclone_slash", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("pure_nail_mend", new AnimationSettings(4, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, true, true, true), false, true));
        SETTINGS.put("pure_nail_falling_strike", new AnimationSettings(1, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(true, false, true, false), true));
        SETTINGS.put("blade_ability_switch", new AnimationSettings(2, FirstPersonMode.THIRD_PERSON_MODEL, new FirstPersonConfiguration(false, false, true, true), false));
    }

    public static void init() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, LAYER_PRIORITY, PlayerAnimationCompat::createLayer);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER_OVER_BETTER_COMBAT, LAYER_PRIORITY_OVER_BETTER_COMBAT, PlayerAnimationCompat::createLayer);
    }

    private static IAnimation createLayer(AbstractClientPlayer player) {
        ModifierLayer<IAnimation> layer = new ModifierLayer<>();
        layer.addModifierLast(new LeftHandedHelperModifier(player));
        return layer;
    }

    @SuppressWarnings("unchecked")
    private static ModifierLayer<IAnimation> getLayer(AbstractClientPlayer player, ResourceLocation id) {
        return (ModifierLayer<IAnimation>) PlayerAnimationAccess.getPlayerAssociatedData(player).get(id);
    }

    public static AnimationSettings getSettings(String path) {
        return SETTINGS.getOrDefault(path, AnimationSettings.LEGACY);
    }

    public static void playAnimation(Player player, String path, boolean showParticleTrail) {
        if (!(player instanceof AbstractClientPlayer clientPlayer))
            return;
        KeyframeAnimation data = PlayerAnimationRegistry.getAnimation(WrathyArmament.makeId(path));
        if (data == null)
            return;
        boolean overBetterCombat = Config.compatAbilityOverBetterCombat.get();
        ModifierLayer<IAnimation> layer = getLayer(clientPlayer, overBetterCombat ? LAYER_OVER_BETTER_COMBAT : LAYER);
        if (layer == null)
            return;
        ModifierLayer<IAnimation> otherLayer = getLayer(clientPlayer, overBetterCombat ? LAYER : LAYER_OVER_BETTER_COMBAT);
        if (otherLayer != null && otherLayer.isActive())
            otherLayer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(STOP_FADE_TICKS, Ease.INOUTSINE), null);

        AnimationSettings settings = getSettings(path);
        KeyframeAnimationPlayer animation = new KeyframeAnimationPlayer(data)
                .setFirstPersonMode(settings.firstPersonMode())
                .setFirstPersonConfiguration(settings.firstPersonConfiguration());
        if (settings.fadeInTicks() > 0)
            layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(settings.fadeInTicks(), Ease.INOUTSINE), animation, true);
        else
            layer.setAnimation(animation);

        ACTIVE_ANIMATIONS.put(player.getUUID(), new ActiveAnimation(path, layer, player.getMainHandItem().getItem()));
        if (showParticleTrail)
            animationPlayersMap.put(player.getUUID(), layer);
        else
            animationPlayersMap.remove(player.getUUID());
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            ACTIVE_ANIMATIONS.clear();
            animationPlayersMap.clear();
            return;
        }
        Iterator<Map.Entry<UUID, ActiveAnimation>> iterator = ACTIVE_ANIMATIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ActiveAnimation> entry = iterator.next();
            ActiveAnimation active = entry.getValue();
            Player player = minecraft.level.getPlayerByUUID(entry.getKey());
            if (player == null || !active.layer().isActive()) {
                iterator.remove();
                animationPlayersMap.remove(entry.getKey());
                continue;
            }
            AnimationSettings settings = getSettings(active.path());
            if (settings.stopOnItemChange() && !player.getMainHandItem().is(active.item())) {
                iterator.remove();
                animationPlayersMap.remove(entry.getKey());
                active.layer().replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(STOP_FADE_TICKS, Ease.INOUTSINE), null);
            } else if (settings.stopWhenNotUsing() && !player.isUsingItem()) {
                iterator.remove();
                animationPlayersMap.remove(entry.getKey());
                active.layer().replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(USE_STOP_FADE_TICKS, Ease.INOUTSINE), null);
            }
        }
    }

    public static boolean isAnimationActive(UUID playerUUID) {
        ModifierLayer<IAnimation> layer = animationPlayersMap.get(playerUUID);
        return layer != null && layer.isActive();
    }

    public record AnimationSettings(int fadeInTicks, FirstPersonMode firstPersonMode,
                                    FirstPersonConfiguration firstPersonConfiguration, boolean stopOnItemChange,
                                    boolean stopWhenNotUsing) {
        public AnimationSettings(int fadeInTicks, FirstPersonMode firstPersonMode,
                                 FirstPersonConfiguration firstPersonConfiguration, boolean stopOnItemChange) {
            this(fadeInTicks, firstPersonMode, firstPersonConfiguration, stopOnItemChange, false);
        }

        public static final AnimationSettings LEGACY = new AnimationSettings(0, FirstPersonMode.THIRD_PERSON_MODEL,
                new FirstPersonConfiguration(true, true, true, true), false);
    }

    public record ActiveAnimation(String path, ModifierLayer<IAnimation> layer, Item item) {
    }
}
