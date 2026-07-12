# Migrating from Old Elevators Plugin

SwagElevators can detect and automatically convert shulker boxes that were tagged by an older, separate "Elevators" plugin (referenced in the source as v4.0.19), so you don't need to manually rebuild your elevator shafts after switching plugins.

## How Migration Is Triggered

Migration is **passive** — there is no migration command to run. It happens inside `ElevatorManager.isElevator()`, which is called every time a player sneaks or jumps while standing on a shulker box. The first time a player interacts with an old elevator this way, it gets converted on the spot.

> Because migration only fires on interaction, shulkers that no player has ridden since installing SwagElevators will remain in the old format until someone rides them.

## Detection

A shulker is recognized as an **old-format** elevator only if its PDC contains **both** of these keys (namespaced under `elevators`, the old plugin's own namespace):

- `elevators:elevator-type`
- `elevators:instance-key`

Both must be present — a shulker with only one of the two is not treated as an old elevator, which avoids false positives on unrelated shulkers that might coincidentally have one matching key.

## What Gets Converted

| Old key | New key | Behavior |
|---|---|---|
| `elevators:instance-key` | `swagelevators:elevator_id` | Reused as the new ID if it was stored as a non-empty string; otherwise a new random UUID is generated. |
| — | `swagelevators:chain_id` | Freshly generated from the block's `world_x_z` location, since the old plugin didn't use this concept. |
| `elevators:floor-name` | `swagelevators:floor_name` | Reused if present and non-empty. Otherwise falls back to the shulker's anvil custom name, and finally to `"Floor " + Y"` if neither exists. |
| `elevators:elevator-type` | *(removed)* | Deleted — no longer needed. |
| `elevators:supports-protection` | *(removed)* | Deleted — no longer needed. |

After migration, the shulker behaves exactly like any native SwagElevators elevator — same permissions, same riding behavior, same dyeing support.

## Confirming a Migration Happened

The server console logs a line for every migrated elevator:

```
Migrated old elevator at <location> (floor: <floor name>)
```

## See Also

- [How Elevators Work](../core-features/how-it-works.md)
- [Troubleshooting](troubleshooting.md)
