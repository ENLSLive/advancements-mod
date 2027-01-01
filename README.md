# Advancement Skill Tree

A Fabric mod for Minecraft 1.16.1 where you start out barely able to play. Jumping, punching, breaking blocks,
crafting and opening chests are all locked. Advancements give you skill points, and you spend those points to
unlock the game again. The goal is still to beat the Ender Dragon.

## How it works

- Every advancement gives skill points:

  | Advancement | Points |
  |---|---|
  | Task (square frame) | 1 |
  | Goal (rounded frame) | 2 |
  | Challenge (spiked frame, purple text) | 3 |

- Hover over an advancement in the advancements screen (`L`) to see what it is worth.
- Press `K` to open the skill tree and spend points. There are 51 skills in six branches: Body, Movement, Hands,
  Crafting, Combat and Exploration.
- Trying something you haven't unlocked shows which skill you need and what it costs.
- Each branch ends in a keystone, an optional bonus such as extra points from a whole advancement tab.
- Points and skills are kept when you die.

## Difficulties

Pick one on the Create World screen.

| Difficulty | Start points | What it changes |
|---|---|---|
| Easy | 1 | Basics such as jumping, eating, attacking and breaking blocks start unlocked |
| Normal | 1 | All the standard mechanics are locked |
| Hard | 0 | Some skills cost more. Also locks max health, air, mining tiers, blaze rods and ender pearl drops. Attacking is free |

## Install

You need Minecraft **1.16.1**, [Fabric Loader](https://fabricmc.net/use/) and
[Fabric API](https://modrinth.com/mod/fabric-api) for 1.16.1. Put the mod and Fabric API in your `mods` folder.

In multiplayer, the server and every player need the same version of the mod.

If you are updating from 0.3.1 or older, delete `config/skilltree.json` so Easy and Normal get the current costs.

## Commands

These need operator permissions (cheats in singleplayer).

| Command | What it does |
|---|---|
| `/skilltree info` | Shows the difficulty, your points and your skills |
| `/skilltree difficulty <easy\|normal\|hard>` | Changes the world's difficulty |
| `/skilltree points add <n>` | Gives you points |
| `/skilltree unlockall` | Unlocks every skill |
| `/skilltree reset` | Resets your points and skills |

## Config

`config/skilltree.json` is created the first time you start the game. In multiplayer, the server's values are used.

| Key | What it sets |
|---|---|
| `taskPoints`, `goalPoints`, `challengePoints` | Points per advancement type |
| `costs` | Skill costs on Easy and Normal |
| `hardCosts` | Skill costs on Hard |
| `defaultDifficulty` | Difficulty for dedicated servers and worlds made without the Create World option |

## Building

Gradle needs JDK 21. The mod itself is compiled for Java 8.

```bash
./gradlew build
```

The jar ends up in `build/libs/`. After changing a mixin, run `./gradlew runAuditClient`. It applies every mixin,
logs `SKILLTREE AUDIT OK` and closes the game.

## License

MIT
