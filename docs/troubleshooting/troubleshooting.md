# Troubleshooting

## "No floor above!" or "No floor below!" appears

The plugin scanned up to `max-search-distance` blocks (default `256`) in that direction along your exact X/Z column and found no other tagged elevator shulker.

- **Fix:** place another elevator shulker directly above/below at the **exact same X and Z coordinates**. Even one block off in X or Z means it won't be found — the search is a straight vertical line, not a radius.
- Check that the other shulker is actually an elevator (has the `elevator_id` PDC tag) and not a plain storage shulker — see [Creating Elevators](../core-features/creating-elevators.md).

## Sneaking/jumping does nothing

- Make sure you're standing **directly on top of** the elevator shulker (within 0.1 blocks — normal standing position is fine).
- Confirm you have the `swagelevators.use` permission (default `true` for everyone, so this is only an issue if it's been explicitly denied).
- Check the cooldown — rapid repeated attempts within `elevators.cooldown-ms` (default `200`ms) are silently ignored, not queued.
- Confirm the block you're standing on is actually tagged as an elevator (see above).

## "Destination blocked!"

The plugin requires **2 full blocks of clear (non-solid) air** directly above the destination elevator shulker before it will teleport you there. Clear any blocks occupying that space and try again.

## Dyeing doesn't work

- You must be **right-clicking a block** with a dye item in hand, aimed at an elevator shulker (not a regular one).
- Confirm you have the `swagelevators.dye` permission (default `true` for everyone). Without it you'll see `[SwagElevators] You don't have permission to dye elevators!`
- If nothing happens and no message appears at all, the shulker you clicked likely isn't tagged as an elevator — plain shulkers are ignored entirely by the dye listener.

## An elevator item I picked up doesn't re-tag when placed

Only items with the `elevator_marker` PDC tag (or an `elevator_id` carried in `BlockStateMeta`) auto-tag as elevators on placement. This should happen automatically when you break an existing elevator shulker — `ShulkerBreakListener` stamps the dropped item(s). If you instead pulled a plain shulker from your own inventory (not one broken from an existing elevator), it will place as an ordinary storage shulker. Use `/elevators give` to get a guaranteed elevator item.

## Invalid sound/particle in config

If `elevators.teleport-sound` or `elevators.teleport-particle` in `config.yml` doesn't match a valid Bukkit `Sound` or `Particle` enum name, the plugin logs a warning in the console (`Invalid sound in config: ...` / `Invalid particle in config: ...`) and simply skips that effect — the teleport itself still succeeds.

## Elevators from an older "Elevators" plugin aren't working right

See [Migrating from Old Elevators Plugin](migration.md) — migration happens automatically and passively, but only once a player actually rides the old shulker.

## Still stuck?

- [How Elevators Work](../core-features/how-it-works.md) — full technical breakdown of detection and teleport logic
- [Configuration](../getting-started/configuration.md) — verify your config values
- [Discord](https://discord.gg/9rKuThh6yU) — ask for help
