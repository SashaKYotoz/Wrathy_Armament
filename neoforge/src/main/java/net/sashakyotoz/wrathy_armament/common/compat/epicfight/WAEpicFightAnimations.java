package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.sashakyotoz.wrathy_armament.WrathyArmament;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.ActionAnimation;
import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Armatures;

public class WAEpicFightAnimations {
    public static AnimationManager.AnimationAccessor<ActionAnimation> MURASAMA_RIPPER_WHIRLWIND;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MURASAMA_BLINK;
    public static AnimationManager.AnimationAccessor<ActionAnimation> BLADE_OF_CHAOS_CRUSH_THROW;
    public static AnimationManager.AnimationAccessor<ActionAnimation> BLADE_OF_CHAOS_SWEEP_THROW;
    public static AnimationManager.AnimationAccessor<ActionAnimation> BLADE_OF_CHAOS_CYCLONE;
    public static AnimationManager.AnimationAccessor<ActionAnimation> FROSTMOURNE_SOMERSAULT;
    public static AnimationManager.AnimationAccessor<ActionAnimation> FROSTMOURNE_SOUL_RAIN;
    public static AnimationManager.AnimationAccessor<ActionAnimation> FROSTMOURNE_RAISE_DEAD;
    public static AnimationManager.AnimationAccessor<ActionAnimation> ZENITH_SWORD_VOLLEY;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MIRROR_SWORD_PUSH;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MIRROR_SWORD_BEAM;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MASTER_SWORD_SPIN_SLASH;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MASTER_SWORD_WIND_SLASH;
    public static AnimationManager.AnimationAccessor<StaticAnimation> MASTER_SWORD_SKYWARD_HOLD;
    public static AnimationManager.AnimationAccessor<ActionAnimation> JOHANNES_SWORD_LEAP_CLEAVE;
    public static AnimationManager.AnimationAccessor<ActionAnimation> JOHANNES_SWORD_DAGGER_BACKSTEP;
    public static AnimationManager.AnimationAccessor<StaticAnimation> PHANTOM_LANCER_CHARGE;
    public static AnimationManager.AnimationAccessor<ActionAnimation> PHANTOM_LANCER_THRUST;
    public static AnimationManager.AnimationAccessor<ActionAnimation> PHANTOM_LANCER_SHOCKWAVE;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MISTSPLITTER_ELEMENT_SHIFT;
    public static AnimationManager.AnimationAccessor<ActionAnimation> MISTSPLITTER_DEFENSE_STANCE;
    public static AnimationManager.AnimationAccessor<ActionAnimation> HALF_ZATOICHI_DASH_CUT;
    public static AnimationManager.AnimationAccessor<ActionAnimation> HALF_ZATOICHI_HONORBOUND;
    public static AnimationManager.AnimationAccessor<ActionAnimation> BLACKRAZOR_SOUL_FEAST;
    public static AnimationManager.AnimationAccessor<StaticAnimation> PURE_NAIL_CHARGE;
    public static AnimationManager.AnimationAccessor<ActionAnimation> PURE_NAIL_PALE_ARC;
    public static AnimationManager.AnimationAccessor<StaticAnimation> PURE_NAIL_MEND;
    public static AnimationManager.AnimationAccessor<ActionAnimation> PURE_NAIL_DASH_SLASH;
    public static AnimationManager.AnimationAccessor<ActionAnimation> PURE_NAIL_CYCLONE_SLASH;

    public static void register(AnimationManager.AnimationRegistryEvent event) {
        event.newBuilder(WrathyArmament.MOD_ID, WAEpicFightAnimations::build);
    }

