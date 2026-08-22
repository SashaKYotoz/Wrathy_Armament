package net.sashakyotoz.wrathy_armament.client.compat;

import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerAnimationCompat {

    public static final Map<UUID, ModifierLayer<IAnimation>> animationPlayersMap = new HashMap<>();

    public static void init() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                WrathyArmament.MOD.makeID("animation"),
                40,
                PlayerAnimationCompat::registerPlayerAnimation
        );
    }

    private static IAnimation registerPlayerAnimation(AbstractClientPlayer player) {
        return new ModifierLayer<>();
    }

    @SuppressWarnings("unchecked")
    public static void playAnimation(Player player, String path, boolean showParticleTrail) {
        if (player instanceof AbstractClientPlayer clientPlayer) {
            var animation = (ModifierLayer<IAnimation>) PlayerAnimationAccess.getPlayerAssociatedData(clientPlayer).get(WrathyArmament.MOD.makeID("animation"));
            if (animation != null) {
                if (showParticleTrail) {
                    animationPlayersMap.put(player.getUUID(), animation);
                }
                animation.setAnimation(new KeyframeAnimationPlayer((KeyframeAnimation) PlayerAnimationRegistry.getAnimation(WrathyArmament.MOD.makeID(path)))
                        .setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL)
                        .setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, true)));
            }
        }
    }

    public static boolean isAnimationActive(UUID playerUUID) {
        ModifierLayer<IAnimation> layer = animationPlayersMap.get(playerUUID);
        return layer != null && layer.isActive();
    }
}