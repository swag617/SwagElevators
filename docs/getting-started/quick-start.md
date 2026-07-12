# Quick Start

## For Players

1. **Get an elevator shulker.** Ask an admin for one with `/elevators give <you>` (see [Admin Commands](../admin-commands/commands.md)), or find one already dropped in the world.
2. **Place two or more elevator shulkers** in the same X/Z column at different heights — for example, one at the bottom of a tower and one at the top.
3. **Stand directly on top of** one of the shulkers.
4. **Sneak (shift)** to teleport **down** to the next elevator shulker below you in the column.
5. **Jump (space)** to teleport **up** to the next elevator shulker above you in the column.

That's the entire player-facing experience — no commands, no GUI, no crafting recipe.

> If you don't have `swagelevators.use`, sneaking/jumping on an elevator will do nothing (default is `true` for everyone, so this normally isn't a concern).

## For Admins

Give yourself or another player an elevator shulker:

```
/elevators give <player> [color] [amount]
```

Examples:

```
/elevators give Notch
/elevators give Notch cyan
/elevators give Notch cyan 4
```

- `color` defaults to `purple` if omitted.
- `amount` defaults to `1` and must be between `1` and `64`.
- Aliases: `/ele`, `/elevator`.

See the [full command reference](../admin-commands/commands.md) for every available color and the permission required.

## Renaming a Floor

Before placing an elevator shulker, rename it on an anvil (e.g. `Lobby`, `Floor 3`, `Penthouse`). That name is captured as the elevator's floor name and shown in the action bar whenever a player arrives there — see [How Elevators Work](../core-features/how-it-works.md#floor-names).

## Next Steps

- [How Elevators Work](../core-features/how-it-works.md)
- [Riding Elevators](../core-features/riding-elevators.md)
- [Configuration](configuration.md)
