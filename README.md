# Freaking RPG

A full-fledged Paper **26.2** RPG plugin — classes, magic, procedural dungeons, loot, custom mobs, NPCs, quests, cutscenes, custom UIs, and AAA-style boss fights.

## Quick start

```powershell
cd $env:USERPROFILE\Projects\Freaking-RPG
git pull
.\gradlew.bat clean build runServer
```

In-game: `/op YourName`, then `/frpg menu`

## What's in the box

| System | Description |
|--------|-------------|
| **Main Menu** | Wynncraft-style GUI — class, spells, quests, dungeons, stats |
| **4 Classes** | Warrior, Mage, Archer, Assassin — unique stats + spell pools |
| **Magic** | 10 spells with mana, cooldowns, level requirements |
| **Custom Weapons** | Procedural loot (Common → Legendary) with class abilities |
| **Dungeons** | Procedural room-and-corridor generation, 3 themes |
| **Custom Mobs** | Shadow Stalker, Cavern Brute, Arcane Wisp, Dungeon Guardian |
| **NPCs** | Dialog trees — Guide Elena, Merchant Borin, Quest Master Theron |
| **Quests** | Kill objectives, XP rewards, quest journal UI |
| **Cutscenes** | Title-sequence intros on class selection |
| **Bosses** | Colossus Drill + The Astronomer (5-phase encounter) |

## Commands

```
/frpg menu                    — Open the main RPG menu
/frpg dungeon <crypt|cavern|arcane>
/frpg spell <spell_id>        — Cast a spell directly
/frpg hub                     — Spawn hub NPCs (admin)
/frpg boss list|spawn|stop    — Boss testing (op)
/frpg reload                  — Reload config (admin)
```

## Classes & spells

| Class | Spells |
|-------|--------|
| **Warrior** | Shield Bash, War Cry |
| **Mage** | Fireball, Arcane Bolt, Frost Nova, Meteor |
| **Archer** | Arrow Volley, Piercing Shot |
| **Assassin** | Shadow Step, Poison Blade |

Weapons from loot have a **right-click class ability** tied to your class.

## Dungeons

Three procedurally generated themes:

- **Crypt of the Fallen** — deepslate bricks, soul lanterns
- **Crystal Cavern** — amethyst, dripstone
- **Arcane Sanctum** — purpur, end rods

Each dungeon has 6–9 connected rooms (spawn, normal, treasure, decoration, boss) with themed walls/floors, corridor connections, decorations, and custom mob spawns.

## NPCs & quests

```
/frpg hub
```

Spawns three NPCs. Right-click to talk:

- **Guide Elena** — tutorial dialog, opens main menu
- **Merchant Borin** — shop dialog (expansion-ready)
- **Quest Master Theron** — gives "Crypt Cleansing" (kill 10 dungeon mobs)

## Boss fights

```
/frpg boss spawn colossus_drill
/frpg boss spawn astronomer
```

The Astronomer builds an observatory arena under you in the overworld.

## Project layout

```
src/main/java/dev/freakingrpg/
  player/       — Profiles, classes, XP, mana, persistence
  magic/        — Spell system + per-class implementations
  item/         — Rarity tiers, procedural loot generation
  mob/          — Custom mob types + spawner
  dungeon/      — Procedural generator, themes, instances
  npc/          — Dialog trees + NPC manager
  quest/        — Quest definitions + progress tracking
  ui/           — Main menu, spell book, dungeon portal, dialogs
  cinematic/    — Cutscene player
  boss/         — Boss combat framework + Astronomer + Colossus
  vfx/          — BlockDisplay effects
  listener/     — Combat, menus, join flow, mana regen
```

## Stack

- **Paper 26.2** / Java 25
- **Adventure API** for all text, boss bars, titles
- **BlockDisplay** for VFX (boss fights)
- **ModelEngine** hooks stubbed — install separately for custom models

## Roadmap

- [ ] Skill trees & skill point spending
- [ ] Merchant buy/sell economy
- [ ] More dungeon themes + mini-bosses per room
- [ ] Party system for dungeons
- [ ] Resource pack integration for custom item models
- [ ] ModelEngine boss bodies
