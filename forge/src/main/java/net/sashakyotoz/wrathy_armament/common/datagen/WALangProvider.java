package net.sashakyotoz.wrathy_armament.common.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.common.data.LanguageProvider;
import net.lcc.sollib.api.common.registry.holder.BlockHolder;
import net.lcc.sollib.api.common.registry.holder.EntityHolder;
import net.lcc.sollib.api.common.registry.holder.ItemHolder;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.registers.WARegistryHelper;

public class WALangProvider extends LanguageProvider {
    private static final String NORMAL_CHARS = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_,;.?!/\\'";
    private static final String UPSIDE_DOWN_CHARS = " ɐqɔpǝɟbɥıظʞןɯuodbɹsʇnʌʍxʎzⱯᗺƆᗡƎℲ⅁HIſʞꞀWNOԀὉᴚS⟘∩ΛMXʎZ0ƖᄅƐㄣϛ9ㄥ86‾'؛˙¿¡/\\,";
    private final boolean upsideDown;

    public WALangProvider(PackOutput packOutput, String locale, boolean upsideDown) {
        super(packOutput, WrathyArmament.MOD_ID, locale);
        this.upsideDown = upsideDown;
    }

    @Override
    protected void addTranslations() {
        WARegistryHelper.forEach(ItemHolder.class, item -> {
            if (!(item.get() instanceof BlockItem))
                this.addItem(item);
        });
        WARegistryHelper.forEach(EntityHolder.class, this::addEntityType);
        WARegistryHelper.forEach(BlockHolder.class, this::addBlock);
        add("creativetab.wrathy_armament_tab", "Wrathy Armament");
        add("tooltip.press_shift", "Press [ Shift ]");
        add("pack.wrathy_armament.epic_fight", "Wrathy Armament: Epic Fight movesets");
        add("pack.wrathy_armament.epic_fight.description", "Epic Fight movesets and abilities for Wrathy Armament weapons");
        add("skill.wrathy_armament.murasama_ripper_whirlwind", "Ripper Whirlwind");
        add("skill.wrathy_armament.murasama_ripper_whirlwind.tooltip", "Let Ripper Mode take over: spin four times, cutting everything within 5 blocks on every turn. Sneak and attack to dash to an enemy in your path.");
        add("skill.wrathy_armament.blade_of_chaos_chains_of_chaos", "Chains of Chaos");
        add("skill.wrathy_armament.blade_of_chaos_chains_of_chaos.tooltip", "Tap to throw both blades with the selected move. Sneak and release quickly to switch moves, or sneak and hold for a second to unleash the Cyclone of Chaos.");
        add("skill.wrathy_armament.frostmourne_lich_kings_hunger", "Lich King's Hunger");
        add("skill.wrathy_armament.frostmourne_lich_kings_hunger.tooltip", "Tap to somersault forward and slam the ground, freezing everything in a line ahead. Hold for a second and release to call down a rain of souls. Sneak and tap to raise a Lich Myrmidon, spending one charge.");
        add("skill.wrathy_armament.zenith_sword_volley", "Sword Volley");
        add("skill.wrathy_armament.zenith_sword_volley.tooltip", "Throw one of the swords the Zenith is forged from at your enemies. Each throw sends the next sword and hits a little harder; after the fourth the cycle starts again with a longer rest.");
        add("skill.wrathy_armament.mirror_sword_sight_of_reflection", "Sight of Reflection");
        add("skill.wrathy_armament.mirror_sword_sight_of_reflection.tooltip", "Sneak and tap to sweep the blade and throw back everything within 7 blocks. Once the sword has stored damage taken by you, hold for over half a second and release to fire it back as a piercing beam.");
        add("skill.wrathy_armament.master_sword_skyward_strike", "Skyward Strike");
        add("skill.wrathy_armament.master_sword_skyward_strike.tooltip", "Tap for Alter Time: a spinning slash, and a second later you return to the last safe spot you stood on. Sneak and tap for Gale Strike: a blast of wind ahead launches you backward. Sneak and hold to raise the blade and harm undead in front of you.");
        add("skill.wrathy_armament.johannes_sword_traitors_arsenal", "Traitor's Arsenal");
        add("skill.wrathy_armament.johannes_sword_traitors_arsenal.tooltip", "Tap to Dash: blades burst into the air ahead as you leap into a forward cleave. Sneak and tap for Dagger Backstep: throw four daggers and spring back.");
        add("skill.wrathy_armament.phantom_lancer_phantom_shock", "Phantom Shock");
        add("skill.wrathy_armament.phantom_lancer_phantom_shock.tooltip", "Tap for Circular Attack: a shockwave hits everything within 3 blocks. Hold for almost a second and release for Ranged Sweep Attack: a wave of phantoms surges far ahead, and the shockwave still follows if the wave hits nothing.");
        add("skill.wrathy_armament.mistsplitter_reforged_light_of_the_elements", "Light of the Elements");
        add("skill.wrathy_armament.mistsplitter_reforged_light_of_the_elements.tooltip", "Tap to shift the blade to the next element: fire, water, earth, elemental or air. Sneak and tap to switch the elemental defense on or off.");
        add("skill.wrathy_armament.half_zatoichi_honorbound", "Honorbound");
        add("skill.wrathy_armament.half_zatoichi_honorbound.tooltip", "Tap to dash forward, spending one hit charge. Sneak and tap with 3 or more charges to enter adrenalin: faster and lighter, but with less max health. Sneak and tap again to leave it.");
        add("skill.wrathy_armament.blackrazor_soul_hunter", "Soul Hunter");
        add("skill.wrathy_armament.blackrazor_soul_hunter.tooltip", "Sneak and tap with 2 or more devoured souls to feed one to the blade: Strength II for 10 seconds. Kills feed it souls; let it go hungry and it turns on you.");
        add("skill.wrathy_armament.pure_nail_pale_arc", "Pale Arc");
        add("skill.wrathy_armament.pure_nail_pale_arc.tooltip", "Hold for a second until the nail glints, then release: standing cuts a wide Pale Arc, sprinting lunges into a Dash Slash, in mid-air spins a Cyclone Slash. Sneak and hold while standing still to Mend: every second, 3 charges turn into health. Hit enemies to gather charges; strike an enemy below you while falling to bounce off it.");
        add("item.wrathy_armament.material", "Material");
        add("item.wrathy_armament.action_item", "Action Item");
        add("subtitles.item.phantom_lancer", "Splash of phantoms");
        add("subtitles.item.light_swing", "Light sword swing");
        add("subtitles.item.katana_swing", "Katana-like swing");
        add("subtitles.item.soul_swing", "Soulful sword swing");
        add("subtitles.entity.moon_lord_hurt", "Moon Lord hurt");
        add("enchantment.wrathy_armament.phantom_fury", "Phantom Fury");
        add("enchantment.wrathy_armament.nightmare_jumping", "Nightmare Jumping");
        add("enchantment.wrathy_armament.phantoquake", "Phantoquake");
        add("effect.wrathy_armament.brightness", "Brightness");
        add("structure.wrathy_armament.protection", "Structure, reinforced by magic, cancels this action");
        add("boss.wrathy_armament.sashakyotoz.appeared", "On the fourth sleepless day, nightmare were visualized");
        add("boss.wrathy_armament.johannes_fountain.dying", "The sun... I had forgotten how it feels");
        addWeaponsDescriptions();
        addTooltips();
        addDeathDescriptions();
        addBossDescriptions();
    }

