# 🛗 SwagElevators

> Simple shulker-based elevators for Paper/Spigot 1.21+

SwagElevators turns shulker boxes into vertical elevators. Place one or more elevator shulkers in the same X/Z column at different heights, stand on top of one, then sneak to descend or jump to ascend — the plugin scans the column for the next tagged shulker and teleports you there with sound and particle feedback. No GUIs, no holograms, no database — just PDC tags on the shulker block and an in-memory per-player cooldown.

---

## Features

- **Shulker-based elevators** — any of the 16 shulker box colors work as an elevator
- **Shift to descend, jump to ascend** — the only two inputs players need
- **No player commands required** — place an elevator shulker and use it
- **Configurable cooldown** between teleports to stop spam-triggering
- **Configurable teleport sound and particle effect**, plus particle count
- **Floor names** — rename the shulker on an anvil before placing it (or it defaults to `Floor <Y>`), shown in the action bar after teleporting
- **Dye elevators** to change color with a right-click, preserving the elevator's identity, chain, floor name, and stored contents
- **Safe-destination check** — won't teleport you into a solid block; requires 2 clear blocks above the destination shulker
- **Automatic migration** from an older "Elevators" plugin's shulkers — happens passively the first time a player rides one, no command needed
- **Admin give command** — `/elevators give <player> [color] [amount]` with full tab completion

---

## Quick Links

| | |
|---|---|
| [Installation](getting-started/installation.md) | Get SwagElevators running on your server |
| [Configuration](getting-started/configuration.md) | All config.yml options explained |
| [How Elevators Work](core-features/how-it-works.md) | The detection, teleport, and safety logic |
| [Admin Commands](admin-commands/commands.md) | `/elevators give` reference |
| [Permissions](permissions/permissions.md) | All permission nodes |
| [Troubleshooting](troubleshooting/troubleshooting.md) | Common issues and fixes |

---

## Requirements

| Dependency | Required |
|---|---|
| Paper / Spigot 1.21.1+ (`api-version: 1.21`) | Yes |
| Java 17+ | Yes |
| Any economy/permissions plugin | No |
| Vault / PlaceholderAPI | No |
| [SwagAPI](https://github.com/swag617/SwagAPI) | No *(softdepend, load-order hint only — no services used yet)* |

> Functionally, SwagElevators only needs the Spigot/Paper API. SwagAPI is listed as a soft
> dependency purely so SwagElevators loads after it when both are present, in case a future
> feature wants a shared SwagAPI service — nothing calls into SwagAPI today.

> **Download / Source:** [GitHub](https://github.com/swag617/SwagElevators)
