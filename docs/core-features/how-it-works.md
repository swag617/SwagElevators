# How Elevators Work

SwagElevators has no persistent database — everything about an elevator lives directly on the shulker box's block entity as **PersistentDataContainer (PDC)** tags. All keys are defined once in `ElevatorKeys` and namespaced under the plugin.

## PDC Tags

| Key | Type | Purpose |
|---|---|---|
| `swagelevators:elevator_id` | String (UUID) | Unique identifier for this specific elevator block. |
| `swagelevators:chain_id` | String | Links every elevator shulker in the same vertical shaft, formatted as `<world>_<x>_<z>`. |
| `swagelevators:floor_name` | String | The display name shown in the action bar on arrival — see [Floor Names](#floor-names). |

A block is only recognized as an elevator if it's a `ShulkerBox` **and** its PDC contains `elevator_id`. Plain, un-tagged shulker boxes are treated as ordinary storage and ignored entirely.

## Finding the Next Floor

When a player triggers a teleport, `ElevatorManager` scans straight up or down along the **same X/Z column** the player is standing in:

- `findElevatorAbove()` scans from `currentY + 1` up to `currentY + max-search-distance` (capped at the world's max height).
- `findElevatorBelow()` scans from `currentY - 1` down to `currentY - max-search-distance` (capped at the world's min height).

The scan does a cheap material-name check (`.name().contains("SHULKER_BOX")`) before the more expensive block-state lookup, then stops at the first block that passes `isElevator()`. There's no requirement that intermediate blocks be air — the column can pass through solid floors, since only shulker boxes are inspected.

## Safety Check

Before teleporting, the destination is validated: both the block at the destination and the block directly above it must be **non-solid**. If either is solid, the player sees `[SwagElevators] Destination blocked!` and the teleport is cancelled — clear 2 blocks of air above the destination shulker to fix this.

## Cooldown

Every player has an in-memory `cooldown-ms` timer (default `200`ms) tracked in a `Map<UUID, Long>`. A teleport attempt within the cooldown window is silently ignored. The cooldown entry is removed automatically on `PlayerQuitEvent` so the map doesn't grow unbounded across sessions.

## Teleport Effects

On both the origin and the destination, the plugin plays:

- A configurable **sound** (`elevators.teleport-sound`, default `ENTITY_ENDERMAN_TELEPORT`)
- A configurable **particle effect** (`elevators.teleport-particle`, default `PORTAL`) with a configurable particle count (default `50`)

Invalid sound/particle names in config are caught and logged as a warning (`plugin.getLogger().warning(...)`) rather than crashing the teleport.

## Floor Names

If `elevators.show-floor-name` is `true` (default), the destination shulker's `floor_name` tag is sent to the arriving player's **action bar** via the Bungee chat API. A floor's name is set at placement time (or migration time) from, in priority order:

1. The shulker's anvil-given custom name, if any
2. `"Floor " + <Y coordinate>"` as a fallback

## Multiple Elevators in One Column

Any number of elevator shulkers can share a `chain_id` (same X/Z). Riding always jumps to the **nearest** next shulker in the direction of travel — there's no "skip floors" or floor-selection menu; it's a strictly sequential up/down search.

## See Also

- [Creating Elevators](creating-elevators.md)
- [Riding Elevators](riding-elevators.md)
- [Configuration](../getting-started/configuration.md)
