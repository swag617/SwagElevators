# Admin Commands

SwagElevators has a single command tree: `/elevators`, with two aliases — `/ele` and `/elevator`.

## `/elevators give`

```
/elevators give <player> [color] [amount]
```

Gives an elevator shulker item to a player. This is currently the **only** subcommand — running `/elevators` with no arguments (or an unrecognized first argument) prints the usage message instead of doing anything.

### Arguments

| Argument | Required | Default | Notes |
|---|---|---|---|
| `<player>` | Yes | — | Must be an online player name; offline players are not supported (`Bukkit.getPlayer(...)` returns `null` and the command fails with `Player not found: <name>`). |
| `[color]` | No | `purple` | One of the 16 shulker colors below. Underscores and spaces are both accepted (e.g. `light_blue` or `light blue`). |
| `[amount]` | No | `1` | Integer from `1` to `64`. Non-numeric or out-of-range values are rejected with an error. |

### Valid Colors

`white`, `orange`, `magenta`, `light_blue`, `yellow`, `lime`, `pink`, `gray`, `light_gray`, `cyan`, `purple`, `blue`, `brown`, `green`, `red`, `black`

### Examples

```
/elevators give Notch
/elevators give Notch cyan
/elevators give Notch cyan 8
/ele give Notch red 64
```

### What You Get

The item is a shulker box of the chosen color and amount, tagged with the `elevator_marker` PDC key so it will auto-tag as an elevator when placed. It's given the display name **"Elevator Shulker"** (gold) with lore:

```
Place to create an elevator
Shift to go down, Jump to go up
```

### Inventory Handling

If the target's inventory is full, `addItem()` places what it can and any leftover items are **dropped on the ground at the target's feet** rather than lost. Both the target and the sender (if they're different people) get a chat confirmation reflecting whether anything was dropped.

### Tab Completion

Full tab completion is implemented:

- Arg 1: `give`
- Arg 2: online player names matching the typed prefix
- Arg 3: color names matching the typed prefix
- Arg 4: suggested amounts `1`, `8`, `16`, `32`, `64`

## Permission

`/elevators give` requires **`swagelevators.give`** (default: **op**). See [Permissions](../permissions/permissions.md) for the full list.

## See Also

- [Creating Elevators](../core-features/creating-elevators.md)
- [Permissions](../permissions/permissions.md)
