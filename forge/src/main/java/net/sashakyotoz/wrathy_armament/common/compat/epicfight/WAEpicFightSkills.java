package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.sashakyotoz.wrathy_armament.WrathyArmament;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.skill.Skill;

public class WAEpicFightSkills {
    public static Skill MURASAMA_RIPPER_WHIRLWIND;
    public static Skill BLADE_OF_CHAOS_CHAINS_OF_CHAOS;
    public static Skill FROSTMOURNE_LICH_KINGS_HUNGER;
    public static Skill ZENITH_SWORD_VOLLEY;
    public static Skill MIRROR_SWORD_SIGHT_OF_REFLECTION;
    public static Skill MASTER_SWORD_SKYWARD_STRIKE;
    public static Skill JOHANNES_SWORD_TRAITORS_ARSENAL;
    public static Skill PHANTOM_LANCER_PHANTOM_SHOCK;
    public static Skill MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS;
    public static Skill HALF_ZATOICHI_HONORBOUND;
    public static Skill BLACKRAZOR_SOUL_HUNTER;
    public static Skill PURE_NAIL_PALE_ARC;

    public static void register(SkillBuildEvent event) {
        SkillBuildEvent.ModRegistryWorker worker = event.createRegistryWorker(WrathyArmament.MOD_ID);

        WAInnateSkill.Builder murasama = WAInnateSkill.createWAInnateBuilder();
        murasama.setAnimation(() -> WAEpicFightAnimations.MURASAMA_RIPPER_WHIRLWIND)
                .setCrouchAttackAnimation(() -> WAEpicFightAnimations.MURASAMA_BLINK);
        MURASAMA_RIPPER_WHIRLWIND = worker.build("murasama_ripper_whirlwind", WAInnateSkill::new, murasama);

        WAChargeableInnateSkill.ChargeBuilder bladeOfChaos = WAChargeableInnateSkill.createWAChargeableBuilder();
        bladeOfChaos.setChargingAnimation(() -> Animations.STEEL_WHIRLWIND_CHARGING)
                .setMaxChargeTicks(100)
                .setHandler(new WABladeOfChaosCharge());
        BLADE_OF_CHAOS_CHAINS_OF_CHAOS = worker.build("blade_of_chaos_chains_of_chaos", WAChargeableInnateSkill::new, bladeOfChaos);

        WAChargeableInnateSkill.ChargeBuilder frostmourne = WAChargeableInnateSkill.createWAChargeableBuilder();
        frostmourne.setChargingAnimation(() -> Animations.STEEL_WHIRLWIND_CHARGING)
                .setMaxChargeTicks(100)
                .setHandler(new WAFrostmourneCharge());
        FROSTMOURNE_LICH_KINGS_HUNGER = worker.build("frostmourne_lich_kings_hunger", WAChargeableInnateSkill::new, frostmourne);

        WAInnateSkill.Builder zenith = WAInnateSkill.createWAInnateBuilder();
        zenith.setAnimation(() -> WAEpicFightAnimations.ZENITH_SWORD_VOLLEY);
        ZENITH_SWORD_VOLLEY = worker.build("zenith_sword_volley", WAInnateSkill::new, zenith);

        WAChargeableInnateSkill.ChargeBuilder mirrorSword = WAChargeableInnateSkill.createWAChargeableBuilder();
        mirrorSword.setChargingAnimation(() -> Animations.STEEL_WHIRLWIND_CHARGING)
                .setMaxChargeTicks(100)
                .setHandler(new WAMirrorSwordCharge());
        MIRROR_SWORD_SIGHT_OF_REFLECTION = worker.build("mirror_sword_sight_of_reflection", WAChargeableInnateSkill::new, mirrorSword);

        WAChargeableInnateSkill.ChargeBuilder masterSword = WAChargeableInnateSkill.createWAChargeableBuilder();
        masterSword.setChargingAnimation(() -> WAEpicFightAnimations.MASTER_SWORD_SKYWARD_HOLD)
                .setMaxChargeTicks(200)
                .setHandler(new WAMasterSwordCharge());
        MASTER_SWORD_SKYWARD_STRIKE = worker.build("master_sword_skyward_strike", WAChargeableInnateSkill::new, masterSword);

        WAInnateSkill.Builder johannesSword = WAInnateSkill.createWAInnateBuilder();
        johannesSword.setAnimation(() -> WAEpicFightAnimations.JOHANNES_SWORD_LEAP_CLEAVE)
                .setSneakAnimation(() -> WAEpicFightAnimations.JOHANNES_SWORD_DAGGER_BACKSTEP);
        JOHANNES_SWORD_TRAITORS_ARSENAL = worker.build("johannes_sword_traitors_arsenal", WAInnateSkill::new, johannesSword);

        WAChargeableInnateSkill.ChargeBuilder phantomLancer = WAChargeableInnateSkill.createWAChargeableBuilder();
        phantomLancer.setChargingAnimation(() -> WAEpicFightAnimations.PHANTOM_LANCER_CHARGE)
                .setMaxChargeTicks(100)
                .setHandler(new WAPhantomLancerCharge());
        PHANTOM_LANCER_PHANTOM_SHOCK = worker.build("phantom_lancer_phantom_shock", WAChargeableInnateSkill::new, phantomLancer);

        WAInnateSkill.Builder mistsplitter = WAInnateSkill.createWAInnateBuilder();
        mistsplitter.setAnimation(() -> WAEpicFightAnimations.MISTSPLITTER_ELEMENT_SHIFT)
                .setSneakAnimation(() -> WAEpicFightAnimations.MISTSPLITTER_DEFENSE_STANCE)
                .setPlaysWithoutCooldown(true);
        MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS = worker.build("mistsplitter_reforged_light_of_the_elements", WAInnateSkill::new, mistsplitter);

        WAInnateSkill.Builder halfZatoichi = WAInnateSkill.createWAInnateBuilder();
        halfZatoichi.setAnimation(() -> WAEpicFightAnimations.HALF_ZATOICHI_DASH_CUT)
                .setSneakAnimation(() -> WAEpicFightAnimations.HALF_ZATOICHI_HONORBOUND);
        HALF_ZATOICHI_HONORBOUND = worker.build("half_zatoichi_honorbound", WAInnateSkill::new, halfZatoichi);

        WAInnateSkill.Builder blackrazor = WAInnateSkill.createWAInnateBuilder();
        blackrazor.setSneakAnimation(() -> WAEpicFightAnimations.BLACKRAZOR_SOUL_FEAST);
        BLACKRAZOR_SOUL_HUNTER = worker.build("blackrazor_soul_hunter", WAInnateSkill::new, blackrazor);

        WAChargeableInnateSkill.ChargeBuilder pureNail = WAChargeableInnateSkill.createWAChargeableBuilder();
        pureNail.setChargingAnimation(() -> WAEpicFightAnimations.PURE_NAIL_CHARGE)
                .setMaxChargeTicks(1200)
                .setHandler(new WAPureNailCharge());
        PURE_NAIL_PALE_ARC = worker.build("pure_nail_pale_arc", WAChargeableInnateSkill::new, pureNail);
    }
}
