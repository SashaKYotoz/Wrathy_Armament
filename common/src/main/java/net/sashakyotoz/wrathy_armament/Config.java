package net.sashakyotoz.wrathy_armament;

import net.lcc.sollib.api.common.config.ConfigEntry;
import net.lcc.sollib.api.common.config.builder.IJsonBuilder;

public class Config {
    public static void build(IJsonBuilder builder) {
        builder.addObject("weapons", weapons -> weapons
                .comment("Determines whether to show extra char in gui that shows soul count, ability chosen, etc...")
                .add("extra_chars", false)
                .bind(extraChars)
                .comment("Determines whether to show mod's weapon on player back")
                .add("weapon_on_player_back", false)
                .bind(weaponOnPlayerBack)
                .comment("Determines whether to show mod's weapon on player back if armor is equipped")
                .add("weapon_on_player_back_armored", false)
                .bind(weaponOnPlayerBackArmored)
                .comment("Determines whether to show all mod's weapons on player back from inventory")
                .add("all_weapons_on_player_back", false)
                .bind(allWeaponsOnPlayerBack)
                .comment("Determines whether Sharpness can be applied to mod's weapons")
                .add("can_sharpness_be_applied", true)
                .bind(canSharpnessBeApplied)
                .comment("Determines the maximum multiplication factor of phantom lancer ability")
                .add("max_phantom_lancer_damage_mul", 1.0)
                .bind(maxPhantomLancerDamageMul)
        ).addObject("spawners", spawners -> spawners
                .comment("Determines the time without sleeping to trigger spawn of SashaKYotoz")
                .add("insomnia_time", 96000)
                .bind(insomniaToSpawnSashaKYotoz)
                .comment("Determines the time needed for player to be at home to trigger spawn of Guide")
                .add("guide_spawn_time", 32000)
                .bind(timeToSpawnGuide)
        ).addObject("fx", fx -> fx
                .comment("Client side. Determines whether boss attacks show telegraphs of their real area and timing")
                .add("boss_telegraphs", true)
                .bind(fxBossTelegraphs)
                .comment("Client side. Determines whether bosses show decorative effects such as summoning circles and death rays")
                .add("boss_decoration", true)
                .bind(fxBossDecoration)
                .comment("Client side. Determines whether your weapon abilities draw swing trails and ability effects")
                .add("weapon_trails", true)
                .bind(fxWeaponTrails)
                .comment("Client side. Determines whether other players' weapon abilities draw swing trails")
                .add("other_player_trails", true)
                .bind(fxOtherPlayerTrails)
        ).addObject("compat", compat -> compat
                .comment("Client side. Determines whether your weapon abilities play their Player Animator animations")
                .add("player_animator_abilities", true)
                .bind(compatPlayerAnimatorAbilities)
                .comment("Client side. Determines whether other players' weapon abilities play their Player Animator animations")
                .add("player_animator_other_players", true)
                .bind(compatPlayerAnimatorOtherPlayers)
                .comment("Client side. Determines whether weapon ability animations play over Better Combat swings")
                .add("ability_over_better_combat", true)
                .bind(compatAbilityOverBetterCombat)
        );
    }

    public static ConfigEntry<Boolean> extraChars = new ConfigEntry<>(false);
    public static ConfigEntry<Boolean> weaponOnPlayerBack = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> weaponOnPlayerBackArmored = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> allWeaponsOnPlayerBack = new ConfigEntry<>(false);

    public static ConfigEntry<Boolean> canSharpnessBeApplied = new ConfigEntry<>(true);
    public static ConfigEntry<Double> maxPhantomLancerDamageMul = new ConfigEntry<>(1.0);

    public static ConfigEntry<Integer> insomniaToSpawnSashaKYotoz = new ConfigEntry<>(96000);
    public static ConfigEntry<Integer> timeToSpawnGuide = new ConfigEntry<>(32000);

    public static ConfigEntry<Boolean> fxBossTelegraphs = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> fxBossDecoration = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> fxWeaponTrails = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> fxOtherPlayerTrails = new ConfigEntry<>(true);

    public static ConfigEntry<Boolean> compatPlayerAnimatorAbilities = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> compatPlayerAnimatorOtherPlayers = new ConfigEntry<>(true);
    public static ConfigEntry<Boolean> compatAbilityOverBetterCombat = new ConfigEntry<>(true);
}