    private void addWeaponsDescriptions() {
        add("item.wrathy_armament.abilities.fire", "§6Fire");
        add("item.wrathy_armament.abilities.water", "§9Water");
        add("item.wrathy_armament.abilities.elemental", "§5Elementalis");
        add("item.wrathy_armament.abilities.earth", "§aEarth");
        add("item.wrathy_armament.abilities.air", "§fAir");
        add("item.wrathy_armament.abilities.WRATH_OF_ARTEMIS", "Wrath of artemis");
        add("item.wrathy_armament.abilities.CYCLONE_OF_CHAOS", "Cyclone of chaos");
        add("item.wrathy_armament.abilities.NEMEAN_CRUSH", "Nemean crush");
        add("item.wrathy_armament.frostmourne_charge", "Souls contain: ");
        add("item.wrathy_armament.half_zatoichi_charge", "Hits charge: ");
        add("item.wrathy_armament.mirror_sword_charge", "Damage keep: ");
        add("item.wrathy_armament.blackrazor_hungry_timer", "Require new souls in: ");
        add("item.wrathy_armament.pure_nail_tier0", "Old Nail");
        add("item.wrathy_armament.pure_nail_tier1", "Sharpened Nail");
        add("item.wrathy_armament.pure_nail_tier2", "Channelled Nail");
        add("item.wrathy_armament.pure_nail_tier3", "Coiled Nail");
        add("item.wrathy_armament.pure_nail_tier4", "Pure Nail");
        add("item.wrathy_armament.pure_nail_charge", "Charges: ");

        add("jei.wrathy_armament.phantom_lancer", """
                First weapon that was added to the mod. \
                
                In itself presents mix of scythe and glaive from Minecraft Dungeons. \
                
                In mod can be obtained by slaying SashaKYotoz in phantom \
                
                armor that appears each 4th night which player doesn't sleep""");
        add("jei.wrathy_armament.mirror_sword", """
                Weapon made up by Habciak, Polish translator of mod, \
                
                with idea to reuse taken damage. \
                
                In mod can be obtained by slaying Habciak in his cuboid\
                
                structure in desert biomes""");
        add("jei.wrathy_armament.master_sword", """
                Sword from The Legend of Zelda series. \
                
                In mod can be obtained by taking it from stone handler \
                
                in muddy structure in mangrove swamp biome. \
                
                Attacks and abilities are added according to description \
                
                of them on wiki of The Legend of Zelda""");
        add("jei.wrathy_armament.johannes_sword", """
                Rogue Legacy inspired sword that Johannes, last boss \
                
                in Rogue Legacy I, has in its arm when fighting player. \
                
                In mod can be obtained by slaying Johannes \
                
                in huge castle-like structure in plains biomes. \
                
                Attacks and abilities are added according to attacks \
                
                of Johannes in Rogue Legacy against player in final of game""");
        add("jei.wrathy_armament.frostmourne", """
                Legendary weapon from World of Warcraft series \
                
                implemented into mod from scratch of its look. \
                
                In mod can be obtained by slaying Lich King spawned \
                
                in icecrown citadel structure in snowy plains biomes. \
                
                Attacks and abilities are added according to description \
                
                of them on wiki of WOW""");
        add("jei.wrathy_armament.mistsplitter_reforged", """
                Weapon from Genshin Impact, \
                
                suggested by ash_ketchum0401 to be added into mod. \
                
                Attacks and abilities are added according to description \
                
                of them on wiki and information given by ash_ketchum0401""");
        add("jei.wrathy_armament.murasama", """
                Powerful katana-like weapon from Metal Gear series \
                
                implemented into mod from scratch of its look. \
                
                Attacks and abilities are added according to description \
                
                of them on wiki of Metal Gear. \
                
                Easter egg: rename blade into Muramasa, and it'll change""");
        add("jei.wrathy_armament.pure_nail", """
                Nail of the Knight from Hollow Knight, \
                
                reforged to its purest form. \
                
                Hits gather charges like soul, the nail bounces \
                
                off enemies below you, and charges can mend wounds.""");
        add("jei.wrathy_armament.cracked_nail", """
                An old, chipped nail. \
                
                Found in chests of Ancient Cities, \
                
                deep below the surface.""");
        add("jei.wrathy_armament.half_zatoichi", """
                Katana from Team Fortress 2 \
                
                implemented into mod from its look and gameplay with it. \
                
                Attacks and abilities are added according to videos \
                
                with using Half Zatoichi.""");
        add("jei.wrathy_armament.blade_of_chaos", """
                Legendary blade from God Of War series \
                
                implemented into mod from its context and look in God Of War 1""");
        add("jei.wrathy_armament.blackrazor", """
                Epic sword from Baldur's Gate and D&D in general, \
                
                suggested by sirdragonblaster to be added into mod. \
                
                In mod can be obtained by taking it from stone handler \
                
                in buried stone bricks structure in mountain biomes \
                
                Attacks and abilities are added according to description \
                
                of them on wiki and information given by sirdragonblaster""");
        add("jei.wrathy_armament.lunar_voodoo_doll", """
                Modified Guide Voodoo Doll. \
                
                Doll can be dropped from Guide if player slayed him at night and moon is visible. \
                
                Once thrown into water, Moon Lord will be spawned if sky is visible and it's night time""");
    }

