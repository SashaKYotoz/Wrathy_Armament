# Wrathy Armament Changelog

## Release v1.21.1-1.3 [NeoForge/Fabric]

### Important

- Everything from v1.20.1-1.3 below, now for NeoForge and Fabric on Minecraft 1.21.1.
- **Start a new world.** Weapons from 1.20.1 worlds and from v1.2 on 1.21.1 lose their sparkles and stored state. In
  1.20.1 worlds, other items near the mod's mobs can also lose their data and stack size. Back up your world first.
- Requires SolLib 2.3+ and AniTexLib 1.1.1+, plus NeoForge 21.1.230+ on NeoForge or Fabric API on Fabric.
- Client and server must both run 1.3. Fabric now refuses a different version with a message, as NeoForge does.

### New Features

- Decorated pots in the main room of the Muddy Temple can hold a Shard of Clear Mythril, with a 15% chance per pot.
- Optional Epic Fight support (NeoForge, 21.18.0+).
- Optional Better Combat 2.4.0+ and Player Animator 2.0.4+ support.

### Changes

- `can_sharpness_be_applied` now really allows Sharpness on the mod's weapons, through an anvil.
- With Epic Fight, the Phantom Lancer can no longer guard, like Epic Fight's own spears.

### Bug Fixes

- Fixed dungeons generating empty in v1.2 on 1.21.1.
- Fixed some Muddy Temples generating without the Master Sword's stone.
- Fixed the Worldshard Workbench not showing its contents to other players or after rejoining.
- Fixed the workbench hologram and crafting sparkles always using the same look.
- Fixed the Guide attacking himself.
- Fixed Cracked Nails being rarer in Ancient City chests than intended.
- Fixed Blades of Chaos not returning when thrown in creative mode.
- Fixed held abilities on Fabric, such as Frostmourne's, stopping early.
- Fixed Epic Fight dropping the guard with the Blackrazor, Mistsplitter and Master Sword, stopping the Pure Nail's Mend
  after the first heal, and stopping the Master Sword's sneak abilities after they hit an undead.

## Release v1.20.1-1.3 [Forge/Fabric]

### Important

- Wrathy Armament now supports Fabric as well as Forge on 1.20.1.
- Requires SolLib 2.1+ and AniTexLib 1.1.0+, plus Fabric API on Fabric.
- Client and server must both run 1.3.
- The Phantom Fury, Nightmare Jumping and Phantoquake enchantments are removed. Existing worlds still load.

### New Features

- New weapon: the Pure Nail, with Falling Strike, Pale Arc, Dash Slash, Cyclone Slash, Mend and five upgrade names.
- New material: the Cracked Nail, found in Ancient City chests.
- Optional Epic Fight support (Forge) with a moveset and skill for every weapon with abilities.
- Boss area attacks now show where and when they land.
- Swing trails and new effects on weapons.
- New tooltips that explain each ability, its input, and show live counters.
- Complete Ukrainian and Polish translations.
- New config options for effects and combat mod animations.
- New item tag for pack makers: `wrathy_armament:habciak_can_use`.

### Changes

- Habciak is rewritten: he copies your look, gear and weapon, and fights you with combos, wall leaps, a reflection
  guard, a mirror beam and golden apples.
- The True Eye of Cthulhu is remade, and the Moon Lord has new laser and eye-blade visuals.
- Boss area attacks hit a circle instead of a square.
- Johannes Knight attacks spawn half as many projectiles.
- The Lich King's myrmidons now rise in front of him.
- Zenith swords pierce and return, the fourth throw launches the Zenith itself, and the rest after it is shorter.
- The Phantom Lancer's ray now grows with sparkles, from 15x1.5 blocks to 30x6.5 blocks.
- Rebuilt Better Combat attack sets and Player Animator ability animations.
- Updated textures and weapon model display settings. The built-in pixel resource pack is removed.

### Bug Fixes

- Fixed a server crash caused by a dropped sword with 5 sparkles.
- Fixed the Worldshard Workbench deleting a sword when its output slot was occupied.
- Fixed the Blades of Chaos deleting and duplicating items.
- Fixed Habciak duplicating equipment.
- Fixed Mistsplitter's resting damage bonus never applying.
- Fixed the Mirror Sword not storing damage from the first hit.
- Fixed Johannes Sword and Frostmourne movement on dedicated servers.
- Fixed Half Zatoichi and Zenith timers being shared between players.
- Fixed floating Plume Mountain dungeons in newly generated chunks.
- Reduced lag spikes when pulling the Master Sword and Blackrazor.
