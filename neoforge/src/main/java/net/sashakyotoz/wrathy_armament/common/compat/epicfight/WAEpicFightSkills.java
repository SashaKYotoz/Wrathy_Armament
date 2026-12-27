package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.registry.EpicFightRegistries;
import yesman.epicfight.skill.Skill;

public class WAEpicFightSkills {
    public static final DeferredRegister<Skill> SKILLS = DeferredRegister.create(EpicFightRegistries.Keys.SKILL, WrathyArmament.MOD_ID);
    public static DeferredHolder<Skill, Skill> MURASAMA_RIPPER_WHIRLWIND;
    public static DeferredHolder<Skill, Skill> BLADE_OF_CHAOS_CHAINS_OF_CHAOS;
    public static DeferredHolder<Skill, Skill> FROSTMOURNE_LICH_KINGS_HUNGER;
    public static DeferredHolder<Skill, Skill> ZENITH_SWORD_VOLLEY;
    public static DeferredHolder<Skill, Skill> MIRROR_SWORD_SIGHT_OF_REFLECTION;
    public static DeferredHolder<Skill, Skill> MASTER_SWORD_SKYWARD_STRIKE;
    public static DeferredHolder<Skill, Skill> JOHANNES_SWORD_TRAITORS_ARSENAL;
    public static DeferredHolder<Skill, Skill> PHANTOM_LANCER_PHANTOM_SHOCK;
    public static DeferredHolder<Skill, Skill> MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS;
    public static DeferredHolder<Skill, Skill> HALF_ZATOICHI_HONORBOUND;
    public static DeferredHolder<Skill, Skill> BLACKRAZOR_SOUL_HUNTER;
    public static DeferredHolder<Skill, Skill> PURE_NAIL_PALE_ARC;

    static {
        WAInnateSkill.Builder murasama = WAInnateSkill.createWAInnateBuilder();
        murasama.setAnimation(() -> WAEpicFightAnimations.MURASAMA_RIPPER_WHIRLWIND)
                .setCrouchAttackAnimation(() -> WAEpicFightAnimations.MURASAMA_BLINK);
        MURASAMA_RIPPER_WHIRLWIND = SKILLS.register("murasama_ripper_whirlwind", murasama::build);

        WAChargeableInnateSkill.ChargeBuilder bladeOfChaos = WAChargeableInnateSkill.createWAChargeableBuilder();
        bladeOfChaos.setChargingAnimation(() -> Animations.STEEL_WHIRLWIND_CHARGING)
                .setMaxChargeTicks(100)
                .setHandler(new WABladeOfChaosCharge());
        BLADE_OF_CHAOS_CHAINS_OF_CHAOS = SKILLS.register("blade_of_chaos_chains_of_chaos", bladeOfChaos::build);

        WAChargeableInnateSkill.ChargeBuilder frostmourne = WAChargeableInnateSkill.createWAChargeableBuilder();
        frostmourne.setChargingAnimation(() -> Animations.STEEL_WHIRLWIND_CHARGING)
                .setMaxChargeTicks(100)
                .setHandler(new WAFrostmourneCharge());
        FROSTMOURNE_LICH_KINGS_HUNGER = SKILLS.register("frostmourne_lich_kings_hunger", frostmourne::build);

        WAInnateSkill.Builder zenith = WAInnateSkill.createWAInnateBuilder();
        zenith.setAnimation(() -> WAEpicFightAnimations.ZENITH_SWORD_VOLLEY);
        ZENITH_SWORD_VOLLEY = SKILLS.register("zenith_sword_volley", zenith::build);

        WAChargeableInnateSkill.ChargeBuilder mirrorSword = WAChargeableInnateSkill.createWAChargeableBuilder();
        mirrorSword.setChargingAnimation(() -> Animations.STEEL_WHIRLWIND_CHARGING)
                .setMaxChargeTicks(100)
                .setHandler(new WAMirrorSwordCharge());
        MIRROR_SWORD_SIGHT_OF_REFLECTION = SKILLS.register("mirror_sword_sight_of_reflection", mirrorSword::build);

        WAChargeableInnateSkill.ChargeBuilder masterSword = WAChargeableInnateSkill.createWAChargeableBuilder();
        masterSword.setChargingAnimation(() -> WAEpicFightAnimations.MASTER_SWORD_SKYWARD_HOLD)
                .setMaxChargeTicks(200)
                .setHandler(new WAMasterSwordCharge());
        MASTER_SWORD_SKYWARD_STRIKE = SKILLS.register("master_sword_skyward_strike", masterSword::build);

        WAInnateSkill.Builder johannesSword = WAInnateSkill.createWAInnateBuilder();
        johannesSword.setAnimation(() -> WAEpicFightAnimations.JOHANNES_SWORD_LEAP_CLEAVE)
                .setSneakAnimation(() -> WAEpicFightAnimations.JOHANNES_SWORD_DAGGER_BACKSTEP);
        JOHANNES_SWORD_TRAITORS_ARSENAL = SKILLS.register("johannes_sword_traitors_arsenal", johannesSword::build);

        WAChargeableInnateSkill.ChargeBuilder phantomLancer = WAChargeableInnateSkill.createWAChargeableBuilder();
        phantomLancer.setChargingAnimation(() -> WAEpicFightAnimations.PHANTOM_LANCER_CHARGE)
                .setMaxChargeTicks(100)
                .setHandler(new WAPhantomLancerCharge());
        PHANTOM_LANCER_PHANTOM_SHOCK = SKILLS.register("phantom_lancer_phantom_shock", phantomLancer::build);

        WAInnateSkill.Builder mistsplitter = WAInnateSkill.createWAInnateBuilder();
        mistsplitter.setAnimation(() -> WAEpicFightAnimations.MISTSPLITTER_ELEMENT_SHIFT)
                .setSneakAnimation(() -> WAEpicFightAnimations.MISTSPLITTER_DEFENSE_STANCE)
                .setPlaysWithoutCooldown(true);
        MISTSPLITTER_REFORGED_LIGHT_OF_THE_ELEMENTS = SKILLS.register("mistsplitter_reforged_light_of_the_elements", mistsplitter::build);

        WAInnateSkill.Builder halfZatoichi = WAInnateSkill.createWAInnateBuilder();
        halfZatoichi.setAnimation(() -> WAEpicFightAnimations.HALF_ZATOICHI_DASH_CUT)
                .setSneakAnimation(() -> WAEpicFightAnimations.HALF_ZATOICHI_HONORBOUND);
        HALF_ZATOICHI_HONORBOUND = SKILLS.register("half_zatoichi_honorbound", halfZatoichi::build);

        WAInnateSkill.Builder blackrazor = WAInnateSkill.createWAInnateBuilder();
        blackrazor.setSneakAnimation(() -> WAEpicFightAnimations.BLACKRAZOR_SOUL_FEAST);
        BLACKRAZOR_SOUL_HUNTER = SKILLS.register("blackrazor_soul_hunter", blackrazor::build);

        WAChargeableInnateSkill.ChargeBuilder pureNail = WAChargeableInnateSkill.createWAChargeableBuilder();
        pureNail.setChargingAnimation(() -> WAEpicFightAnimations.PURE_NAIL_CHARGE)
                .setMaxChargeTicks(1200)
                .setHandler(new WAPureNailCharge());
        PURE_NAIL_PALE_ARC = SKILLS.register("pure_nail_pale_arc", pureNail::build);
    }
}