    private void addTooltips() {
        add("tooltip.wrathy_armament.type.lance", "Lance");
        add("tooltip.wrathy_armament.type.longsword", "Longsword");
        add("tooltip.wrathy_armament.type.greatsword", "Greatsword");
        add("tooltip.wrathy_armament.type.chained_blades", "Chained blades");
        add("tooltip.wrathy_armament.type.runeblade", "Runeblade");
        add("tooltip.wrathy_armament.type.katana", "Katana");
        add("tooltip.wrathy_armament.type.sword", "Sword");
        add("tooltip.wrathy_armament.ability.circular_attack", "Circular Attack");
        add("tooltip.wrathy_armament.ability.circular_attack.desc", "A shockwave hits everything close.");
        add("tooltip.wrathy_armament.ability.ranged_sweep", "Ranged Sweep");
        add("tooltip.wrathy_armament.ability.ranged_sweep.desc", "A wave of phantoms flies far ahead.");
        add("tooltip.wrathy_armament.ability.sight_of_reflection", "Sight of Reflection");
        add("tooltip.wrathy_armament.ability.sight_of_reflection.desc", "Fire stored damage back as a beam.");
        add("tooltip.wrathy_armament.ability.repel", "Repel");
        add("tooltip.wrathy_armament.ability.repel.desc", "Push everything within 7 blocks away.");
        add("tooltip.wrathy_armament.ability.oo_zenith", "Oo Zenith");
        add("tooltip.wrathy_armament.ability.oo_zenith.desc", "Throw the next of its forged swords.");
        add("tooltip.wrathy_armament.ability.dash", "Dash");
        add("tooltip.wrathy_armament.ability.dash.desc", "Hop, hurl axes, then lunge forward.");
        add("tooltip.wrathy_armament.ability.spear_attack", "Spear Attack");
        add("tooltip.wrathy_armament.ability.spear_attack.desc", "A line of spears erupts from the ground.");
        add("tooltip.wrathy_armament.ability.dagger_backstep", "Dagger Backstep");
        add("tooltip.wrathy_armament.ability.dagger_backstep.desc", "Throw four daggers and step back.");
        add("tooltip.wrathy_armament.ability.gale_strike", "Gale Strike");
        add("tooltip.wrathy_armament.ability.gale_strike.desc", "Blast wind ahead and launch yourself back.");
        add("tooltip.wrathy_armament.ability.alter_time", "Alter Time");
        add("tooltip.wrathy_armament.ability.alter_time.desc", "Spin slash, then return to your last safe spot.");
        add("tooltip.wrathy_armament.ability.warding_light", "Warding Light");
        add("tooltip.wrathy_armament.ability.warding_light.desc", "Harm undead in front of you.");
        add("tooltip.wrathy_armament.ability.sword_beam", "Sword Beam");
        add("tooltip.wrathy_armament.ability.sword_beam.desc", "Send a ranged beam of light.");
        add("tooltip.wrathy_armament.ability.rising_fury", "Rising Fury");
        add("tooltip.wrathy_armament.ability.rising_fury.desc", "Launch and burn everything around you.");
        add("tooltip.wrathy_armament.ability.gods_combo", "God's Combo");
        add("tooltip.wrathy_armament.ability.gods_combo.desc", "Throw both blades, one in each hand. Sneak + tap Use changes the move.");
        add("tooltip.wrathy_armament.ability.frozen_somersault", "Frozen Somersault");
        add("tooltip.wrathy_armament.ability.frozen_somersault.desc", "Leap, slam and freeze a line ahead.");
        add("tooltip.wrathy_armament.ability.soulstorm_barrage", "Soulstorm Barrage");
        add("tooltip.wrathy_armament.ability.soulstorm_barrage.desc", "Call down a rain of souls.");
        add("tooltip.wrathy_armament.ability.rising_of_the_fallen", "Rising of the Fallen");
        add("tooltip.wrathy_armament.ability.rising_of_the_fallen.desc", "Spend 1 soul (needs 2) to raise a Lich Myrmidon.");
        add("tooltip.wrathy_armament.ability.ripper_whirlwind", "Ripper Whirlwind");
        add("tooltip.wrathy_armament.ability.ripper_whirlwind.desc", "Spin four times, cutting everything within 5 blocks.");
        add("tooltip.wrathy_armament.ability.blade_blink", "Blade Blink");
        add("tooltip.wrathy_armament.ability.blade_blink.desc", "Dash to an enemy in line with you.");
        add("tooltip.wrathy_armament.ability.hf_absorption", "HF Absorption");
        add("tooltip.wrathy_armament.ability.hf_absorption.desc", "Each hit makes you faster for a while.");
        add("tooltip.wrathy_armament.ability.element_shift", "Element Shift");
        add("tooltip.wrathy_armament.ability.element_shift.desc", "Switch to the next element.");
        add("tooltip.wrathy_armament.ability.elemental_ward", "Elemental Ward");
        add("tooltip.wrathy_armament.ability.elemental_ward.desc", "Turn the elemental defense on or off.");
        add("tooltip.wrathy_armament.ability.time_charger", "Time Charger");
        add("tooltip.wrathy_armament.ability.time_charger.desc", "Rest the blade to power up your next hits.");
        add("tooltip.wrathy_armament.ability.charge_dash", "Charge Dash");
        add("tooltip.wrathy_armament.ability.charge_dash.desc", "Dash forward for 1 hit charge.");
        add("tooltip.wrathy_armament.ability.adrenalin", "Adrenalin");
        add("tooltip.wrathy_armament.ability.adrenalin.desc", "Faster, but less max health. Needs 3 charges to start or stop.");
        add("tooltip.wrathy_armament.ability.hostage_of_weapon", "Hostage of Weapon");
        add("tooltip.wrathy_armament.ability.hostage_of_weapon.desc", "Hits build charge. Sheathing it while charged hurts you.");
        add("tooltip.wrathy_armament.ability.soul_hunter", "Soul Hunter");
        add("tooltip.wrathy_armament.ability.soul_hunter.desc", "Spend 1 soul (needs 2) for Strength II, 10 s.");
        add("tooltip.wrathy_armament.ability.devour", "Devour");
        add("tooltip.wrathy_armament.ability.devour.desc", "Kills feed it souls, heal and speed you. Left hungry, it turns on you.");
        add("tooltip.wrathy_armament.ability.falling_strike", "Falling Strike");
        add("tooltip.wrathy_armament.ability.falling_strike.desc", "Hit a foe below you to bounce off unharmed.");
        add("tooltip.wrathy_armament.ability.nail_arts", "Nail Arts");
        add("tooltip.wrathy_armament.ability.nail_arts.desc", "Standing: Pale Arc. Sprinting: Dash Slash. In air: Cyclone Slash.");
        add("tooltip.wrathy_armament.ability.mend", "Mend");
        add("tooltip.wrathy_armament.ability.mend.desc", "Stand still to turn 3 charges into health.");
        add("tooltip.wrathy_armament.counter.element", "Element: ");
        add("tooltip.wrathy_armament.counter.ward", "Elemental defense: ");
        add("tooltip.wrathy_armament.counter.rest_power", "Stored power: ");
        add("tooltip.wrathy_armament.counter.move", "Selected move: ");
        add("tooltip.wrathy_armament.lore.mythril_ingot", "Light as cloth, hard as a promise.");
        add("tooltip.wrathy_armament.found.mythril_ingot", "Source: Moon Lord");
        add("tooltip.wrathy_armament.lore.shard_of_clear_mythril", "A sliver of unclouded metal.");
        add("tooltip.wrathy_armament.found.shard_of_clear_mythril", "Source: jungle temple chests, King's Castle treasure");
        add("tooltip.wrathy_armament.lore.shard_of_orichalcum", "It still holds the warmth of old sands.");
        add("tooltip.wrathy_armament.found.shard_of_orichalcum", "Source: desert pyramid archaeology, Habciak's chest");
        add("tooltip.wrathy_armament.lore.shard_of_mechanvil", "Ticks faintly when held close.");
        add("tooltip.wrathy_armament.found.shard_of_mechanvil", "Source: trail ruins archaeology");
        add("tooltip.wrathy_armament.lore.shard_of_netherness", "A splinter that never cools.");
        add("tooltip.wrathy_armament.found.shard_of_netherness", "Source: Nether fortress chests");
        add("tooltip.wrathy_armament.lore.cracked_nail", "Old, chipped, and waiting.");
        add("tooltip.wrathy_armament.found.cracked_nail", "Source: ancient city chests");
        add("tooltip.wrathy_armament.lore.meowmere", "It purrs. Do not ask why.");
        add("tooltip.wrathy_armament.found.meowmere", "Source: Moon Lord");
        add("tooltip.wrathy_armament.lore.copper_sword", "Every legend starts somewhere humble.");
        add("tooltip.wrathy_armament.lore.lunar_voodoo_doll", "It stares back under moonlight.");
        add("tooltip.wrathy_armament.found.lunar_voodoo_doll", "Source: the Guide, killed by a player at night under open sky");
        add("tooltip.wrathy_armament.lore.meridia_beacon", "A light that does not belong here.");
        add("tooltip.wrathy_armament.use.lunar_voodoo_doll", "Throw it into water at night, under open sky, to call the Moon Lord.");
        add("tooltip.wrathy_armament.input.tap_use", "Tap Use");
        add("tooltip.wrathy_armament.input.use", "Use");
        add("tooltip.wrathy_armament.input.hold_use", "Hold Use");
        add("tooltip.wrathy_armament.input.hold_use_1", "Hold Use 1 s, release");
        add("tooltip.wrathy_armament.input.hold_use_06", "Hold Use 0.6 s, release");
        add("tooltip.wrathy_armament.input.hold_use_085", "Hold Use 0.85 s, release");
        add("tooltip.wrathy_armament.input.sneak", "Sneak");
        add("tooltip.wrathy_armament.input.attack_air", "Swing at air");
        add("tooltip.wrathy_armament.input.passive", "Passive");
        add("tooltip.wrathy_armament.input.attack_block", "Attack a block");
        add("tooltip.wrathy_armament.input.attack_falling", "Attack while falling");
        add("tooltip.wrathy_armament.xp", "%s/%s XP");
        add("tooltip.wrathy_armament.used_for", "Used for: %s");
        add("tooltip.wrathy_armament.epic_fight", "Epic Fight battle mode: Use abilities are on the weapon skill key.");
    }

