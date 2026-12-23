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
        add("creativetab.wrathy_armament_tab", "Wrathly Armament Arsenal");
        add("tooltip.press_shift", "Press [ Shift ]");
        add("pack.wrathy_armament", "Wrathly Armament Pixel Swords");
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
        add("skill.wrathy_armament.johannes_sword_traitors_arsenal.tooltip", "Tap to Dash: blades burst into the air ahead as you leap into a forward cleave. Sneak and tap for Spear Attack: a line of spears rises ahead of you while you spring back.");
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
        addDeathDescriptions();
        addBossDescriptions();
    }

    private void addWeaponsDescriptions() {
        add("item.wrathy_armament.abilities", "- Abilities:");
        add("item.wrathy_armament.abilities.fire", "§6Fire");
        add("item.wrathy_armament.abilities.water", "§9Water");
        add("item.wrathy_armament.abilities.elemental", "§5Elementalis");
        add("item.wrathy_armament.abilities.earth", "§aEarth");
        add("item.wrathy_armament.abilities.air", "§fAir");
        add("item.wrathy_armament.abilities.WRATH_OF_ARTEMIS", "Wrath of artemis");
        add("item.wrathy_armament.abilities.CYCLONE_OF_CHAOS", "Cyclone of chaos");
        add("item.wrathy_armament.abilities.NEMEAN_CRUSH", "Nemean crush");
        add("item.wrathy_armament.phantom_lancer_hint", "- Circular Attack");
        add("item.wrathy_armament.phantom_lancer_hint1", "- Ranged Sweep Attack");
        add("item.wrathy_armament.phantom_lancer_circular_attack", "Creates explosion, that hits nearby mobs");
        add("item.wrathy_armament.left_hand", "When player holds item in left hand:");
        add("item.wrathy_armament.right_hand", "When player holds item in right hand:");
        add("item.wrathy_armament.phantom_lancer_sweep_attack", "Shoots wave of small phantoms in range of 16 blocks forward to player's view");
        add("item.wrathy_armament.johannes_sword_hint", "- Dash");
        add("item.wrathy_armament.johannes_sword_dash", "Push player forward to side of its view");
        add("item.wrathy_armament.johannes_sword_hint1", "- Spear Attack");
        add("item.wrathy_armament.johannes_sword_spear_attack", "Feel power of Johannes to spread spears above ground");
        add("item.wrathy_armament.zenith_hint", "- Oo Zenith");
        add("item.wrathy_armament.zenith_ability", "When swung, the sword sprites of its component swords fly towards enemies");
        add("item.wrathy_armament.master_sword_hint", "- Gale Strike");
        add("item.wrathy_armament.master_sword_attack", "Channels the power of the wind, launching the player backward in the direction of their head rotation and leaves explosive wave of air");
        add("item.wrathy_armament.master_sword_hint1", "- Alter Time");
        add("item.wrathy_armament.master_sword_alter_time", "Turn owner of sword back in time to safer location");
        add("item.wrathy_armament.blade_of_chaos_hint", "- Rising Fury");
        add("item.wrathy_armament.blade_of_chaos_attack", "Powerful attack, that launches enemies into air and fire them");
        add("item.wrathy_armament.blade_of_chaos_hint1", "- God's combo");
        add("item.wrathy_armament.blade_of_chaos_attack1", "Feel power of Kratos to manage Nemean crush, Cyclone of chaos and Wrath of artemis");
        add("item.wrathy_armament.frostmourne_hint", "- Soulstorm Barrage");
        add("item.wrathy_armament.frostmourne_attack", "Summons a torrent of souls that rains down upon the battlefield");
        add("item.wrathy_armament.frostmourne_hint1", "- Rising of fallen");
        add("item.wrathy_armament.frostmourne_attack1", "Killed undead enemy can arise to be your ally");
        add("item.wrathy_armament.frostmourne_charge", "Souls contain: ");
        add("item.wrathy_armament.murasama_hint", "- HF-absorption");
        add("item.wrathy_armament.murasama_attack", "Each hit of enemy in combo modify speed of sword's owner, stacks to 30%");
        add("item.wrathy_armament.mistsplitter_hint", "- Time charger");
        add("item.wrathy_armament.mistsplitter_attack", "Time of rest of sword converts in power of next attack");
        add("item.wrathy_armament.half_zatoichi_hint", "- Hostage of weapon");
        add("item.wrathy_armament.half_zatoichi_attack", "Hitting of enemy awards by regeneration, but switching of weapon takes it away");
        add("item.wrathy_armament.half_zatoichi_charge", "Hits charge: ");
        add("item.wrathy_armament.mirror_sword_hint", "- Sight of reflection");
        add("item.wrathy_armament.mirror_sword_mirroring", "Through the prism of sword, pierces hazards moving at player");
        add("item.wrathy_armament.mirror_sword_charge", "Damage keep: ");
        add("item.wrathy_armament.blackrazor_hint", "- Soul Hunter");
        add("item.wrathy_armament.blackrazor_attack", "Force and convert target's life into healing energy and a temporary boost of speed and strength for the wielder");
        add("item.wrathy_armament.blackrazor_hungry_timer", "Require new souls in: ");
        add("item.wrathy_armament.pure_nail_hint", "- Falling Strike");
        add("item.wrathy_armament.pure_nail_falling_strike", "Strike an enemy below you while falling to bounce off it unharmed");
        add("item.wrathy_armament.pure_nail_hint1", "- Nail Arts");
        add("item.wrathy_armament.pure_nail_pale_arc", "Standing for a wide Pale Arc, sprinting for a Dash Slash, mid-air for a Cyclone Slash");
        add("item.wrathy_armament.pure_nail_hint2", "- Mend");
        add("item.wrathy_armament.pure_nail_mend", "Sneak and hold while standing still to turn 3 charges into health");
        add("item.wrathy_armament.pure_nail_tier0", "Old Nail");
        add("item.wrathy_armament.pure_nail_tier1", "Sharpened Nail");
        add("item.wrathy_armament.pure_nail_tier2", "Channelled Nail");
        add("item.wrathy_armament.pure_nail_tier3", "Coiled Nail");
        add("item.wrathy_armament.pure_nail_tier4", "Pure Nail");
        add("item.wrathy_armament.pure_nail_charge", "Charges: ");
        add("item.wrathy_armament.game.master_sword", "-Original from The Legend of Zelda series");
        add("item.wrathy_armament.game.johannes_sword", "-Original from Rogue Legacy I");
        add("item.wrathy_armament.game.zenith", "-Original from Terraria");
        add("item.wrathy_armament.game.blade_of_chaos", "-Original from God of War series");
        add("item.wrathy_armament.game.frostmourne", "-Original from World of Warcraft");
        add("item.wrathy_armament.game.murasama", "-Original from Metal Gear");
        add("item.wrathy_armament.game.mistsplitter", "-Original from Genshin Impact");
        add("item.wrathy_armament.game.half_zatoichi", "-Original from Team Fortress 2");
        add("item.wrathy_armament.game.blackrazor", "-Original from D&D");
        add("item.wrathy_armament.game.pure_nail", "-Original from Hollow Knight");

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