    public static void build(AnimationManager.AnimationBuilder builder) {
        MURASAMA_RIPPER_WHIRLWIND = builder.nextAccessor("biped/skill/murasama_ripper_whirlwind", accessor -> free(new ActionAnimation(0.1F, accessor, Armatures.BIPED)));
        MURASAMA_BLINK = builder.nextAccessor("biped/skill/murasama_blink", accessor ->
                new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        BLADE_OF_CHAOS_CRUSH_THROW = builder.nextAccessor("biped/skill/blade_of_chaos_crush_throw", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        BLADE_OF_CHAOS_SWEEP_THROW = builder.nextAccessor("biped/skill/blade_of_chaos_sweep_throw", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        BLADE_OF_CHAOS_CYCLONE = builder.nextAccessor("biped/skill/blade_of_chaos_cyclone", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        FROSTMOURNE_SOMERSAULT = builder.nextAccessor("biped/skill/frostmourne_somersault", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        FROSTMOURNE_SOUL_RAIN = builder.nextAccessor("biped/skill/frostmourne_soul_rain", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        FROSTMOURNE_RAISE_DEAD = builder.nextAccessor("biped/skill/frostmourne_raise_dead", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        ZENITH_SWORD_VOLLEY = builder.nextAccessor("biped/skill/zenith_sword_volley", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        MIRROR_SWORD_PUSH = builder.nextAccessor("biped/skill/mirror_sword_push", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        MIRROR_SWORD_BEAM = builder.nextAccessor("biped/skill/mirror_sword_beam", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        MASTER_SWORD_SPIN_SLASH = builder.nextAccessor("biped/skill/master_sword_spin_slash", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        MASTER_SWORD_WIND_SLASH = builder.nextAccessor("biped/skill/master_sword_wind_slash", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        MASTER_SWORD_SKYWARD_HOLD = builder.nextAccessor("biped/skill/master_sword_skyward_hold", accessor -> new StaticAnimation(0.15F, true, accessor, Armatures.BIPED));
        JOHANNES_SWORD_LEAP_CLEAVE = builder.nextAccessor("biped/skill/johannes_sword_leap_cleave", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        JOHANNES_SWORD_DAGGER_BACKSTEP = builder.nextAccessor("biped/skill/johannes_sword_dagger_backstep", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        PHANTOM_LANCER_CHARGE = builder.nextAccessor("biped/skill/phantom_lancer_charge", accessor -> new StaticAnimation(0.15F, true, accessor, Armatures.BIPED));
        PHANTOM_LANCER_THRUST = builder.nextAccessor("biped/skill/phantom_lancer_thrust", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        PHANTOM_LANCER_SHOCKWAVE = builder.nextAccessor("biped/skill/phantom_lancer_shockwave", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        MISTSPLITTER_ELEMENT_SHIFT = builder.nextAccessor("biped/skill/mistsplitter_element_shift", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        MISTSPLITTER_DEFENSE_STANCE = builder.nextAccessor("biped/skill/mistsplitter_defense_stance", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        HALF_ZATOICHI_DASH_CUT = builder.nextAccessor("biped/skill/half_zatoichi_dash_cut", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        HALF_ZATOICHI_HONORBOUND = builder.nextAccessor("biped/skill/half_zatoichi_honorbound", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        BLACKRAZOR_SOUL_FEAST = builder.nextAccessor("biped/skill/blackrazor_soul_feast", accessor -> new ActionAnimation(0.05F, accessor, Armatures.BIPED));
        PURE_NAIL_CHARGE = builder.nextAccessor("biped/skill/pure_nail_charge", accessor -> new StaticAnimation(0.15F, true, accessor, Armatures.BIPED));
        PURE_NAIL_PALE_ARC = builder.nextAccessor("biped/skill/pure_nail_pale_arc", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        PURE_NAIL_MEND = builder.nextAccessor("biped/skill/pure_nail_mend", accessor -> new StaticAnimation(0.2F, true, accessor, Armatures.BIPED));
        PURE_NAIL_DASH_SLASH = builder.nextAccessor("biped/skill/pure_nail_dash_slash", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
        PURE_NAIL_CYCLONE_SLASH = builder.nextAccessor("biped/skill/pure_nail_cyclone_slash", accessor -> free(new ActionAnimation(0.05F, accessor, Armatures.BIPED)));
    }

    public static ActionAnimation free(ActionAnimation animation) {
        return animation.newTimePair(0.0F, Float.MAX_VALUE)
                .addStateRemoveOld(EntityState.MOVEMENT_LOCKED, false)
                .addStateRemoveOld(EntityState.TURNING_LOCKED, false);
    }
}