    private void addDeathDescriptions() {
        add("death.attack.wrathy_armament.phantom_shock_message", "Overshocked by phantoms");
        add("death.attack.wrathy_armament.nightmare_jumping", "Set to dust");
    }

    private void addBossDescriptions() {
        add("boss.wrathy_armament.sashakyotoz", "SashaKYotoz, the Phantom Lancer Keeper");
        add("boss.wrathy_armament.habciak", "Habciak, the Mirror Sword Keeper");
        add("boss.wrathy_armament.lich_king", "Lich King, the Frostmourne Keeper");
        add("boss.wrathy_armament.johannes_knight", "Johannes, the Traitor");
        add("boss.wrathy_armament.johannes_fountain", "Johannes, the Fountain");
    }

    private void addEntityType(EntityHolder entity) {
        String key = entity.getID().getPath();
        super.add("entity.wrathy_armament." + key, convertToName(key));
    }

    @Override
    public void add(String key, String value) {
        if (upsideDown) super.add(key, toUpsideDown(value));
        else super.add(key, value);
    }

    private void addBlock(BlockHolder block) {
        String key = block.getID().getPath();
        super.add("block.wrathy_armament." + key, convertToName(key));
    }

    private void addItem(ItemHolder item) {
        String key = item.getID().getPath();
        super.add("item.wrathy_armament." + key, convertToName(key));
    }

    private String convertToName(String key) {
        StringBuilder builder = new StringBuilder(key.substring(0, 1).toUpperCase() + key.substring(1));
        for (int i = 1; i < builder.length(); i++) {
            if (builder.charAt(i) == '_') {
                builder.deleteCharAt(i);
                builder.replace(i, i + 1, " " + Character.toUpperCase(builder.charAt(i)));
            }
        }
        String name = builder.toString();
        return upsideDown ? toUpsideDown(name) : name;
    }

    private static String toUpsideDown(String name) {
        StringBuilder builder = new StringBuilder();

        for (int i = name.length() - 1; i >= 0; i--) {
            if (i > 2 && name.substring(i - 3, i + 1).equals("%1$s")) {
                builder.append(name, i - 3, i + 1);
                i -= 4;
                continue;
            }

            char upsideDown = UPSIDE_DOWN_CHARS.charAt(NORMAL_CHARS.indexOf(name.charAt(i)));
            builder.append(upsideDown);
        }

        return builder.toString();
    }
}
