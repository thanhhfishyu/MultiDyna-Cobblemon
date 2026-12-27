<p align="center"><img src="screenshots/banner.png" alt="MultiDyna" width="100%"></p>

# MultiDyna

An addon for **Cobblemon** + **Mega Showdown** that removes the "one Dynamax per battle" rule.
Every Pokémon on your team can Dynamax or Gigantamax once per battle, and in double battles both of
your Pokémon can do it **in the same turn**.

Made for and tested in the **Cobbleverse** modpack.

## Features

- Dynamax or Gigantamax more than one Pokémon in a single battle (each Pokémon still only once).
- In doubles, pick Dynamax for both of your Pokémon on the same turn; the button stays available.
- Adjustable limit per side per battle, from 1 to unlimited.
- NPC trainers and wild Pokémon keep the normal one-per-battle rule, unless you turn that off.
- No new items, blocks or world data. Safe to add to or remove from an existing world.

Everything else follows Mega Showdown's own rules: you still need a Dynamax Band (or Omni Ring) and a
Power Spot nearby, and Dynamax still lasts three turns.

## Screenshots

| Dynamax button still available for the second Pokémon | Charizard and Gengar Gigantamax together |
|---|---|
| ![](screenshots/1-second-dynamax-button.png) | ![](screenshots/2-two-gigantamax.png) |
| **Both on the field, in battle** | **Lapras and Pikachu, later in the same battle** |
| ![](screenshots/3-battle-view.png) | ![](screenshots/4-lapras-pikachu-same-battle.png) |

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| Fabric Loader | 0.16 or newer |
| Fabric API | any for 1.21.1 |
| Cobblemon | 1.8.0 or newer (tested on 1.8.4) |
| Mega Showdown | tested on 1.3.3 |

## Installation

1. Download `MultiDyna-<version>.jar` from the [Releases](../../releases) page.
2. Put it in the `mods` folder:
   - **Singleplayer:** the `mods` folder of your game or modpack instance.
   - **Server:** the server's `mods` folder **and** every player's `mods` folder.
3. Start the game. The config file is created on first launch.

The battle rules run on the server and the Dynamax button runs on the client. If only the server has
the mod, a team can still Dynamax several times per battle, but only one Pokémon per turn.

To remove it, delete the jar. Battles go back to one Dynamax per battle.

## Configuration

`config/multidyna.json` on the server (or in your instance for singleplayer):

```json
{
  "enabled": true,
  "maxDynamaxPerBattle": 6,
  "allowSameTurn": true,
  "oncePerPokemon": true,
  "playersOnly": true
}
```

| Option | Default | Description |
|---|---|---|
| `enabled` | `true` | Turns the mod off without removing it. |
| `maxDynamaxPerBattle` | `6` | How many times one side can Dynamax in a battle. `0` = no limit, `1` = normal rule. |
| `allowSameTurn` | `true` | Lets both of your Pokémon Dynamax in the same turn of a double battle. |
| `oncePerPokemon` | `true` | Each Pokémon can Dynamax only once per battle. Set to `false` to let it Dynamax again after it returns to normal. |
| `playersOnly` | `true` | NPC trainers and wild Pokémon keep one Dynamax per battle. |

If two Pokémon pick Dynamax in the same turn and only one more is allowed, the second one uses its
normal move instead. The turn is never rejected.

## Commands

Requires permission level 2 (operators).

| Command | Description |
|---|---|
| `/multidyna` | Shows the current settings. |
| `/multidyna reload` | Reloads `config/multidyna.json` without a restart. |

## Troubleshooting

- **No Dynamax button at all:** wear a Dynamax Band and stay close to a Power Spot. Pokémon that
  can Mega Evolve or are holding a Z-Crystal can't Dynamax; this is a Mega Showdown rule.
- **The button disappears for the second Pokémon in doubles:** the mod is missing on the client, or
  `allowSameTurn` is `false`.
- **Still only one Dynamax per battle:** check that the server log contains `Battle rules patched`,
  and that `maxDynamaxPerBattle` is not `1`.

## Compatibility

- Tested on a server with the Cobbleverse 1.8.1 mods.
- Battle rules tested together with MultiMega and MultiTera. Mega Evolution, Z-Moves and
  Terastallization are not changed.
- No Showdown file is edited. The rules are changed in memory when the server starts, and applied again
  automatically after `/reloadshowdown`.

## Building from source

JDK 21 is required.

```bash
./gradlew build
```

The jar is written to `build/libs/`. Every push also builds it through GitHub Actions; the jar is under
**Actions** → latest run → **Artifacts**.

## License

MIT, see [LICENSE](LICENSE). Copyright (c) 2026 FishyuMC.

MultiDyna is an independent addon and is not affiliated with the Cobblemon or Mega Showdown teams.
Pokémon and all related names are trademarks of Nintendo, Game Freak and The Pokémon Company.
